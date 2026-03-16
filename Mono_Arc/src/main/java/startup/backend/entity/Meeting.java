package startup.backend.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.Set;

@Entity
@Table(name = "meetings")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Meeting extends AuditableEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(unique = true, nullable = false)
    private String meetingId;
    
    @Column(name = "meeting_code", unique = true, nullable = false, length = 12)
    private String meetingCode;
    
    @Column(name = "last_used_at")
    private LocalDateTime lastUsedAt;
    
    private String title;
    private String description;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Long hostId;
    private String coHostIds;
    private String participantIds;
    
    @Builder.Default
    @Column(name = "is_locked")
    private Boolean locked = false;
    
    @Builder.Default
    @Column(name = "is_started")
    private Boolean started = false;
    
    @Builder.Default
    private Boolean lobbyEnabled = true;
    
    @Builder.Default
    private Boolean recordingEnabled = false;
    
    private String password;
    private String googleCalendarEventId;
    
    @Builder.Default
    private Integer maxParticipants = 100;
    
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private MeetingType type = MeetingType.INSTANT;
    
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private MeetingStatus status = MeetingStatus.SCHEDULED;
    
    @OneToMany(mappedBy = "meeting", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Set<MeetingParticipant> participants;
    
    public enum MeetingType {
        INSTANT, SCHEDULED
    }
    
    public enum MeetingStatus {
        SCHEDULED, ACTIVE, ENDED, CANCELLED
    }
}