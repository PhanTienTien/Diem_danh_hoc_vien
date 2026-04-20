package com.tientien.tntt.service;

import com.tientien.common.response.ApiResponse;
import com.tientien.tntt.dto.MonthlyReportDTO;
import org.springframework.http.ResponseEntity;

import java.time.YearMonth;

public interface ReportService {
    
    ResponseEntity<ApiResponse<MonthlyReportDTO>> generateMonthlyReport(YearMonth yearMonth, Long classId);
    
    ResponseEntity<byte[]> exportMonthlyReportToExcel(YearMonth yearMonth, Long classId);
    
    ResponseEntity<byte[]> exportMonthlyReportToPdf(YearMonth yearMonth, Long classId);
}
