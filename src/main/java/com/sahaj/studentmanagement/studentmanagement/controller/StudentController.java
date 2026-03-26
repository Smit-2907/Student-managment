package com.sahaj.studentmanagement.studentmanagement.controller;

import com.sahaj.studentmanagement.studentmanagement.entity.Student;
import com.sahaj.studentmanagement.studentmanagement.entity.Task;
import com.sahaj.studentmanagement.studentmanagement.entity.User;
import com.sahaj.studentmanagement.studentmanagement.repository.StudentRepository;
import com.sahaj.studentmanagement.studentmanagement.repository.TaskRepository;
import com.sahaj.studentmanagement.studentmanagement.repository.UserRepository;
import com.sahaj.studentmanagement.studentmanagement.entity.Subject;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ResponseBody;
import java.time.LocalDate;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RequestBody;
import java.util.List;
import com.sahaj.studentmanagement.studentmanagement.repository.SubjectRepository;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class StudentController {

    private final StudentRepository studentRepository;
    private final UserRepository userRepository;
    private final TaskRepository taskRepository;
    private final SubjectRepository subjectRepository;

    public StudentController(StudentRepository studentRepository,
                             UserRepository userRepository,
                             TaskRepository taskRepository, SubjectRepository subjectRepository) {

        this.studentRepository = studentRepository;
        this.userRepository = userRepository;
        this.taskRepository = taskRepository;
        this.subjectRepository = subjectRepository;
    }

    @GetMapping("/student/dashboard")
    public String studentDashboard(Authentication authentication, Model model) {

        String email = authentication.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Student student = studentRepository.findByUser(user);

        List<Task> tasks = taskRepository.findByStudent_Id(student.getId());

        model.addAttribute("username", student.getName());
        model.addAttribute("tasks", tasks);
        model.addAttribute("subjects", subjectRepository.findAll());
        return "student-dashboard";
    }

    @GetMapping("/student/profile")
    public String studentProfile(Model model, Authentication authentication) {

        model.addAttribute("username", authentication.getName());

        return "student-profile";
    }

    @GetMapping("/student/submit-task/{id}")
    public String submitTask(@PathVariable Long id, Authentication authentication) {

        String email = authentication.getName();

        User user = userRepository.findByEmail(email).orElse(null);
        Student student = studentRepository.findByUser(user);

        Task task = taskRepository.findById(id).orElse(null);

        if (task != null && task.getStudent().getId().equals(student.getId())) {

            if (task.getDeadline() != null &&
                    task.getDeadline().isBefore(LocalDate.now())) {

                task.setStatus("LATE");

            } else {
                task.setStatus("SUBMITTED");
            }

            taskRepository.save(task);
        }

        return "redirect:/student/dashboard?submissionSuccess=true";
    }

    // ✅ ADD THIS API
    @GetMapping(value = "/api/students-by-subject/{subject}", produces = "application/json")
    @ResponseBody
    public List<Student> getStudentsBySubject(@PathVariable String subject) {
        return studentRepository.findStudentsBySubjectName(subject);
    }
    @GetMapping("/student/get-my-subjects")
    @ResponseBody
    public List<Subject> getMySubjects(Authentication authentication) {

        String email = authentication.getName();

        User user = userRepository.findByEmail(email).orElse(null);
        Student student = studentRepository.findByUser(user);

        return student.getSubjects();
    }
    @PostMapping("/student/save-subjects")
    @ResponseBody
    public String saveSubjects(@RequestBody List<Long> subjectIds,
                               Authentication authentication) {

        String email = authentication.getName();

        User user = userRepository.findByEmail(email).orElse(null);
        Student student = studentRepository.findByUser(user);

        List<Subject> subjects = subjectRepository.findAllById(subjectIds);

        student.setSubjects(subjects);

        studentRepository.save(student);

        return "success";
    }
}