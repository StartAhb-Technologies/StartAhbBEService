package startup.backend.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.DynamicUpdate;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "tasks")
@Getter
@Setter
@ToString(exclude = {"lists","parent"})
//@ToString(exclude = {"assignees","lists","parent"})
@NoArgsConstructor
@AllArgsConstructor
@Builder
@DynamicUpdate
public class Task {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = true)
    private String description;

    @Enumerated(EnumType.STRING)
    private Status status; // defualt todo

//    @ManyToMany
//    @JoinTable(name ="task_assignees",
//               joinColumns = @JoinColumn(name="task_id"),
//               inverseJoinColumns = @JoinColumn(name="user_id"))
//    @JsonIgnore  // JPA handles deleting task will makes to delete its associate records in join table
//    private Set<User> assignees;  // may need in get call as we need to show to UI on page load

   // needs to maintain separate entity for join table.                               // same user can't assign task twice

    @Enumerated(EnumType.STRING)
    private Priority priority;


    private LocalDateTime startTime; // by default it may null untill logged time

    private LocalDateTime dueTime;  // TODO . start time must be before due time


    @Enumerated(EnumType.STRING)
    private TaskType taskType;


    @ManyToOne
    @JoinColumn(name="list_id",nullable = false)
    @JsonIgnore
    Lists lists;



    // for Task and subtask referencing same table.

    @ManyToOne
    @JoinColumn(name = "parent_id",nullable = true)
    @JsonIgnore
    private Task parent;  // null for Root tasks


    @OneToMany(mappedBy = "parent",cascade = CascadeType.REMOVE) // for now we are not allowing user to create subtask while creating task itself
    private List<Task> subtasks;

    // Optimistic
    @JsonIgnore
    private int version;


    public enum Priority {
        LOW, MEDIUM, HIGH
    }
    public enum TaskType {
        TASK, SUBTASK
    }
    public enum Status {
        TODO, IN_PROGRESS, DONE
    }
}
