package com.tientien.tntt.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WeeklyStudentReportDTO {
    private Integer stt;
    private String studentCode;
    private String christianName;
    private String fullName;
    private Integer totalSessions;
    private Integer present;
    private Integer absent;
    private Integer late;
    private Double attendanceRate;
}
