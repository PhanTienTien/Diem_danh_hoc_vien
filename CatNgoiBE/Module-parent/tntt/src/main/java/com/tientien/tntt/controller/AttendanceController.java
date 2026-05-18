package com.tientien.tntt.controller;

import com.tientien.common.response.ApiResponse;
import com.tientien.tntt.dto.AttendanceRecordRequest;
import com.tientien.tntt.dto.ClassAttendanceSummaryRequest;
import com.tientien.tntt.dto.QrAttendanceRequest;
import com.tientien.tntt.entity.Attendance;
import com.tientien.tntt.entity.Attendance.AttendanceStatus;
import com.tientien.tntt.service.AttendanceService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Validated
@RestController
@RequestMapping("/api/attendance")
@RequiredArgsConstructor
public class AttendanceController {
    
    private final AttendanceService attendanceService;
    
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'GLV')")
    public ResponseEntity<ApiResponse<Attendance>> recordAttendance(@Valid @RequestBody AttendanceRecordRequest request) {
        return attendanceService.recordAttendance(request.getStudentId(), request.getStatus(), request.getNotes(), getCurrentUsername());
    }
    
    @PostMapping("/batch")
    @PreAuthorize("hasAnyRole('ADMIN', 'GLV')")
    public ResponseEntity<ApiResponse<List<Attendance>>> recordBatchAttendance(@Valid @RequestBody List<AttendanceRecordRequest> requests) {
        List<Attendance> attendances = attendanceService.recordBatchAttendance(requests, getCurrentUsername());
        return ResponseEntity.ok(ApiResponse.success(attendances));
    }
    
    @PostMapping("/qr")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Attendance>> recordAttendanceByQr(@RequestBody QrAttendanceRequest request) {
        return attendanceService.recordAttendanceByQrCode(request.getQrCode(), request.getClassId(), getCurrentUsername(), request.getCheckInTime());
    }
    
    @GetMapping("/student/{studentId}")
    public ResponseEntity<ApiResponse<List<Attendance>>> getStudentAttendance(
            @PathVariable Long studentId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        
        return attendanceService.getAttendanceByStudent(studentId, startDate, endDate, PageRequest.of(0, 10));
    }
    
    @GetMapping("/date/{date}")
    @PreAuthorize("hasAnyRole('ADMIN', 'GLV', 'USER')")
    public ResponseEntity<ApiResponse<List<Attendance>>> getAttendanceByDate(
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        
        return attendanceService.getAttendanceByDate(date);
    }
    
    @GetMapping("/search")
    @PreAuthorize("hasAnyRole('ADMIN', 'GLV', 'USER')")
    public ResponseEntity<ApiResponse<Page<Attendance>>> searchAttendance(
            @RequestParam(required = false) Long studentId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) AttendanceStatus status,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        return attendanceService.searchAttendance(studentId, startDate, endDate, status, pageable);
    }
    
    @GetMapping("/stats/{studentId}")
    public ResponseEntity<ApiResponse<Long>> getAttendanceStats(
            @PathVariable Long studentId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

        return attendanceService.getAttendanceStats(studentId, startDate, endDate);
    }

    @GetMapping("/class/{classId}/students")
    @PreAuthorize("hasAnyRole('ADMIN', 'GLV', 'USER')")
    public ResponseEntity<ApiResponse<List<com.tientien.tntt.entity.Student>>> getStudentsInClassForAttendance(
            @PathVariable Long classId,
            @RequestParam String academicYear) {

        return attendanceService.getStudentsInClassForAttendance(classId, academicYear);
    }

    @PostMapping("/summary")
    @PreAuthorize("hasAnyRole('ADMIN', 'GLV')")
    public ResponseEntity<ApiResponse<Void>> saveClassAttendanceSummary(@Valid @RequestBody ClassAttendanceSummaryRequest request) {
        return attendanceService.saveClassAttendanceSummary(request, getCurrentUsername());
    }

    private String getCurrentUsername() {
        org.springframework.security.core.Authentication authentication = 
            org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null) {
            return authentication.getName();
        }
        return "system";
    }
}
