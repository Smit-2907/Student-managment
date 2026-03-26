package com.sahaj.studentmanagement.studentmanagement.controller;

import com.sahaj.studentmanagement.studentmanagement.entity.*;
import com.sahaj.studentmanagement.studentmanagement.repository.*;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/faculty")
public class FacultyController {

    private final StudentRepository studentRepository;
    private final TaskRepository taskRepository;
    private final AttendanceRepository attendanceRepository;
    private final FacultyRepository facultyRepository;
    private final SubjectRepository subjectRepository;
    private final UserRepository userRepository;

    public FacultyController(StudentRepository studentRepository,
                             TaskRepository taskRepository,
                             AttendanceRepository attendanceRepository,
                             FacultyRepository facultyRepository,
                             SubjectRepository subjectRepository,
                             UserRepository userRepository) {
        this.studentRepository = studentRepository;
        this.taskRepository = taskRepository;
        this.attendanceRepository = attendanceRepository;
        this.facultyRepository = facultyRepository;
        this.subjectRepository = subjectRepository;
        this.userRepository = userRepository;
    }

    private Faculty getCurrentFaculty(Authentication auth) {
        User user = userRepository.findByEmail(auth.getName()).orElse(null);
        return (user != null) ? facultyRepository.findByEmail(user.getEmail()) : null;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model, Authentication auth) {
        Faculty faculty = getCurrentFaculty(auth);
        if (faculty == null) return "redirect:/login";

        model.addAttribute("username", faculty.getName());
        model.addAttribute("faculty", faculty);
        model.addAttribute("students", studentRepository.findAll());
        model.addAttribute("tasks", taskRepository.findAll());
        model.addAttribute("attendanceRecords", attendanceRepository.findAllByOrderByDateDesc());
        model.addAttribute("assignedSubjects", subjectRepository.findByFaculty(faculty));
        
        return "faculty-dashboard";
    }

    @GetMapping("/mark-attendance")
    public String markAttendancePage(Model model, Authentication auth) {
        Faculty faculty = getCurrentFaculty(auth);
        model.addAttribute("subjects", subjectRepository.findByFaculty(faculty));
        model.addAttribute("students", studentRepository.findAll());
        return "mark-attendance";
    }

    @PostMapping("/save-attendance")
    public String saveAttendance(
            @RequestParam String sessionName,
            @RequestParam String date,
            @RequestParam List<Long> studentIds,
            @RequestParam List<String> statuses,
            Model model
    ) {
        LocalDate parsedDate = LocalDate.parse(date);
        int present = 0, absent = 0;

        for (int i = 0; i < studentIds.size(); i++) {
            Long sId = studentIds.get(i);
            String status = (i < statuses.size()) ? statuses.get(i) : "Absent";

            Attendance attendance = new Attendance();
            attendance.setDate(parsedDate);
            attendance.setSessionName(sessionName);
            attendance.setStatus(status);

            Student student = studentRepository.findById(sId).orElse(null);
            if (student != null) {
                attendance.setStudent(student);
                attendanceRepository.save(attendance);
                if ("Present".equalsIgnoreCase(status)) present++;
                else absent++;
            }
        }

        model.addAttribute("sessionName", sessionName);
        model.addAttribute("presentCount", present);
        model.addAttribute("absentCount", absent);
        return "attendance-summary";
    }

    @GetMapping("/reports")
    public String reports(Model model, Authentication auth) {
        Faculty faculty = getCurrentFaculty(auth);
        List<Attendance> allAttendance = attendanceRepository.findAll();
        List<Student> allStudents = studentRepository.findAll();
        List<Task> allTasks = taskRepository.findAll();

        long totalPresent = allAttendance.stream().filter(att -> "Present".equalsIgnoreCase(att.getStatus())).count();
        long totalAbsent = allAttendance.stream().filter(att -> "Absent".equalsIgnoreCase(att.getStatus())).count();
        
        // Per student stats
        List<Map<String, Object>> studentStats = new ArrayList<>();
        for (Student s : allStudents) {
            List<Attendance> sAtt = allAttendance.stream().filter(att -> att.getStudent().getId().equals(s.getId())).collect(Collectors.toList());
            long p = sAtt.stream().filter(att -> "Present".equalsIgnoreCase(att.getStatus())).count();
            long a = sAtt.stream().filter(att -> "Absent".equalsIgnoreCase(att.getStatus())).count();
            long total = p + a;
            int pct = (total == 0) ? 0 : (int) ((p * 100) / total);

            Map<String, Object> map = new HashMap<>();
            map.put("studentName", s.getName());
            map.put("presentCount", p);
            map.put("absentCount", a);
            map.put("percentage", pct);
            studentStats.add(map);
        }

        model.addAttribute("totalPresent", totalPresent);
        model.addAttribute("totalAbsent", totalAbsent);
        model.addAttribute("averageEngage", (totalPresent + totalAbsent == 0) ? 0 : (totalPresent * 100 / (totalPresent + totalAbsent)));
        model.addAttribute("studentStats", studentStats);
        model.addAttribute("tasks", allTasks);
        model.addAttribute("pendingTasks", allTasks.stream().filter(t -> !"SUBMITTED".equals(t.getStatus())).count());
        model.addAttribute("completedTasks", allTasks.stream().filter(t -> "SUBMITTED".equals(t.getStatus())).count());

        return "faculty-reports";
    }

    @PostMapping("/assign-task")
    public String assignTask(@RequestParam String title, @RequestParam String description, 
                             @RequestParam String deadline, @RequestParam String priority,
                             @RequestParam(required = false) List<Long> studentIds) {
        LocalDate parsedDate = LocalDate.parse(deadline);
        List<Student> targets = (studentIds == null || studentIds.isEmpty()) ? studentRepository.findAll() : studentRepository.findAllById(studentIds);

        for (Student s : targets) {
            Task t = new Task();
            t.setTitle(title);
            t.setDescription(description);
            t.setDeadline(parsedDate);
            t.setPriority(priority);
            t.setStatus("PENDING");
            t.setStudent(s);
            taskRepository.save(t);
        }
        return "redirect:/faculty/dashboard?taskSuccess=true";
    }
}