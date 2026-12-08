package startup.backend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import startup.backend.Exception.CustomAccessDeniedException;
import startup.backend.client.AuthServiceClient;
import startup.backend.dto.*;
import startup.backend.entity.Board;
import startup.backend.entity.CreateSprint;
import startup.backend.entity.Space;
import startup.backend.entity.SpaceMember;
import startup.backend.enums.SpaceMemberRole;
import startup.backend.kafka.NotificationProducer;
import startup.backend.repository.BoardRepository;
import startup.backend.repository.CreateSprintRepository;
import startup.backend.repository.SpaceMemberRepository;
import startup.backend.repository.SpaceRepository;
import startup.backend.util.CurrentUserResolver;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class SpaceService {

    // ================================================================
    // DEPENDENCIES
    // ================================================================

    private final SpaceRepository spaceRepository;
    private final SpaceMemberRepository spaceMemberRepository;
    private final BoardRepository boardRepository;
    private final CreateSprintRepository createSprintRepository;
    private final AuthServiceClient authServiceClient;
    private final CurrentUserResolver currentUserResolver;
    private final NotificationService notificationService;
    private final NotificationProducer notificationProducer;


    // ================================================================
    // SPACE COLORS
    // ================================================================

    private static final String[] COLORS = {
            "#2563eb",
            "#059669",
            "#dc2626",
            "#d97706",
            "#7c3aed"
    };


    // ================================================================
    // GET ALL SPACES
    // ================================================================

    public List<SpaceResponse> getAllSpacesForCurrentUser() {

        Long userId = currentUserResolver.getCurrentUserId();

        // Spaces created by current user
        List<Space> createdSpaces =
                spaceRepository.findByCreatedByOrderByCreatedAtDesc(userId);

        // Spaces where current user is a member
        List<Long> memberSpaceIds =
                spaceMemberRepository.findByUserId(userId)
                        .stream()
                        .map(SpaceMember::getSpaceId)
                        .collect(Collectors.toList());

        List<Space> memberSpaces =
                memberSpaceIds.isEmpty()
                        ? List.of()
                        : spaceRepository.findAllById(memberSpaceIds);

        // Merge created + member spaces without duplicates
        Map<Long, Space> merged = new LinkedHashMap<>();

        createdSpaces.forEach(space ->
                merged.put(space.getId(), space)
        );

        memberSpaces.forEach(space ->
                merged.putIfAbsent(space.getId(), space)
        );

        // Sort newest first
        return merged.values()
                .stream()
                .sorted(
                        Comparator.comparing(
                                Space::getCreatedAt,
                                Comparator.nullsLast(Comparator.reverseOrder())
                        )
                )
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }


    // ================================================================
    // CREATE SPACE
    // ================================================================
    @Transactional
    public SpaceResponse createSpace(SpaceRequest request) {

        Long userId = currentUserResolver.getCurrentUserId();

        if (request == null) {
            throw new IllegalArgumentException(
                    "Space request cannot be null"
            );
        }

        if (request.getUpdatedName() == null
                || request.getUpdatedName().trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Space name cannot be empty"
            );
        }

        String spaceName = request.getUpdatedName().trim();

        // 1. Save Space
        Space space = Space.builder()
                .name(spaceName)
                .description(request.getUpdatedDescription() != null
                        ? request.getUpdatedDescription().trim()
                        : null)
                .createdBy(userId)
                .createdAt(LocalDateTime.now())
                .icon(deriveIcon(request.getIcon(), spaceName))
                .color(deriveColor(request.getColor()))
                .updatedName(spaceName)
                .updatedDescription(request.getUpdatedDescription())
                .build();

        Space savedSpace = spaceRepository.save(space);

        // 2. Save owner
        SpaceMember owner = SpaceMember.builder()
                .spaceId(savedSpace.getId())
                .userId(userId)
                .role(SpaceMemberRole.OWNER)
                .color(savedSpace.getColor())
                .assignedBy(userId)
                .build();

        spaceMemberRepository.save(owner);

        // 3. Save additional members
        if (request.getMemberIds() != null) {

            for (Long memberId : request.getMemberIds()) {

                if (memberId == null || memberId.equals(userId)) {
                    continue;
                }

                if (spaceMemberRepository.existsBySpaceIdAndUserId(
                        savedSpace.getId(), memberId)) {
                    continue;
                }

                SpaceMember member = SpaceMember.builder()
                        .spaceId(savedSpace.getId())
                        .userId(memberId)
                        .role(SpaceMemberRole.MEMBER)
                        .color(savedSpace.getColor())
                        .assignedBy(userId)
                        .build();

                spaceMemberRepository.save(member);

                // 4. Only attempt notification when enabled
                sendSpaceNotificationSafely(memberId, savedSpace);
            }
        }

        // 5. Return the Space
        return mapToResponse(savedSpace);
    }


