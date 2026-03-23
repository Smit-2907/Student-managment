package com.sahaj.studentmanagement.studentmanagement.repository;

import com.sahaj.studentmanagement.studentmanagement.entity.Faculty;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FacultyRepository extends JpaRepository<Faculty, Long> {
}