package com.sahaj.studentmanagement.studentmanagement.services;

import com.sahaj.studentmanagement.studentmanagement.entity.Attendance;
import java.util.List;

public interface AttendanceService {

    Attendance markAttendance(Attendance attendance);

    List<Attendance> getAttendanceByStudentId(Long studentId);

}