// ================================================================
// SEND NOTIFICATION SAFELY
// ================================================================

    private void sendSpaceNotificationSafely(
            Long memberId,
            Space space) {

        // Do not call Auth Service or Kafka when disabled
        if (!notificationProducer.isEnabled()) {
            return;
        }

        try {
            ApiResponse<UserResponse> response =
                    authServiceClient.getUserById(memberId);

            if (response == null || response.getData() == null) {
                System.err.println(
                        "User details unavailable for ID: " + memberId
                );
                return;
            }

            String email = response.getData().getEmail();

            if (email == null || email.isBlank()) {
                System.err.println(
                        "Email unavailable for user ID: " + memberId
                );
                return;
            }

            NotificationEvent event = new NotificationEvent();
            event.setTo(email);
            event.setSubject(
                    "You have been added to Space: " + space.getName()
            );
            event.setBody(
                    "Hello,\n\n"
                            + "You have been added to the space \""
                            + space.getName() + "\".\n\n"
                            + "You can now access this space and collaborate "
                            + "with other members.\n\n"
                            + "Regards,\nTeam"
            );

            notificationProducer.sendNotification(event);

        } catch (Exception exception) {
            System.err.println(
                    "Notification failed for user ID: " + memberId
                            + ". Reason: " + exception.getMessage()
            );
        }
    }



// ================================================================
// OPTIONAL KAFKA NOTIFICATION
// ================================================================



//
//    public SpaceResponse createSpace(SpaceRequest request) {
//
//        Long userId =
//                currentUserResolver.getCurrentUserId();
//
//        if (request == null) {
//            throw new RuntimeException("Space request cannot be null");
//        }
//
//        if (request.getUpdatedName() == null ||
//                request.getUpdatedName().trim().isEmpty()) {
//
//            throw new RuntimeException(
//                    "Space name cannot be empty"
//            );
//        }
//
//        Space space = Space.builder()
//                .name(request.getUpdatedName().trim())
//                .description(
//                        request.getUpdatedDescription() != null
//                                ? request.getUpdatedDescription().trim()
//                                : null
//                )
//                .createdBy(userId)
//                .createdAt(LocalDateTime.now())
//                .icon(
//                        deriveIcon(
//                                request.getIcon(),
//                                request.getUpdatedName()
//                        )
//                )
//                .color(
//                        deriveColor(
//                                request.getColor()
//                        )
//                )
//                .updatedName(request.getUpdatedName())
//                .updatedDescription(request.getUpdatedDescription())
//                .build();
//
//        Space savedSpace =
//                spaceRepository.save(space);
//
//        // Automatically make creator the OWNER
//        SpaceMember owner =
//                SpaceMember.builder()
//                        .spaceId(savedSpace.getId())
//                        .userId(userId)
//                        .role(SpaceMemberRole.OWNER)
//                        .color(savedSpace.getColor())
//                        .build();
//
//        spaceMemberRepository.save(owner);
//
//        return mapToResponse(savedSpace);
//    }


    // ================================================================
    // DERIVE SPACE ICON
    // ================================================================

    private String deriveIcon(
            String requestedIcon,
            String name) {

        if (requestedIcon != null &&
                !requestedIcon.isBlank()) {

            return requestedIcon
                    .trim()
                    .substring(0, 1)
                    .toUpperCase();
        }

        if (name != null &&
                !name.trim().isEmpty()) {

            return name
                    .trim()
                    .substring(0, 1)
                    .toUpperCase();
        }

        return "S";
    }


    // ================================================================
    // DERIVE SPACE COLOR
    // ================================================================

    private String deriveColor(String requestedColor) {

        if (requestedColor != null &&
                !requestedColor.isBlank()) {

            return requestedColor.trim();
        }

        return COLORS[
                new Random().nextInt(COLORS.length)
                ];
    }


    // ================================================================
    // DELETE SPACE
    // ================================================================

    public void deleteSpace(Long spaceId) {

        Long userId =
                currentUserResolver.getCurrentUserId();

        Space space =
                findSpaceOrThrow(spaceId);

        // Only creator/owner can delete
        if (!space.getCreatedBy().equals(userId)) {

            throw new CustomAccessDeniedException(
                    "Only the space owner can delete this space"
            );
        }

        // Delete space members first
        spaceMemberRepository
                .findBySpaceId(spaceId)
                .forEach(member ->
                        spaceMemberRepository.deleteById(
                                member.getId()
                        )
                );

        // Delete space
        spaceRepository.deleteById(spaceId);
    }


    // ================================================================
    // UPDATE SPACE
   // ================================================================

    public SpaceResponse updateSpace(
            Long id,
            String updatedName,
            String updatedDescription) {

        Long currentUserId =
                currentUserResolver.getCurrentUserId();

        // Find existing space
        Space space =
                findSpaceOrThrow(id);

          // Check current user membership
         //        assertIsMember(
        // id,
       //                currentUserId,
      //                "update"
     //        );

        // Validate name
        if (updatedName == null ||
                updatedName.trim().isEmpty()) {

            throw new RuntimeException(
                    "Space name cannot be empty"
            );
        }

        String trimmedName = updatedName.trim();

        // ------------------------------------------------------------
        // UPDATE ACTUAL SPACE NAME
        // ------------------------------------------------------------

        space.setName(trimmedName);

        // ------------------------------------------------------------
        // UPDATE DESCRIPTION
        // ------------------------------------------------------------

        space.setDescription(
                updatedDescription != null
                        ? updatedDescription.trim()
                        : null
        );

        // ------------------------------------------------------------
        // UPDATE ICON BASED ON NEW SPACE NAME
        // ------------------------------------------------------------

        space.setIcon(
                deriveIcon(
                        null,
                        trimmedName
                )
        );

        // ------------------------------------------------------------
        // OPTIONAL: KEEP UPDATED FIELDS IF THEY EXIST IN ENTITY
        // ------------------------------------------------------------

        space.setUpdatedName(trimmedName);

        space.setUpdatedDescription(
                updatedDescription != null
                        ? updatedDescription.trim()
                        : null
        );

        // ------------------------------------------------------------
        // SAVE
        // ------------------------------------------------------------

        Space savedSpace =
                spaceRepository.save(space);

        return mapToResponse(savedSpace);
    }

    // ================================================================
    // GET SPACE MEMBERS
    // ================================================================
