package com.tientien.tntt.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class ClassAttendanceSummaryRequest {

    @NotNull
    private Long classId;

    @NotNull
    private LocalDate attendanceDate;

    @NotNull
    private Integer totalStudents;

    @NotNull
    private Integer presentCount;

    @NotNull
    private Integer lateCount;

    @NotNull
    private Integer absentCount;

    @NotNull
    private Integer excusedCount;

    private String notes;
}
