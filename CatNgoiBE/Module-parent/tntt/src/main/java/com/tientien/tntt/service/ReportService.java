package com.tientien.tntt.service;

import com.tientien.common.response.ApiResponse;
import com.tientien.tntt.dto.MonthlyReportDTO;
import com.tientien.tntt.dto.StudentRankingDTO;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

public interface ReportService {
    
    ResponseEntity<ApiResponse<MonthlyReportDTO>> generateMonthlyReport(YearMonth yearMonth, Long classId);
    
    ResponseEntity<byte[]> exportMonthlyReportToExcel(YearMonth yearMonth, Long classId);
    
    ResponseEntity<byte[]> exportMonthlyReportToPdf(YearMonth yearMonth, Long classId);
    
    ResponseEntity<ApiResponse<List<StudentRankingDTO>>> getTopAttendanceStudents(
            LocalDate startDate, LocalDate endDate, String academicYear, Long classId, int limit);

    // No limit: this is a compliance/warning list, not a top-N ranking — every student
    // with at least 1 effective absence must be visible, or an at-risk student could
    // silently be hidden behind others with more absences.
    ResponseEntity<ApiResponse<List<StudentRankingDTO>>> getLowAttendanceStudents(
            LocalDate startDate, LocalDate endDate, String academicYear, Long classId);
}
