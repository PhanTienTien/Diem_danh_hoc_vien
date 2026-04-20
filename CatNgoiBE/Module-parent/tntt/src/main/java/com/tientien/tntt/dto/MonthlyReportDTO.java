package com.tientien.tntt.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MonthlyReportDTO {
    private Integer year;
    private Integer month;
    private String monthName;
    private List<WeeklyStudentReportDTO> week1;
    private List<WeeklyStudentReportDTO> week2;
    private List<WeeklyStudentReportDTO> week3;
    private List<WeeklyStudentReportDTO> week4;
    private List<WeeklyStudentReportDTO> week5;
    private List<WeeklySummaryDTO> weeklySummaries;
    private MonthlySummaryDTO monthlySummary;
}
