package your.package.name.entity;

import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
public class Task {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;

    private String description;

    private String status;

    private String priority;

    private LocalDate dueDate;

    @ManyToOne
    @JoinColumn(name = "student_id")
    private Student student;

    // getters and setters
}
