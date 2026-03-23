package com.sahaj.studentmanagement.studentmanagement.controller;

import com.sahaj.studentmanagement.studentmanagement.entity.Attendance;
import com.sahaj.studentmanagement.studentmanagement.entity.Student;
import com.sahaj.studentmanagement.studentmanagement.entity.Task;
import com.sahaj.studentmanagement.studentmanagement.repository.AttendanceRepository;
import com.sahaj.studentmanagement.studentmanagement.repository.StudentRepository;
import com.sahaj.studentmanagement.studentmanagement.repository.TaskRepository;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api")
@CrossOrigin
public class FacultyApiController {

    private final StudentRepository studentRepository;
    private final AttendanceRepository attendanceRepository;
    private final TaskRepository taskRepository;

    public FacultyApiController(StudentRepository studentRepository,
                                AttendanceRepository attendanceRepository,
                                TaskRepository taskRepository) {
        this.studentRepository = studentRepository;
        this.attendanceRepository = attendanceRepository;
        this.taskRepository = taskRepository;
    }

    // GET all students
    @GetMapping("/students")
    public List<Student> getStudents() {
        return studentRepository.findAll();
    }

    // GET all attendance
    @GetMapping("/attendance")
    public List<Attendance> getAttendance() {
        return attendanceRepository.findAll();
    }

    // GET all tasks
    @GetMapping("/tasks")
    public List<Task> getTasks() {
        return taskRepository.findAll();
    }

    // 🔥 TASK SUBMISSIONS
    @GetMapping("/task-submissions/{title}")
    public List<Map<String, Object>> getTaskSubmissions(@PathVariable String title) {

        List<Task> tasks = taskRepository.findByTitle(title);

        List<Map<String, Object>> response = new ArrayList<>();

        for (Task t : tasks) {

            Map<String, Object> map = new HashMap<>();

            map.put("studentName", t.getStudent().getName());
            map.put("email", t.getStudent().getEmail());
            map.put("status", t.getStatus());

            response.add(map);
        }

        return response;
    }
}