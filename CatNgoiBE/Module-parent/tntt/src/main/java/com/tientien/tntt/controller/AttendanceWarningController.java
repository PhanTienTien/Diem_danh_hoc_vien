package com.tientien.tntt.controller;

import com.tientien.common.response.ApiResponse;
import com.tientien.tntt.dto.AcknowledgeWarningRequest;
import com.tientien.tntt.dto.AttendanceWarningDTO;
import com.tientien.tntt.dto.WarningStatsDTO;
import com.tientien.tntt.entity.AttendanceWarning;
import com.tientien.common.enums.WarningLevel;
import com.tientien.tntt.service.AttendanceWarningService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/attendance-warnings")
@RequiredArgsConstructor
public class AttendanceWarningController {

    private final AttendanceWarningService warningService;

    @GetMapping("/student/{studentId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'GLV', 'USER')")
    public ResponseEntity<ApiResponse<List<AttendanceWarningDTO>>> getWarningsByStudent(
            @PathVariable Long studentId) {
        return warningService.getWarningsByStudent(studentId);
    }

    @GetMapping("/unacknowledged")
    @PreAuthorize("hasAnyRole('ADMIN', 'GLV')")
    public ResponseEntity<ApiResponse<List<AttendanceWarningDTO>>> getUnacknowledgedWarnings() {
        return warningService.getUnacknowledgedWarnings();
    }

    @GetMapping("/stats")
    @PreAuthorize("hasAnyRole('ADMIN', 'GLV')")
    public ResponseEntity<ApiResponse<WarningStatsDTO>> getWarningStats() {
        return warningService.getWarningStats();
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'GLV')")
    public ResponseEntity<ApiResponse<AttendanceWarning>> createWarning(
            @RequestParam Long studentId,
            @RequestParam WarningLevel level,
            @RequestParam String reason) {
        return warningService.createWarning(studentId, level, reason, getCurrentUsername());
    }

    @PostMapping("/{warningId}/acknowledge")
    @PreAuthorize("hasAnyRole('ADMIN', 'GLV')")
    public ResponseEntity<ApiResponse<AttendanceWarningDTO>> acknowledgeWarning(
            @PathVariable Long warningId,
            @Valid @RequestBody AcknowledgeWarningRequest request) {
        return warningService.acknowledgeWarning(warningId, getCurrentUsername(), request.getNotes());
    }

    @PostMapping("/{warningId}/acknowledge-simple")
    @PreAuthorize("hasAnyRole('ADMIN', 'GLV')")
    public ResponseEntity<ApiResponse<AttendanceWarningDTO>> acknowledgeWarningSimple(
            @PathVariable Long warningId,
            @RequestParam(required = false) String notes) {
        return warningService.acknowledgeWarning(warningId, getCurrentUsername(), notes);
    }

    @DeleteMapping("/{warningId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteWarning(@PathVariable Long warningId) {
        return warningService.deleteWarning(warningId);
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
