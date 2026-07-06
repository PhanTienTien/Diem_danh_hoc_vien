package com.tientien.tntt.service.impl;

import com.tientien.common.response.ApiResponse;
import com.tientien.tntt.entity.AttendanceConfig;
import com.tientien.tntt.repository.AttendanceConfigRepository;
import com.tientien.tntt.service.AttendanceConfigService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class AttendanceConfigServiceImpl implements AttendanceConfigService {

    private final AttendanceConfigRepository configRepository;

    private static final org.slf4j.Logger logger = org.slf4j.LoggerFactory.getLogger(AttendanceConfigServiceImpl.class);

    @Override
    public ResponseEntity<ApiResponse<AttendanceConfig>> getCurrentConfig() {
        try {
            Optional<AttendanceConfig> config = configRepository.findFirstByIsActiveTrueOrderByCreatedAtDesc();

            if (config.isPresent()) {
                return ResponseEntity.ok()
                        .body(ApiResponse.success("Config retrieved successfully", config.get()));
            } else {
                // Return default config: Sunday 7:30-7:40 if no active config exists
                AttendanceConfig defaultConfig = AttendanceConfig.builder()
                        .dayOfWeek(0)  // Sunday
                        .startTime(LocalTime.of(7, 30))
                        .lateThreshold(LocalTime.of(7, 40))
                        .isActive(true)
                        .description("Mặc định: Sáng Chủ nhật hàng tuần từ 7h30-7h40")
                        .build();
                return ResponseEntity.ok()
                        .body(ApiResponse.success("No active config found, returning default", defaultConfig));
            }
        } catch (Exception e) {
            logger.error("Error fetching attendance config: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("INTERNAL_ERROR", "Failed to fetch config"));
        }
    }

    @Override
    @Transactional
    public ResponseEntity<ApiResponse<AttendanceConfig>> saveConfig(
            Integer dayOfWeek,
            LocalTime startTime,
            LocalTime lateThreshold,
            String description,
            String createdBy) {
        try {
            // Validate: lateThreshold must be after startTime
            if (!lateThreshold.isAfter(startTime)) {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("INVALID_TIME", "Late threshold must be after start time"));
            }

            // Default to Sunday (0) if dayOfWeek not provided
            if (dayOfWeek == null) {
                dayOfWeek = 0;
            }

            // Deactivate existing active config
            configRepository.findFirstByIsActiveTrueOrderByCreatedAtDesc()
                    .ifPresent(existing -> {
                        existing.setIsActive(false);
                        existing.setUpdatedBy(createdBy);
                        configRepository.save(existing);
                    });

            AttendanceConfig config = AttendanceConfig.builder()
                    .dayOfWeek(dayOfWeek)
                    .startTime(startTime)
                    .lateThreshold(lateThreshold)
                    .description(description)
                    .isActive(true)
                    .createdBy(createdBy)
                    .updatedBy(createdBy)
                    .build();

            AttendanceConfig saved = configRepository.save(config);
            logger.info("Attendance config created by {}: start={}, late={}",
                    createdBy, startTime, lateThreshold);

            return ResponseEntity.ok()
                    .body(ApiResponse.success("Configuration saved successfully", saved));

        } catch (Exception e) {
            logger.error("Error saving attendance config: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("INTERNAL_ERROR", "Failed to save config"));
        }
    }

    @Override
    @Transactional
    public ResponseEntity<ApiResponse<AttendanceConfig>> updateConfig(
            Long id,
            Integer dayOfWeek,
            LocalTime startTime,
            LocalTime lateThreshold,
            String description,
            Boolean isActive,
            String updatedBy) {
        try {
            Optional<AttendanceConfig> existing = configRepository.findById(id);
            if (existing.isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("CONFIG_NOT_FOUND", "Configuration not found"));
            }

            AttendanceConfig config = existing.get();

            if (dayOfWeek != null) config.setDayOfWeek(dayOfWeek);
            if (startTime != null) config.setStartTime(startTime);
            if (lateThreshold != null) config.setLateThreshold(lateThreshold);
            if (description != null) config.setDescription(description);
            if (isActive != null) config.setIsActive(isActive);
            config.setUpdatedBy(updatedBy);

            // Validate if both times are set
            if (!config.getLateThreshold().isAfter(config.getStartTime())) {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("INVALID_TIME", "Late threshold must be after start time"));
            }

            // Enforce the single-active-config invariant. Without this, activating a row
            // that a stale client session still references (e.g. an old tab left open)
            // would leave a previously-active row also marked active — and
            // findFirstByIsActiveTrueOrderByCreatedAtDesc() picks the newest-by-creation
            // row, which could silently be that older row's stale values instead of
            // whatever was just saved here.
            if (Boolean.TRUE.equals(isActive)) {
                configRepository.findByIsActiveTrue().stream()
                        .filter(other -> !other.getId().equals(id))
                        .forEach(other -> {
                            other.setIsActive(false);
                            other.setUpdatedBy(updatedBy);
                            configRepository.save(other);
                        });
            }

            AttendanceConfig saved = configRepository.save(config);
            logger.info("Attendance config {} updated by {}", id, updatedBy);

            return ResponseEntity.ok()
                    .body(ApiResponse.success("Configuration updated successfully", saved));

        } catch (Exception e) {
            logger.error("Error updating attendance config: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("INTERNAL_ERROR", "Failed to update config"));
        }
    }
}
