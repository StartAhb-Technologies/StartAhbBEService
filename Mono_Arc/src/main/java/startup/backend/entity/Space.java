package startup.backend.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.DynamicUpdate;

import java.util.List;

@Entity
@Table(name = "space")
@Getter
@Setter
@ToString(exclude = "workspace")
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Builder
@DynamicUpdate
public class Space extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String description;

    @ManyToOne
    @JoinColumn(name = "work_space_id", nullable = false)
    @JsonIgnore
    private WorkSpace workspace;

    @OneToMany(mappedBy = "space",cascade = CascadeType.REMOVE)
    List<Lists> lists;


    // Optimistic
    // helps for only concurrent updates to same space.
    // only for updates not inserts
    @Version
    private Integer version;

}
