package com.sahaj.studentmanagement.studentmanagement.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "tasks")
public class Task {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;
    private String description;
    private LocalDate deadline;
    private String priority;
    private String status = "PENDING"; // PENDING / SUBMITTED / LATE

    @ManyToOne
    @JoinColumn(name = "student_id")
    private Student student;

    // ===== GETTERS & SETTERS =====

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {   // ✅ FIXED
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {  // ✅ FIXED
        this.description = description;
    }

    public LocalDate getDeadline() {
        return deadline;
    }

    public void setDeadline(LocalDate deadline) {  // ✅ FIXED
        this.deadline = deadline;
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {  // ✅ FIXED
        this.priority = priority;
    }

    public Student getStudent() {
        return student;
    }

    public void setStudent(Student student) {  // ✅ FIXED
        this.student = student;
    }
    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}