package startup.backend.entity;

import jakarta.persistence.*;
import lombok.Data;
import startup.backend.enums.LeaveType;

@Entity
@Table(name = "leave_types")
@Data
public class LeaveTypes {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, unique = true)
    private LeaveType name;

    private String description;
    private Integer yearlyQuota;
    private Boolean carryForward;
    private Integer maxPerMonth;

    private Boolean active = true;
}
