package com.sahaj.studentmanagement.studentmanagement.controller;

import com.sahaj.studentmanagement.studentmanagement.entity.Attendance;
import com.sahaj.studentmanagement.studentmanagement.entity.Task;
import com.sahaj.studentmanagement.studentmanagement.repository.AttendanceRepository;
import com.sahaj.studentmanagement.studentmanagement.repository.TaskRepository;
import com.sahaj.studentmanagement.studentmanagement.entity.User;
import com.sahaj.studentmanagement.studentmanagement.entity.Student;
import com.sahaj.studentmanagement.studentmanagement.repository.UserRepository;
import com.sahaj.studentmanagement.studentmanagement.repository.StudentRepository;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.time.format.DateTimeFormatter;

import java.util.*;

@RestController
@RequestMapping("/api/student")
@CrossOrigin
public class StudentApiController {

    private final TaskRepository taskRepository;
    private final AttendanceRepository attendanceRepository;
    private final UserRepository userRepository;
    private final StudentRepository studentRepository;


    public StudentApiController(TaskRepository taskRepository,
                                AttendanceRepository attendanceRepository, UserRepository userRepository,
                                StudentRepository studentRepository) {
        this.taskRepository = taskRepository;
        this.attendanceRepository = attendanceRepository;
        this.userRepository = userRepository;
        this.studentRepository = studentRepository;
    }



    // -------- TASKS --------
    @GetMapping("/tasks")
    public List<Map<String, Object>> getStudentTasks(org.springframework.security.core.Authentication authentication) {

        // 🔥 STEP 1: Get logged-in email
        String email = authentication.getName();

        // 🔥 STEP 2: Find user
        User user = userRepository.findByEmail(email).orElse(null);

        // 🔥 STEP 3: Find student
        Student student = studentRepository.findByUser(user);

        // 🔥 STEP 4: Fetch tasks (CORRECT METHOD)
        List<Task> tasks = taskRepository.findByStudent_Id(student.getId());

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMM yyyy");

        List<Map<String, Object>> response = new ArrayList<>();

        for (Task task : tasks) {

            Map<String, Object> map = new HashMap<>();

            map.put("id", task.getId()); // 🔥 IMPORTANT (for later use)
            map.put("title", task.getTitle());
            map.put("description", task.getDescription());

            map.put("deadline",
                    task.getDeadline() != null
                            ? task.getDeadline().format(formatter)
                            : "No deadline"
            );

            map.put("status", task.getStatus());

            response.add(map);
        }

        return response;
    }
    // -------- ATTENDANCE --------
    @GetMapping("/attendance")
    public Map<String, Object> getAttendance(Authentication authentication) {

        String email = authentication.getName();
        User user = userRepository.findByEmail(email).orElse(null);
        Student student = studentRepository.findByUser(user);

        // 🔥 ONLY FOR THIS STUDENT
        List<Attendance> records = attendanceRepository.findByStudentId(student.getId());

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMM yyyy");
        Map<String, List<Map<String, String>>> grouped = new LinkedHashMap<>();

        int presentCount = 0;
        int absentCount = 0;

        for (Attendance record : records) {

            String formattedDate = record.getDate() != null
                    ? record.getDate().format(formatter)
                    : "No Date";

            if ("Present".equalsIgnoreCase(record.getStatus())) {
                presentCount++;
            } else if ("Absent".equalsIgnoreCase(record.getStatus())) {
                absentCount++;
            }

            grouped.putIfAbsent(formattedDate, new ArrayList<>());

            Map<String, String> session = new HashMap<>();
            session.put("sessionName", record.getSessionName() != null ? record.getSessionName() : "Session");
            session.put("status", record.getStatus());

            grouped.get(formattedDate).add(session);
        }

        List<Map<String, Object>> formattedRecords = new ArrayList<>();
        for (String date : grouped.keySet()) {
            Map<String, Object> dayRecord = new HashMap<>();
            dayRecord.put("date", date);
            dayRecord.put("sessions", grouped.get(date));
            formattedRecords.add(dayRecord);
        }

        int totalCount = presentCount + absentCount;
        int percentage = totalCount == 0 ? 0 :
                (int) ((presentCount * 100.0) / totalCount);

        Map<String, Object> response = new HashMap<>();
        response.put("records", formattedRecords);
        response.put("percentage", percentage);
        response.put("presentCount", presentCount);
        response.put("absentCount", absentCount);
        response.put("totalCount", totalCount);

        return response;
    }
    @GetMapping("/status-summary")
    @ResponseBody
    public Map<String, Integer> getStatusSummary(Authentication authentication) {

        String email = authentication.getName();

        User user = userRepository.findByEmail(email).orElse(null);
        Student student = studentRepository.findByUser(user);

        List<Task> tasks = taskRepository.findByStudent_Id(student.getId());

        int pending = 0, submitted = 0, late = 0;

        for (Task t : tasks) {
            if ("PENDING".equals(t.getStatus())) pending++;
            else if ("SUBMITTED".equals(t.getStatus())) submitted++;
            else if ("LATE".equals(t.getStatus())) late++;
        }

        Map<String, Integer> map = new HashMap<>();
        map.put("pending", pending);
        map.put("submitted", submitted);
        map.put("late", late);

        return map;
    }
}
