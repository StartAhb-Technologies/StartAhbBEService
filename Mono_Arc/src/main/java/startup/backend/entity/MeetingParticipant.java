package startup.backend.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "meeting_participants")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MeetingParticipant extends AuditableEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "meeting_id")
    private Meeting meeting;
    
    private Long userId;
    private String username;
    
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private ParticipantRole role = ParticipantRole.PARTICIPANT;
    
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private ParticipantStatus status = ParticipantStatus.INVITED;
    
    private LocalDateTime joinTime;
    private LocalDateTime leaveTime;
    
    @Builder.Default
    private Boolean audioMuted = false;
    
    @Builder.Default
    private Boolean videoOff = false;
    
    @Builder.Default
    private Boolean handRaised = false;
    
    @Builder.Default
    private Boolean screenSharing = false;
    
    @Builder.Default
    private Boolean inWaitingRoom = false;
    
    public enum ParticipantRole {
        HOST, CO_HOST, PARTICIPANT
    }
    
    public enum ParticipantStatus {
        INVITED, WAITING, JOINED, LEFT, REMOVED, DENIED
    }
}