//
    public List<SpaceMemberResponse> getMembers(
            Long spaceId) {

        findSpaceOrThrow(spaceId);

        return spaceMemberRepository
                .findBySpaceId(spaceId)
                .stream()
                .map(this::mapMemberToResponse)
                .collect(Collectors.toList());
    }


    // ================================================================
    // ADD MEMBER
    // ================================================================
    @Transactional
    public SpaceMemberResponse addMember(
            Long spaceId,
            AddSpaceMemberRequest request) {

        // 1. Validate request
        if (request == null || request.getUserId() == null) {
            throw new IllegalArgumentException(
                    "Member request and user ID are required"
            );
        }

        // 2. Verify space exists
        Space space = spaceRepository.findById(spaceId)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Space not found: " + spaceId
                        )
                );

        // 3. Check duplicate membership
        Long memberId = request.getUserId();

        if (spaceMemberRepository.existsBySpaceIdAndUserId(
                spaceId, memberId)) {
            throw new IllegalStateException(
                    "User is already a member of this space"
            );
        }

        // 4. Get current logged-in user
        Long currentUserId = currentUserResolver.getCurrentUserId();

        // 5. Create membership
        SpaceMember member = new SpaceMember();
        member.setSpaceId(spaceId);
        member.setUserId(memberId);
        member.setRole(
                request.getRole() != null
                        ? request.getRole()
                        : SpaceMemberRole.MEMBER
        );
        member.setColor(space.getColor());
        member.setAssignedBy(currentUserId);

        // 6. Save member first
        SpaceMember savedMember = spaceMemberRepository.save(member);

        // 7. Notify only when enabled
        if (notificationProducer.isEnabled()) {
            sendSpaceNotificationSafely(memberId, space);
        }

        // 8. Return saved membership
        return mapMemberToResponse(savedMember);
    }


    //    // ================================================================
