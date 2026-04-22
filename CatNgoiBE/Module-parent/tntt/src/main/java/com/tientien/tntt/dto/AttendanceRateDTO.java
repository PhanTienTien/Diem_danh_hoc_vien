package com.tientien.tntt.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AttendanceRateDTO {
    
    private Long studentId;
    private String studentCode;
    private String fullName;
    private Double attendanceRate;
    private Long totalSessions;
    private Long attendedSessions;
    private Long absentSessions;
    private Long lateSessions;
    private Long excusedSessions;
    private LocalDate startDate;
    private LocalDate endDate;
}
