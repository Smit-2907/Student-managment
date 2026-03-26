package com.sahaj.studentmanagement.studentmanagement.repository;

import com.sahaj.studentmanagement.studentmanagement.entity.Student;
import com.sahaj.studentmanagement.studentmanagement.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {

    Student findByUser(User user);
    Student findByEmail(String email);

    @Query("SELECT s FROM Student s JOIN s.subjects sub WHERE sub.name = :subject")
    List<Student> findStudentsBySubjectName(@Param("subject") String subject);
}