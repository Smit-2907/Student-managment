package com.sahaj.studentmanagement.studentmanagement.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;

@Entity
@Data
@Table(name = "attendance")
public class Attendance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDate date;

    private String sessionName;

    private String status; // Present or Absent

    // 🔥 ADD THIS (VERY IMPORTANT)
    @ManyToOne
    @JoinColumn(name = "student_id")
    private Student student;
}