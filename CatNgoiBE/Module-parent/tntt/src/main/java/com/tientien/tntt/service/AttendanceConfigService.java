package com.tientien.tntt.service;

import com.tientien.common.response.ApiResponse;
import com.tientien.tntt.entity.AttendanceConfig;
import org.springframework.http.ResponseEntity;

import java.time.LocalTime;

public interface AttendanceConfigService {

    ResponseEntity<ApiResponse<AttendanceConfig>> getCurrentConfig();

    ResponseEntity<ApiResponse<AttendanceConfig>> saveConfig(
            Integer dayOfWeek,
            LocalTime startTime,
            LocalTime lateThreshold,
            String description,
            String createdBy);

    ResponseEntity<ApiResponse<AttendanceConfig>> updateConfig(
            Long id,
            Integer dayOfWeek,
            LocalTime startTime,
            LocalTime lateThreshold,
            String description,
            Boolean isActive,
            String updatedBy);
}
