package com.sahaj.studentmanagement.studentmanagement.controller;

import com.sahaj.studentmanagement.studentmanagement.entity.User;
import com.sahaj.studentmanagement.studentmanagement.repository.FacultyRepository;
import com.sahaj.studentmanagement.studentmanagement.services.UserService;
import com.sahaj.studentmanagement.studentmanagement.services.EmailService;
import com.sahaj.studentmanagement.studentmanagement.entity.Student;
import com.sahaj.studentmanagement.studentmanagement.repository.StudentRepository;
import com.sahaj.studentmanagement.studentmanagement.entity.Faculty;
import com.sahaj.studentmanagement.studentmanagement.repository.FacultyRepository;

import org.springframework.stereotype.Controller;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final UserService userService;
    private final EmailService emailService;
    private final PasswordEncoder passwordEncoder;
    private final FacultyRepository facultyRepository;
    private final StudentRepository studentRepository;

    public AdminController(UserService userService, EmailService emailService, PasswordEncoder passwordEncoder, StudentRepository studentRepository, FacultyRepository facultyRepository) {
        this.userService = userService;
        this.emailService = emailService;
        this.passwordEncoder = passwordEncoder;
        this.studentRepository = studentRepository;
        this.facultyRepository = facultyRepository;
    }

    // ✅ Admin Dashboard
    @GetMapping("/dashboard")
    public String adminDashboard() {
        return "admin-dashboard";
    }

    // ✅ Register Student / Faculty
    @PostMapping("/register")
    public String registerUser(@RequestParam String name,
                               @RequestParam String email,
                               @RequestParam String role,
                               @RequestParam(defaultValue = "false") boolean sendEmail) {

        // 🔴 Check duplicate email
        if (userService.existsByEmail(email)) {
            return "redirect:/admin/dashboard?error=email_exists";
        }

        User user = new User();

        user.setName(name);
        user.setEmail(email);

        // 🔐 Generate random password
        String password = UUID.randomUUID().toString().replace("-", "").substring(0, 8);

        user.setPassword(passwordEncoder.encode(password));
        user.setRole("ROLE_" + role.toUpperCase());

// 🔥 SAVE USER AND CAPTURE
        User savedUser = userService.saveUser(user);

// 👨‍🎓 STUDENT
        if (role.equalsIgnoreCase("STUDENT")) {

            Student student = new Student();
            student.setName(name);
            student.setEmail(email);
            student.setUser(savedUser); // ✅ FIXED

            studentRepository.save(student);
        }

// 👨‍🏫 FACULTY
        if (role.equalsIgnoreCase("FACULTY")) {

            Faculty faculty = new Faculty();
            faculty.setName(name);
            faculty.setEmail(email);
            faculty.setUser(savedUser); // ✅ FIXED

            facultyRepository.save(faculty);
        }

// 📧 EMAIL
        if (sendEmail) {
            emailService.sendCredentials(email, password);
        }

        return "redirect:/admin/dashboard?success=true&email=" + email + "&password=" + password;
    }
}