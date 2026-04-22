package com.tientien.tntt.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalTime;

@Data
public class AttendanceConfigRequest {

    @NotNull(message = "Day of week is required")
    private Integer dayOfWeek;  // 0=Chủ nhật, 1=Thứ 2, ..., 6=Thứ 7

    @NotNull(message = "Start time is required")
    private LocalTime startTime;

    @NotNull(message = "Late threshold is required")
    private LocalTime lateThreshold;

    private String description;

    private Boolean isActive = true;
}
