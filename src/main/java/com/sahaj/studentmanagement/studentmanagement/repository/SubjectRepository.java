package com.sahaj.studentmanagement.studentmanagement.repository;



import com.sahaj.studentmanagement.studentmanagement.entity.Subject;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SubjectRepository extends JpaRepository<Subject, Long> {

}
