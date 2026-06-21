package startup.backend.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.DynamicUpdate;

import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "work_spaces")
@Getter
@Setter
@JsonInclude()
//@ToString(exclude = "user")
@NoArgsConstructor
@AllArgsConstructor
@Builder
@DynamicUpdate // only updates which modified fields
public class WorkSpace extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    private String description;

    private Long ownerId;  // one user may have multiple workspaces

  // need to take as feild;

    @OneToMany(mappedBy = "workspace",cascade =  CascadeType.REMOVE)
    List<Space> spaces;

    @Version
    private int version;  // for concurency
                          // when two users (as we have multiple assignes for one workspace)tries update workspace details
                       // works only when read as entity and made chnages and saves back to db.
                    // if we read with native sql queries need consider version feild manually.
}
