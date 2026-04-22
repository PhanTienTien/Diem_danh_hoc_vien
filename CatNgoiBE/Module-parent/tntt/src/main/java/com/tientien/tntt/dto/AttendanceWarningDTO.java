package com.tientien.tntt.dto;

import com.tientien.common.enums.WarningLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AttendanceWarningDTO {
    private Long id;
    private Long studentId;
    private String studentCode;
    private String studentName;
    private String className;
    private WarningLevel level;
    private String reason;
    private LocalDate warningDate;
    private Boolean acknowledged;
    private String acknowledgedBy;
    private LocalDateTime acknowledgedAt;
    private LocalDateTime createdAt;
    private String createdBy;
}
