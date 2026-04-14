package com.sahaj.studentmanagement.studentmanagement;

import com.sahaj.studentmanagement.studentmanagement.entity.User;
import com.sahaj.studentmanagement.studentmanagement.entity.Faculty;
import com.sahaj.studentmanagement.studentmanagement.entity.Student;
import com.sahaj.studentmanagement.studentmanagement.repository.UserRepository;
import com.sahaj.studentmanagement.studentmanagement.repository.FacultyRepository;
import com.sahaj.studentmanagement.studentmanagement.repository.StudentRepository;
import com.sahaj.studentmanagement.studentmanagement.repository.SubjectRepository;
import com.sahaj.studentmanagement.studentmanagement.entity.Subject;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication
@EnableAsync
public class StudentManagementApplication {

    public static void main(String[] args) {
        SpringApplication.run(StudentManagementApplication.class, args);
    }

    @Bean
    public org.springframework.web.client.RestTemplate restTemplate() {
        return new org.springframework.web.client.RestTemplate();
    }

    @Bean
    public CommandLineRunner setupDefaultUsers(UserRepository userRepository, 
                                               FacultyRepository facultyRepository,
                                               StudentRepository studentRepository, 
                                               SubjectRepository subjectRepository,
                                               PasswordEncoder passwordEncoder) {
        return args -> {
            // 👮 ADMIN
            String adminEmail = "admin@portal.com";
            if (userRepository.findByEmail(adminEmail).isEmpty()) {
                User admin = new User();
                admin.setName("Admin User");
                admin.setEmail(adminEmail);
                admin.setPassword(passwordEncoder.encode("admin123"));
                admin.setRole("ROLE_ADMIN");
                userRepository.save(admin);
                System.out.println("✅ OK: Default Admin created.");
            }

            // 👨‍🏫 FACULTY
            String facultyEmail = "faculty@portal.com";
            if (userRepository.findByEmail(facultyEmail).isEmpty()) {
                User fUser = new User();
                fUser.setName("Prof. Sahaj");
                fUser.setEmail(facultyEmail);
                fUser.setRole("ROLE_FACULTY");
                fUser.setPassword(passwordEncoder.encode("faculty123"));
                userRepository.save(fUser);

                Faculty faculty = facultyRepository.findByEmail(facultyEmail);
                if (faculty == null) {
                    faculty = new Faculty();
                    faculty.setName(fUser.getName());
                    faculty.setEmail(fUser.getEmail());
                    faculty.setUser(fUser);
                    facultyRepository.save(faculty);
                    
                    // 🔥 ADD DEFAULT SUBJECTS
                    String[] defaultSubjects = {"Database Management", "Java Programming", "Web Development"};
                    for(String subName : defaultSubjects) {
                        if(subjectRepository.findByName(subName) == null) {
                            Subject s = new Subject();
                            s.setName(subName);
                            s.setFaculty(faculty);
                            subjectRepository.save(s);
                        }
                    }
                    System.out.println("✅ OK: Default Faculty & Subjects created.");
                }
            }

            // 🎓 STUDENT
            String studentEmail = "student@portal.com";
            if (userRepository.findByEmail(studentEmail).isEmpty()) {
                User sUser = new User();
                sUser.setName("Student Akash");
                sUser.setEmail(studentEmail);
                sUser.setRole("ROLE_STUDENT");
                sUser.setPassword(passwordEncoder.encode("student123"));
                userRepository.save(sUser);

                if (studentRepository.findByEmail(studentEmail) == null) {
                    Student student = new Student();
                    student.setName(sUser.getName());
                    student.setEmail(sUser.getEmail());
                    student.setUser(sUser);
                    studentRepository.save(student);
                    System.out.println("✅ OK: Default Student created.");
                }
            }
        };
    }
}