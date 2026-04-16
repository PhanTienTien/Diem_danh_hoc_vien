package com.tientien.tntt.service;

import com.tientien.common.response.ApiResponse;
import com.tientien.tntt.entity.AttendanceConfig;
import org.springframework.http.ResponseEntity;

import java.time.LocalTime;

public interface AttendanceConfigService {

    ResponseEntity<ApiResponse<AttendanceConfig>> getCurrentConfig();

    ResponseEntity<ApiResponse<AttendanceConfig>> saveConfig(
            LocalTime startTime,
            LocalTime lateThreshold,
            String description,
            String createdBy);

    ResponseEntity<ApiResponse<AttendanceConfig>> updateConfig(
            Long id,
            LocalTime startTime,
            LocalTime lateThreshold,
            String description,
            Boolean isActive,
            String updatedBy);
}
