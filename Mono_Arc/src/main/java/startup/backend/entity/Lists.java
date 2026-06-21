package startup.backend.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.DynamicUpdate;

import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "lists")
@Getter
@Setter
@ToString(exclude = "space")
@NoArgsConstructor
@AllArgsConstructor
@Builder
@DynamicUpdate
public class Lists  extends AuditableEntity{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false,unique = true)
    private String name;

    private Integer position;

    @ManyToOne
    @JoinColumn(name="space_id",nullable = false)
    @JsonIgnore
    private Space space;

    @OneToMany(mappedBy = "lists",cascade = CascadeType.REMOVE)
    List<Task> tasks;

    // Optimistic
    @Version
    private int version;
}
