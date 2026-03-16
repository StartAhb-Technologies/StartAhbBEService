package startup.backend.entity;
import jakarta.persistence.*;
import lombok.*;
import startup.backend.enums.AccessType;

import java.time.LocalDateTime;

@Entity
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FileShare {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private FileRecord file;

    //@ManyToOne
    private Long sharedWith;  // refer to userId in Auth service

    @Enumerated(EnumType.STRING)
    private AccessType accessType;

    private LocalDateTime expiresAt;
}