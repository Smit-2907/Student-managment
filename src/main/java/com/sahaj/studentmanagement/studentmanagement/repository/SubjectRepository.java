package com.sahaj.studentmanagement.studentmanagement.repository;

import com.sahaj.studentmanagement.studentmanagement.entity.Subject;
import com.sahaj.studentmanagement.studentmanagement.entity.Faculty;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface SubjectRepository extends JpaRepository<Subject, Long> {
    Subject findByName(String name);
    List<Subject> findByFaculty(Faculty faculty);
}
