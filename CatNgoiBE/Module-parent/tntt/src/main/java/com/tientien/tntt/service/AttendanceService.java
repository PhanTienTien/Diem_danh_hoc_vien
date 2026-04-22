package com.tientien.tntt.service;

import com.tientien.common.response.ApiResponse;
import com.tientien.tntt.dto.AttendanceRecordRequest;
import com.tientien.tntt.dto.ClassAttendanceSummaryRequest;
import com.tientien.tntt.entity.Attendance;
import com.tientien.tntt.entity.Student;
import com.tientien.tntt.entity.Attendance.AttendanceStatus;
import com.tientien.tntt.repository.AttendanceRepository;
import com.tientien.tntt.repository.StudentRepository;
import com.tientien.common.exception.BusinessException;
import com.tientien.common.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public interface AttendanceService {

    ResponseEntity<ApiResponse<Attendance>> recordAttendance(Long studentId, AttendanceStatus status, String notes, String recordedBy);

    ResponseEntity<ApiResponse<Attendance>> recordAttendanceByQrCode(String qrCode, Long classId, String recordedBy, LocalDateTime clientCheckInTime);

    ResponseEntity<ApiResponse<List<Attendance>>> getAttendanceByStudent(Long studentId, LocalDate startDate, LocalDate endDate, Pageable pageable);

    ResponseEntity<ApiResponse<Page<Attendance>>> searchAttendance(Long studentId, LocalDate startDate, LocalDate endDate,
                                                              AttendanceStatus status, Pageable pageable);

    ResponseEntity<ApiResponse<List<Attendance>>> getAttendanceByDate(LocalDate date);

    ResponseEntity<ApiResponse<Long>> getAttendanceStats(Long studentId, LocalDate startDate, LocalDate endDate);

    List<Attendance> recordBatchAttendance(List<AttendanceRecordRequest> requests, String recordedBy);

    ResponseEntity<ApiResponse<List<com.tientien.tntt.entity.Student>>> getStudentsInClassForAttendance(Long classId, String academicYear);

    ResponseEntity<ApiResponse<Void>> saveClassAttendanceSummary(ClassAttendanceSummaryRequest request, String recordedBy);
}
