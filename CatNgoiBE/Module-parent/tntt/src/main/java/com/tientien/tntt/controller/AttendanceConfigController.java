package com.tientien.tntt.controller;

import com.tientien.common.response.ApiResponse;
import com.tientien.tntt.dto.AttendanceConfigRequest;
import com.tientien.tntt.entity.AttendanceConfig;
import com.tientien.tntt.service.AttendanceConfigService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/attendance/config")
@RequiredArgsConstructor
public class AttendanceConfigController {

    private final AttendanceConfigService configService;

    @GetMapping
    public ResponseEntity<ApiResponse<AttendanceConfig>> getCurrentConfig() {
        return configService.getCurrentConfig();
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'QUAN_LY_TNTT')")
    public ResponseEntity<ApiResponse<AttendanceConfig>> saveConfig(
            @Valid @RequestBody AttendanceConfigRequest request) {
        return configService.saveConfig(
                request.getDayOfWeek(),
                request.getStartTime(),
                request.getLateThreshold(),
                request.getDescription(),
                getCurrentUsername());
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'QUAN_LY_TNTT')")
    public ResponseEntity<ApiResponse<AttendanceConfig>> updateConfig(
            @PathVariable Long id,
            @Valid @RequestBody AttendanceConfigRequest request) {
        return configService.updateConfig(
                id,
                request.getDayOfWeek(),
                request.getStartTime(),
                request.getLateThreshold(),
                request.getDescription(),
                request.getIsActive(),
                getCurrentUsername());
    }

    private String getCurrentUsername() {
        org.springframework.security.core.Authentication authentication =
                org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null) {
            return authentication.getName();
        }
        return "system";
    }
}
