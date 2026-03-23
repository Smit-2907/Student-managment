package com.sahaj.studentmanagement.studentmanagement.controller;

import com.sahaj.studentmanagement.studentmanagement.repository.StudentRepository;
import com.sahaj.studentmanagement.studentmanagement.entity.Student;
import com.sahaj.studentmanagement.studentmanagement.entity.Task;
import com.sahaj.studentmanagement.studentmanagement.repository.TaskRepository;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.time.LocalDate;

@Controller
public class FacultyController {

    private final StudentRepository studentRepository;
    private final TaskRepository taskRepository;

    public FacultyController(StudentRepository studentRepository,
                             TaskRepository taskRepository) {
        this.studentRepository = studentRepository;
        this.taskRepository = taskRepository;
    }

    // ✅ FACULTY DASHBOARD
    @GetMapping("/faculty/dashboard")
    public String facultyDashboard(Model model,
                                   @RequestParam(required = false) Boolean taskSuccess) {

        model.addAttribute("students", studentRepository.findAll());
        model.addAttribute("tasks", taskRepository.findAll());
        // 🔥 SUCCESS MESSAGE
        if (taskSuccess != null && taskSuccess) {
            model.addAttribute("message", "Task assigned successfully!");
        }

        return "faculty-dashboard";
    }

    // ✅ ASSIGN TASK (🔥 THIS WAS MISSING)
    @PostMapping("/faculty/assign-task")
    public String assignTask(
            @RequestParam String title,
            @RequestParam String description,
            @RequestParam String deadline,
            @RequestParam String priority,
            @RequestParam(required = false) List<Long> studentIds
    ) {

        System.out.println("TASK ASSIGN HIT");

        // 🔥 Convert date
        LocalDate parsedDate = LocalDate.parse(deadline);

        // 🔥 If "Assign to All" (no checkbox selected)
        if (studentIds == null || studentIds.isEmpty()) {
            List<Student> allStudents = studentRepository.findAll();

            for (Student student : allStudents) {
                Task task = new Task();
                task.setTitle(title);
                task.setDescription(description);
                task.setDeadline(parsedDate);
                task.setPriority(priority);
                task.setStatus("PENDING"); // 🔥 ADD THIS
                task.setStudent(student);

                task.setStatus("PENDING");  // 🔥 MUST ADD
                taskRepository.save(task);
            }
        } else {
            // 🔥 Assign to selected students
            for (Long studentId : studentIds) {
                Student student = studentRepository.findById(studentId).orElse(null);

                if (student != null) {
                    Task task = new Task();
                    task.setTitle(title);
                    task.setDescription(description);
                    task.setDeadline(parsedDate);
                    task.setPriority(priority);
                    task.setStudent(student);

                    taskRepository.save(task);
                }
            }
        }

        return "redirect:/faculty/dashboard?taskSuccess=true";
    }
}