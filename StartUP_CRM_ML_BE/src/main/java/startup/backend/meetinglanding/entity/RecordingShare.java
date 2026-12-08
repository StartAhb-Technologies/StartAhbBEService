package startup.backend.meetinglanding.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "recording_shares")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RecordingShare {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "recording_id", nullable = false)
    private Long recordingId;

    @Column(name = "recipient_email", nullable = false)
    private String recipientEmail;

    @Column(name = "shared_by", nullable = false)
    private String sharedBy;

    @Column(name = "shared_at", nullable = false)
    private LocalDateTime sharedAt;
}