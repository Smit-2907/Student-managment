package com.sahaj.studentmanagement.studentmanagement;

import com.sahaj.studentmanagement.studentmanagement.entity.User;
import com.sahaj.studentmanagement.studentmanagement.entity.Faculty;
import com.sahaj.studentmanagement.studentmanagement.entity.Student;

import com.sahaj.studentmanagement.studentmanagement.repository.UserRepository;
import com.sahaj.studentmanagement.studentmanagement.repository.FacultyRepository;
import com.sahaj.studentmanagement.studentmanagement.repository.StudentRepository;

import org.springframework.stereotype.Controller;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Controller
public class LoginController {

    private final UserRepository userRepository;
    private final FacultyRepository facultyRepository;
    private final StudentRepository studentRepository;
    private final com.sahaj.studentmanagement.studentmanagement.services.EmailService emailService;
    private final org.springframework.security.crypto.password.PasswordEncoder passwordEncoder;

    public LoginController(UserRepository userRepository,
                           FacultyRepository facultyRepository,
                           StudentRepository studentRepository,
                           com.sahaj.studentmanagement.studentmanagement.services.EmailService emailService,
                           org.springframework.security.crypto.password.PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.facultyRepository = facultyRepository;
        this.studentRepository = studentRepository;
        this.emailService = emailService;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @PostMapping("/register")
    public String registerUser(User user) {

        // 🛡️ 1. GEN RANDOM PASSWORD (AS PER PROMPT)
        String rawPassword = java.util.UUID.randomUUID().toString().substring(0, 8);
        System.out.println("----------------------------------------------");
        System.out.println("🚀 REGISTERING NEW USER: " + user.getName());
        System.out.println("📧 EMAIL: " + user.getEmail());
        System.out.println("🔑 GENERATED PASSWORD: " + rawPassword);
        System.out.println("----------------------------------------------");

        // 🛡️ 1.5. CHECK DUPLICATE
        if (userRepository.findByEmail(user.getEmail()).isPresent()) {
            System.err.println("❌ ERROR: Email already exists: " + user.getEmail());
            return "redirect:/login?error=email_exists";
        }

        // 🛡️ 2. ENCODE & SAVE
        user.setPassword(passwordEncoder.encode(rawPassword));
        User savedUser = userRepository.save(user);

        // ✅ AUTO CREATE FACULTY
        if ("ROLE_FACULTY".equals(savedUser.getRole())) {
            Faculty faculty = new Faculty();
            faculty.setName(savedUser.getName()); // Use Name instead of email for better UI
            faculty.setEmail(savedUser.getEmail());
            faculty.setUser(savedUser);
            facultyRepository.save(faculty);
        }

        // ✅ AUTO CREATE STUDENT
        if ("ROLE_STUDENT".equals(savedUser.getRole())) {
            Student student = new Student();
            student.setName(savedUser.getName());
            student.setEmail(savedUser.getEmail());
            student.setUser(savedUser);
            studentRepository.save(student);
        }

        // 📧 3. SEND WELCOME EMAIL (ASYNC)
        emailService.sendCredentials(savedUser.getEmail(), rawPassword);

        return "redirect:/login?registered";
    }
}