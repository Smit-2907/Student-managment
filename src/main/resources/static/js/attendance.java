package your.package.name.entity;

import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
public class Attendance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDate date;

    private String status; // PRESENT / ABSENT

    @ManyToOne
    private User student;

    @ManyToOne
    private Subject subject;

    // getters and setters
}
