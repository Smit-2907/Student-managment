package com.sahaj.studentmanagement.studentmanagement;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class StudentManagementApplication {

    public static void main(String[] args) {

        // 🔥 TEMPORARY - run once
        System.out.println(new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder().encode("admin123"));
        System.out.println(new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder().encode("yourStudentPassword"));
        System.out.println(new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder().encode("yourFacultyPassword"));

        SpringApplication.run(StudentManagementApplication.class, args);
    }
}