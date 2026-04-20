package com.tientien.tntt.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MonthlySummaryDTO {
    private Integer totalStudents;
    private Integer totalSessions;
    private Double avgAttendanceRate;
    private String bestStudent;
    private Double bestStudentRate;
    private String worstStudent;
    private Double worstStudentRate;
}
