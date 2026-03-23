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

    @Autowired
    private FacultyRepository facultyRepository;

    @Autowired
    private StudentRepository studentRepository;

    public LoginController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @PostMapping("/register")
    public String registerUser(User user) {

        System.out.println("NAME: " + user.getName());
        System.out.println("EMAIL: " + user.getEmail());
        System.out.println("PASSWORD: " + user.getPassword());
        System.out.println("ROLE: " + user.getRole());

        User savedUser = userRepository.save(user);

        // ✅ AUTO CREATE FACULTY
        if (savedUser.getRole().equals("ROLE_FACULTY")) {

            Faculty faculty = new Faculty();
            faculty.setName(savedUser.getEmail());
            faculty.setEmail(savedUser.getEmail());
            faculty.setUser(savedUser);

            facultyRepository.save(faculty);
        }

        // ✅ AUTO CREATE STUDENT
        if (savedUser.getRole().equals("ROLE_STUDENT")) {

            Student student = new Student();
            student.setName(savedUser.getEmail());
            student.setEmail(savedUser.getEmail());
            student.setUser(savedUser);

            studentRepository.save(student);
        }

        return "redirect:/login?registered";
    }
}