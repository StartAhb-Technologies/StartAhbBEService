package startup.backend.entity;

import jakarta.persistence.*;
import lombok.*;
import startup.backend.enums.LeaveType;

@Entity
@Table(
        name = "leave_balance",
        uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "leave_type"})
)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LeaveBalance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id")
    private Long userId;

    @Enumerated(EnumType.STRING)
    @Column(name = "leave_type")
    private LeaveType leaveType;

    private Integer total;       // yearly quota
    private Integer used;        // how many approved
    private Integer remaining;   // total - used
}
