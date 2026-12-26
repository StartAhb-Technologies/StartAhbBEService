package startup.backend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import startup.backend.Exception.BoardNotFoundException;
import startup.backend.dto.AutomationExecutionResponse;
import startup.backend.dto.request.AutomationCreateRequest;
import startup.backend.dto.response.AutomationResponse;
import startup.backend.entity.AutomationExecution;
import startup.backend.entity.SummaryBoard;
import startup.backend.entity.BoardAutomation;
import startup.backend.repository.AutomationExecutionRepository;
import startup.backend.repository.BoardAutomationRepository;
import startup.backend.repository.SummaryBoardRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BoardAutomationService {

    private final SummaryBoardRepository boardRepository;
    private final BoardAutomationRepository automationRepository;
    private final AutomationExecutionRepository executionRepository;

    // 1. Get all automations belonging to an owned board
    public List<AutomationResponse> getAutomations(
            Long boardId, Long userId) {

        SummaryBoard board = getOwnedBoard(boardId, userId);

        return automationRepository
                .findByBoard_IdOrderByCreatedAtDesc(board.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // 2. Get one automation
    public AutomationResponse getAutomation(
            Long boardId, Long automationId, Long userId) {

        SummaryBoard board = getOwnedBoard(boardId, userId);

        BoardAutomation automation =
                findAutomation(automationId, board.getId());

        return toResponse(automation);
    }

    // 3. Create automation
    @Transactional
    public AutomationResponse createAutomation(
            Long boardId,
            Long userId,
            AutomationCreateRequest request) {

        SummaryBoard board = getOwnedBoard(boardId, userId);

        BoardAutomation automation = BoardAutomation.builder()
                .board(board)
                .name(request.getName().trim())
                .description(request.getDescription())
                .setupStatus(BoardAutomation.SetupStatus.NOT_CONFIGURED)
                .enabled(false)
                .executionStatus(
                        BoardAutomation.ExecutionStatus.NOT_EXECUTED)
                .build();

        return toResponse(automationRepository.save(automation));
    }

    // 4. Configure or unconfigure automation
    @Transactional
    public AutomationResponse updateSetup(
            Long boardId,
            Long automationId,
            Long userId,
            boolean configured) {

        SummaryBoard board = getOwnedBoard(boardId, userId);

        BoardAutomation automation =
                findAutomation(automationId, board.getId());

        if (configured) {
            automation.setSetupStatus(
                    BoardAutomation.SetupStatus.CONFIGURED);
        } else {
            automation.setSetupStatus(
                    BoardAutomation.SetupStatus.NOT_CONFIGURED);

            // An unconfigured automation must not remain enabled.
            automation.setEnabled(false);
        }

        BoardAutomation savedAutomation =
                automationRepository.save(automation);

        return toResponse(savedAutomation);
    }

    // 5. Enable or disable automation
    @Transactional
    public AutomationResponse updateEnabled(
            Long boardId,
            Long automationId,
            Long userId,
            boolean enabled) {

        SummaryBoard board = getOwnedBoard(boardId, userId);

        BoardAutomation automation =
                findAutomation(automationId, board.getId());

        // Configuration is required only when enabling.
        if (enabled
                && automation.getSetupStatus()
                != BoardAutomation.SetupStatus.CONFIGURED) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Configure the automation before enabling it");
        }

        automation.setEnabled(enabled);

        BoardAutomation savedAutomation =
                automationRepository.save(automation);

        return toResponse(savedAutomation);
    }

    // 6. Execute a dry-run
    @Transactional
    public AutomationExecutionResponse executeDryRun(
            Long boardId,
            Long automationId,
            Long userId) {

        SummaryBoard board = getOwnedBoard(boardId, userId);

        BoardAutomation automation =
                findAutomation(automationId, board.getId());

        if (automation.getSetupStatus()
                != BoardAutomation.SetupStatus.CONFIGURED) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Configure the automation before executing it");
        }

        if (!automation.isEnabled()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Enable the automation before executing it");
        }

        LocalDateTime startedAt = LocalDateTime.now();

        AutomationExecution execution = AutomationExecution.builder()
                .automation(automation)
                .status(BoardAutomation.ExecutionStatus.RUNNING)
                .mode(AutomationExecution.ExecutionMode.DRY_RUN)
                .startedAt(startedAt)
                .build();

        execution = executionRepository.saveAndFlush(execution);

        // Dry-run only: no real business action is executed.
        execution.setStatus(BoardAutomation.ExecutionStatus.SUCCESS);
        execution.setFinishedAt(LocalDateTime.now());
        execution.setResultMessage(
                "Dry run completed. No business action was executed.");

        automation.setExecutionStatus(
                BoardAutomation.ExecutionStatus.SUCCESS);
        automation.setLastExecutedAt(execution.getFinishedAt());

        executionRepository.save(execution);
        automationRepository.save(automation);

        return toExecutionResponse(execution);
    }

    // 7. Get the latest 20 executions
    public List<AutomationExecutionResponse> getExecutionHistory(
            Long boardId,
            Long automationId,
            Long userId) {

        SummaryBoard board = getOwnedBoard(boardId, userId);

        findAutomation(automationId, board.getId());

        return executionRepository
                .findByAutomation_IdOrderByStartedAtDesc(
                        automationId, PageRequest.of(0, 20))
                .stream()
                .map(this::toExecutionResponse)
                .toList();
    }

    // 8. Get one execution
    public AutomationExecutionResponse getExecution(
            Long boardId,
            Long automationId,
            Long executionId,
            Long userId) {

        SummaryBoard board = getOwnedBoard(boardId, userId);

        findAutomation(automationId, board.getId());

        AutomationExecution execution = executionRepository
                .findByIdAndAutomation_Id(executionId, automationId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Execution not found"));

        return toExecutionResponse(execution);
    }

    // Validate board ownership
    private SummaryBoard getOwnedBoard(Long boardId, Long userId) {

        if (boardId == null || boardId <= 0
                || userId == null || userId <= 0) {

            throw new IllegalArgumentException(
                    "Invalid board ID or user ID");
        }

        return boardRepository.findByIdAndUserId(boardId, userId)
                .orElseThrow(() -> new BoardNotFoundException(
                        "Board not found or access denied"));
    }

    // Validate automation belongs to the requested board
    private BoardAutomation findAutomation(
            Long automationId, Long boardId) {

        if (automationId == null || automationId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid automation ID");
        }

        return automationRepository
                .findByIdAndBoard_Id(automationId, boardId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Automation not found"));
    }

    // Map execution entity to response DTO
    private AutomationExecutionResponse toExecutionResponse(
            AutomationExecution execution) {

        return AutomationExecutionResponse.builder()
                .id(execution.getId())
                .automationId(execution.getAutomation().getId())
                .status(execution.getStatus().name())
                .mode(execution.getMode().name())
                .startedAt(execution.getStartedAt())
                .finishedAt(execution.getFinishedAt())
                .resultMessage(execution.getResultMessage())
                .errorMessage(execution.getErrorMessage())
                .build();
    }

    // Map automation entity to response DTO
    private AutomationResponse toResponse(
            BoardAutomation automation) {

        return AutomationResponse.builder()
                .id(automation.getId())
                .boardId(automation.getBoard().getId())
                .name(automation.getName())
                .description(automation.getDescription())
                .setupStatus(automation.getSetupStatus().name())
                .enabled(automation.isEnabled())
                .executionStatus(
                        automation.getExecutionStatus().name())
                .lastExecutedAt(automation.getLastExecutedAt())
                .createdAt(automation.getCreatedAt())
                .updatedAt(automation.getUpdatedAt())
                .build();
    }
}