//    // REMOVE MEMBER
//    // ================================================================
@Transactional
public void removeMember(Long spaceId, Long userId) {
    // 1. Verify space exists
    if (!spaceRepository.existsById(spaceId)) {
        throw new RuntimeException("Space not found: " + spaceId);
    }

    // 2. Find the membership record
    SpaceMember member = spaceMemberRepository.findBySpaceIdAndUserId(spaceId, userId)
            .orElseThrow(() -> new RuntimeException("Member not found in this space"));

    // 3. Delete the member
    spaceMemberRepository.delete(member);
}
//    // ================================================================
//    // CHECK SPACE MEMBERSHIP
//    // ================================================================
//
//    private void assertIsMember(
//            Long spaceId,
//            Long userId,
//            String action) {
//
//        boolean isMember =
//                spaceMemberRepository
//                        .existsBySpaceIdAndUserId(
//                                spaceId,
//                                userId
//                        );
//
//        if (!isMember) {
//
//            throw new CustomAccessDeniedException(
//                    "You must be a member of this space to "
//                            + action
//                            + " it"
//            );
//        }
//    }
//    // ================================================================
//    // MAPPERS
//    // ================================================================
//    private SpaceMemberResponse mapMemberToResponse(SpaceMember member) {
//        return SpaceMemberResponse.builder()
//                .id(member.getId())
//                .spaceId(member.getSpaceId())
//                .userId(member.getUserId())
//                .role(member.getRole())
//                .build();
//    }



    
    //===================kafka============

    // inside your addMember / assign-user method, after saving the member:
//    SpaceMemberAddedEvent event = SpaceMemberAddedEvent.builder()
//            .spaceId(space.getId())
//            .spaceName(space.getName())
//            .userId(newMemberUserId)
//            .addedById(currentUserId)
//            .build();

// publish only after the DB commit succeeds
//TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
//        @Override
//        public void afterCommit() {
//            spaceEventProducer.publishMemberAdded(event);
//        }
//    });



    // ================================================================
    // BOARD METHODS
    // ================================================================

    // GET BOARDS BY SPACE

    public List<BoardResponse> getBoardsBySpace(
            Long spaceId) {

        // Check space exists
        findSpaceOrThrow(spaceId);

        return boardRepository
                .findBySpaceId(spaceId)
                .stream()
                .map(this::mapBoardToResponse)
                .collect(Collectors.toList());
    }


    // ================================================================
    // CREATE BOARD
    // ================================================================
    public BoardResponse createBoard(
            Long spaceId,
            BoardResponse request) {

        if (request == null) {
            throw new RuntimeException(
                    "Board request cannot be null"
            );
        }

        if (request.getUpdatedName() == null ||
                request.getUpdatedName().trim().isEmpty()) {

            throw new RuntimeException(
                    "Board name cannot be empty"
            );
        }

        Long currentUserId =
                currentUserResolver.getCurrentUserId();

        // Check space
        findSpaceOrThrow(spaceId);

        // Check membership
//        assertIsMember(
//                spaceId,
//                currentUserId,
//                "create boards in"
//        );

        String trimmedName = request.getUpdatedName().trim();
        String keyPrefix = request.getUpdatedKeyPrefix();
        String trimmedKeyPrefix = keyPrefix != null ? keyPrefix.trim() : null;

        Board board =
                Board.builder()
                        .spaceId(spaceId)
                        .name(trimmedName)
                        .keyPrefix(trimmedKeyPrefix)
                        .updatedName(trimmedName)
                        .updatedKeyPrefix(trimmedKeyPrefix)
                        .createdAt(LocalDateTime.now())
                        .build();

        Board savedBoard =
                boardRepository.save(board);

        return mapBoardToResponse(savedBoard);
    }

    // ================================================================
    // DELETE BOARD
    // ================================================================

    public void deleteBoard(
            Long spaceId,
            Long boardId) {

        Long currentUserId =
                currentUserResolver.getCurrentUserId();

        // Check space
        findSpaceOrThrow(spaceId);

        // Check membership
//        assertIsMember(
//                spaceId,
//                currentUserId,
//                "delete boards from"
//        );

        // Find board
        Board board =
                boardRepository.findById(boardId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Board not found: "
                                                + boardId
                                )
                        );

        // Verify board belongs to requested space
        if (!board.getSpaceId()
                .equals(spaceId)) {

            throw new RuntimeException(
                    "Board does not belong to this space"
            );
        }

        boardRepository.delete(board);
    }
    public BoardResponse updateBoard(
            Long spaceId,
            Long boardId,
            String updatedName,
            String updatedKeyPrefix) {

        Long currentUserId =
                currentUserResolver.getCurrentUserId();

        // Check space exists
        findSpaceOrThrow(spaceId);

        // Check membership
//        assertIsMember(
//                spaceId,
//                currentUserId,
//                "update boards in"
//        );

        // Find existing board
        Board board =
                boardRepository.findById(boardId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Board not found: " + boardId
                                )
                        );

        // Verify board belongs to requested space
        if (!board.getSpaceId().equals(spaceId)) {
            throw new RuntimeException(
                    "Board does not belong to this space"
            );
        }

        // Validate updated name
        if (updatedName == null ||
                updatedName.trim().isEmpty()) {

            throw new RuntimeException(
                    "Board name cannot be empty"
            );
        }

        String trimmedName = updatedName.trim();

        // ============================================================
        // DO NOT CHANGE THESE
        // ============================================================

        // board.name stays unchanged
        // board.keyPrefix stays unchanged

        // ============================================================
        // ONLY UPDATE THESE
        // ============================================================

        board.setUpdatedName(trimmedName);

        board.setUpdatedKeyPrefix(updatedKeyPrefix != null ? updatedKeyPrefix.trim() : null);

        // Save
        Board savedBoard =
                boardRepository.save(board);

        return mapBoardToResponse(savedBoard);
    }

    // ================================================================
    // SPRINT METHODS
    // ================================================================

    // CREATE SPRINT
    //
    // Database table:
    // createsprint
    //
    // Fields used:
    // id
    // board_id
    // space_name
    // ================================================================

    public SprintResponse createSprint(
            Long boardId,
            SprintRequest request) {

        Long currentUserId =
                currentUserResolver.getCurrentUserId();

        // ------------------------------------------------------------
        // 1. Validate request
        // ------------------------------------------------------------

        if (request == null) {

            throw new RuntimeException(
                    "Sprint request cannot be null"
            );
        }

        if (request.getName() == null ||
                request.getName().trim().isEmpty()) {

            throw new RuntimeException(
                    "Sprint name cannot be empty"
            );
        }


        // ------------------------------------------------------------
        // 2. Find board
        // ------------------------------------------------------------

        Board board =
                boardRepository.findById(boardId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Board not found: "
                                                + boardId
                                )
                        );


        // ------------------------------------------------------------
        // 3. Check user access to board's space
        // ------------------------------------------------------------

