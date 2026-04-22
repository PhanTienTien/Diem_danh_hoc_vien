package com.tientien.tntt.controller;

import com.tientien.common.response.ApiResponse;
import com.tientien.tntt.dto.MonthlyReportDTO;
import com.tientien.tntt.dto.StudentRankingDTO;
import com.tientien.tntt.service.ReportService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {
    
    private final ReportService reportService;
    
    @GetMapping("/monthly")
    @PreAuthorize("hasAnyRole('ADMIN', 'GLV')")
    public ResponseEntity<ApiResponse<MonthlyReportDTO>> generateMonthlyReport(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM") YearMonth yearMonth,
            @RequestParam(required = false) Long classId) {
        
        return reportService.generateMonthlyReport(yearMonth, classId);
    }
    
    @GetMapping("/monthly/excel")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<byte[]> exportMonthlyReportToExcel(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM") YearMonth yearMonth,
            @RequestParam(required = false) Long classId) {
        
        return reportService.exportMonthlyReportToExcel(yearMonth, classId);
    }
    
    @GetMapping("/monthly/pdf")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<byte[]> exportMonthlyReportToPdf(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM") YearMonth yearMonth,
            @RequestParam(required = false) Long classId) {
        
        return reportService.exportMonthlyReportToPdf(yearMonth, classId);
    }
    
    @GetMapping("/top-attendance")
    @PreAuthorize("hasAnyRole('ADMIN', 'GLV', 'USER')")
    public ResponseEntity<ApiResponse<List<StudentRankingDTO>>> getTopAttendanceStudents(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam String academicYear,
            @RequestParam(required = false) Long classId,
            @RequestParam(defaultValue = "10") int limit) {
        
        return reportService.getTopAttendanceStudents(startDate, endDate, academicYear, classId, limit);
    }
    
    @GetMapping("/low-attendance")
    @PreAuthorize("hasAnyRole('ADMIN', 'GLV', 'USER')")
    public ResponseEntity<ApiResponse<List<StudentRankingDTO>>> getLowAttendanceStudents(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam String academicYear,
            @RequestParam(required = false) Long classId,
            @RequestParam(defaultValue = "10") int limit) {
        
        return reportService.getLowAttendanceStudents(startDate, endDate, academicYear, classId, limit);
    }
}
