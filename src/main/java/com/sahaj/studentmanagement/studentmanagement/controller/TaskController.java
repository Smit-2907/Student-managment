//package com.sahaj.studentmanagement.studentmanagement.controller;
//
//import com.sahaj.studentmanagement.studentmanagement.entity.Task;
//import com.sahaj.studentmanagement.studentmanagement.repository.TaskRepository;
//import org.springframework.web.bind.annotation.*;
//
//import java.util.List;
//
//@RestController
//@RequestMapping("/api/tasks")
//@CrossOrigin
//public class TaskController {
//
//    private final TaskRepository taskRepository;
//
//    public TaskController(TaskRepository taskRepository) {
//        this.taskRepository = taskRepository;
//    }
//
//    @GetMapping
//    public List<Task> getAllTasks() {
//        return taskRepository.findAll();
//    }
//}
