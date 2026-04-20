package com.tientien.tntt.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WeeklySummaryDTO {
    private Integer weekNumber;
    private String startDate;
    private String endDate;
    private Double avgPresent;
    private Double avgAbsent;
    private Double avgLate;
    private Integer totalStudents;
}
