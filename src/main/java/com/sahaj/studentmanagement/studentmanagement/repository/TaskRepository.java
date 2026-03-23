package com.sahaj.studentmanagement.studentmanagement.repository;

import com.sahaj.studentmanagement.studentmanagement.entity.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {

    List<Task> findByStudent_Id(Long studentId);
    List<Task> findByTitle(String title);
}
