package com.sahaj.studentmanagement.studentmanagement.services;

import com.sahaj.studentmanagement.studentmanagement.entity.Task;
import com.sahaj.studentmanagement.studentmanagement.repository.TaskRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TaskServiceImpl implements TaskService {

    private final TaskRepository taskRepository;

    public TaskServiceImpl(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    @Override
    public Task saveTask(Task task) {
        return taskRepository.save(task);
    }

    @Override
    public List<Task> getAllTasks() {
        return taskRepository.findAll();
    }

    @Override
    public List<Task> getTasksByStudentId(Long studentId) {
        return taskRepository.findByStudent_Id(studentId); // ✅ FIXED
    }
}