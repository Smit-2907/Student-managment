package com.sahaj.studentmanagement.studentmanagement.services;

import com.sahaj.studentmanagement.studentmanagement.entity.Student;
import java.util.List;

public interface StudentService {

    Student saveStudent(Student student);

    List<Student> getAllStudents();

    Student getStudentById(Long id);

    void deleteStudent(Long id);

    // ✅ ADD THIS
    List<Student> getStudentsBySubject(String subject);
}