package startup.backend.entity.timesheet;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.List;


@Entity
@Table(name = "timesheet_entries")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TimesheetEntry {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId;  //from auth service

    @Column(name = "work_date", nullable = false)
    private LocalDate workDate;  // In standered ISO e.g., 2025-06-25  but in get call we need send like "25/06/2025"

    @Column(name = "hours_worked")
    private Double hoursWorked;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "timesheet_id")
    private Timesheet timesheet;



//    @ManyToOne
//    @JoinColumn(name = "timesheet_id", nullable = false)
//    @JsonIgnore
//    private Timesheet timesheet;
//    void get()
//    {
//        //"2025-06-25" read from client -0> convert to localDate
//
//        // String wants to convert to LocalDate use Parse();
//
//        LocalDate.parse("2025-06-25"); // default ISO 2025-06-25
//        LocalDate.parse("2025-06-25",DateTimeFormatter.ofPattern("dd/MM/yyyy")); // if read as String from Client
//
//        YearMonth year; /// default 2025-22
//        year.format(DateTimeFormatter.ofPattern("MM/yyyy"));
//       // From LocalDate only but into different format then use Format
//
//        workDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
//
//        // String -> LocalDate (of specific pattern) -> LocalDate.parse("",pattern)
//        // LocalDate -> LocalDate (of specific pattern) -> localDate.format(pattern); // yyyy MM dd
//}

}
