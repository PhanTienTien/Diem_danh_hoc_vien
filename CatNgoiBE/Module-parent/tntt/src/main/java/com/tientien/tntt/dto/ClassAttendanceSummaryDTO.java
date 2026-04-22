package com.tientien.tntt.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ClassAttendanceSummaryDTO {
    
    private Long classId;
    private String className;
    private String academicYear;
    private Integer gradeLevel;
    private Double averageAttendanceRate;
    private Long totalStudents;
    private LocalDate startDate;
    private LocalDate endDate;
    private List<StudentAttendanceSummary> studentSummaries;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StudentAttendanceSummary {
        private Long studentId;
        private String studentCode;
        private String fullName;
        private Double attendanceRate;
        private Long attendedSessions;
        private Long totalSessions;
    }
}