//        assertIsMember(
//                board.getSpaceId(),
//                currentUserId,
//                "create sprints in"
//        );


        // ------------------------------------------------------------
        // 4. Create sprint
        // ------------------------------------------------------------
        //
        // IMPORTANT:
        // Do NOT set spaceName twice.
        //
        // The sprint name coming from Angular is stored
        // in the CreateSprint.spaceName field.
        // ------------------------------------------------------------

        CreateSprint sprint =
                CreateSprint.builder()
                        .boardId(boardId)
                        .spaceName(
                                request.getName().trim()
                        )
                        .build();


        // ------------------------------------------------------------
        // 5. Save to createsprint table
        // ------------------------------------------------------------

        CreateSprint savedSprint =
                createSprintRepository.save(sprint);


        // ------------------------------------------------------------
        // 6. Return response to Angular
        // ------------------------------------------------------------

        return SprintResponse.builder()
                .id(savedSprint.getId())
                .name(savedSprint.getSpaceName())
                .title(savedSprint.getSpaceName())
                .build();
    }


    // ================================================================
    // GET SPRINTS BY BOARD
    // ================================================================

    public List<SprintResponse> getSprintsByBoard(
            Long boardId) {

        // Check board exists
        boardRepository.findById(boardId)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Board not found: "
                                        + boardId
                        )
                );

        return createSprintRepository
                .findByBoardId(boardId)
                .stream()
                .map(sprint ->
                        SprintResponse.builder()
                                .id(sprint.getId())
                                .name(
                                        sprint.getSpaceName()
                                )
                                .title(
                                        sprint.getSpaceName()
                                )
                                .build()
                )
                .toList();
    }


    // ================================================================
    // FIND SPACE
    // ================================================================

    private Space findSpaceOrThrow(
            Long spaceId) {

        return spaceRepository
                .findById(spaceId)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Space not found: "
                                        + spaceId
                        )
                );
    }


    // ================================================================
    // SPACE -> RESPONSE
    // ================================================================

    private SpaceResponse mapToResponse(
            Space space) {

        int projectCount =
                (int) boardRepository
                        .countBySpaceId(
                                space.getId()
                        );

        Long memberCount =
                 spaceMemberRepository
                        .countBySpaceId(
                                space.getId()
                        );

        return SpaceResponse.builder()
                .id(space.getId())
                .name(space.getName())
                .description(space.getDescription())
                .icon(space.getIcon())
                .color(space.getColor())
                .count(memberCount)
                .createdBy(space.getCreatedBy())
                .createdAt(space.getCreatedAt())
                .updatedName(space.getUpdatedName())
                .updatedDescription(space.getUpdatedDescription())
                .projectCount(projectCount)
                .build();
    }


    // ================================================================
    // MEMBER -> RESPONSE
    // ================================================================

    private SpaceMemberResponse mapMemberToResponse(SpaceMember member) {
        String firstName = null;
        String lastName = null;
        String email = null;

        try {
            ApiResponse<UserResponse> response = authServiceClient.getUserById(member.getUserId());

            if (response != null && response.getData() != null) {
                firstName = response.getData().getFirstName();
                lastName = response.getData().getLastName();
                email = response.getData().getEmail();
            }
        } catch (Exception ignored) {

        }

        return SpaceMemberResponse.builder()
                .id(member.getId()) // <-- Added this so the member record ID is returned
                .userId(member.getUserId())
                .firstName(firstName)
                .lastName(lastName)
                .email(email)
                .role(member.getRole())
                .color(member.getColor())
                .joinedAt(member.getJoinedAt())
                .build();
    }


    // ================================================================
    // BOARD -> RESPONSE
    // ================================================================
    private BoardResponse mapBoardToResponse(Board board) {

        return BoardResponse.builder()
                .id(board.getId())

                // ORIGINAL VALUES - NEVER CHANGED
                .name(board.getName())
                .keyPrefix(board.getKeyPrefix())

                .spaceId(board.getSpaceId())
                .createdBy(board.getCreatedBy())
                .createdAt(board.getCreatedAt())

                // UPDATED VALUES
                .updatedName(board.getUpdatedName())
                .updatedKeyPrefix(board.getUpdatedKeyPrefix())

                .build();
    }
    public void deleteById(Long id) {
        if (!createSprintRepository.existsById(id)) {
            throw new RuntimeException("Sprint not found with ID: " + id);
        }
        createSprintRepository.deleteById(id);
    }
    public CreateSprintResponse createSprint(CreateSprintRequest request) {
        CreateSprint sprint = CreateSprint.builder()
                .spaceName(request.getSpaceName())
                .boardId(request.getBoardId())
                .sprintname(request.getName())
                .build();

        CreateSprint saved = createSprintRepository.save(sprint);
        return mapToResponse(saved);
    }
    public CreateSprintResponse getById(Long id) {
        CreateSprint sprint = createSprintRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Sprint not found with ID: " + id));
        return mapToResponse(sprint);
    }
    public List<CreateSprintResponse> getAll() {
        return createSprintRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    public List<CreateSprintResponse> getByBoardId(Long boardId) {
        return createSprintRepository.findByBoardId(boardId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public CreateSprintResponse updateSprint(
            Long boardId,
            Long sprintId,
            String updatedName) {

        CreateSprint sprint =
                createSprintRepository.findById(sprintId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Sprint not found with ID: " + sprintId));

        // Check sprint belongs to the selected board
        if (!sprint.getBoardId().equals(boardId)) {
            throw new RuntimeException(
                    "Sprint does not belong to this board");
        }

        // Validate sprint name
        if (updatedName == null ||
                updatedName.trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Sprint name cannot be empty");
        }

        // Update ONLY sprint name
        sprint.setSprintname(updatedName.trim());

        CreateSprint savedSprint =
                createSprintRepository.save(sprint);

        return mapToResponse(savedSprint);
    }
    private CreateSprintResponse mapToResponse(CreateSprint sprint) {
        return CreateSprintResponse.builder()
                .id(sprint.getId())
                .spaceName(sprint.getSpaceName())
                .boardId(sprint.getBoardId())
                .name(sprint.getSprintname())
                .createdAt(sprint.getCreatedAt())
                .updatedAt(sprint.getUpdatedAt())
                .build();
    }


}