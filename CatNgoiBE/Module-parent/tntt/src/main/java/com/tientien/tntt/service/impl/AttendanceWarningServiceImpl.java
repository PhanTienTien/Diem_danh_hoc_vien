package com.tientien.tntt.service.impl;

import com.tientien.common.exception.BusinessException;
import com.tientien.common.exception.ErrorCode;
import com.tientien.common.response.ApiResponse;
import com.tientien.tntt.dto.AttendanceWarningDTO;
import com.tientien.tntt.dto.WarningStatsDTO;
import com.tientien.tntt.entity.Attendance;
import com.tientien.tntt.entity.Attendance.AttendanceStatus;
import com.tientien.tntt.entity.AttendanceWarning;
import com.tientien.tntt.entity.Enrollment;
import com.tientien.tntt.entity.Student;
import com.tientien.common.enums.WarningLevel;
import com.tientien.tntt.repository.AttendanceRepository;
import com.tientien.tntt.repository.AttendanceWarningRepository;
import com.tientien.tntt.repository.EnrollmentRepository;
import com.tientien.tntt.repository.StudentRepository;
import com.tientien.tntt.service.AttendanceWarningService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AttendanceWarningServiceImpl implements AttendanceWarningService {

    private final AttendanceWarningRepository warningRepository;
    private final AttendanceRepository attendanceRepository;
    private final StudentRepository studentRepository;
    private final EnrollmentRepository enrollmentRepository;

    private static final int CONSECUTIVE_ABSENCES_THRESHOLD = 2;
    private static final int MONTHLY_ABSENCES_THRESHOLD = 2;
    // Quy đổi: 2 buổi vắng có phép (EXCUSED) = 1 buổi vắng; 3 buổi đi muộn (LATE) liên tiếp = 1 buổi vắng
    private static final int EXCUSED_PER_ABSENCE = 2;
    private static final int LATE_STREAK_PER_ABSENCE = 3;

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void checkAndCreateWarning(Long studentId, String triggeredBy) {
        try {
            Student student = studentRepository.findById(studentId)
                    .orElseThrow(() -> new BusinessException(ErrorCode.STUDENT_NOT_FOUND));

            LocalDate today = LocalDate.now();

            // Kiểm tra nghỉ liên tiếp (quy đổi: ABSENT +1, 3 LATE liên tiếp = +1, ngưỡng WARNING)
            int consecutiveAbsences = countConsecutiveAbsences(studentId, today);
            if (consecutiveAbsences >= CONSECUTIVE_ABSENCES_THRESHOLD) {
                // Kiểm tra đã có cảnh báo WARNING cho ngày hôm nay chưa
                Optional<AttendanceWarning> existingWarning = warningRepository.findByStudentAndLevelAndDate(studentId, WarningLevel.WARNING, today);
                if (existingWarning.isEmpty()) {
                    createWarningInternal(student, WarningLevel.WARNING,
                            String.format("Học sinh nghỉ liên tiếp %d buổi (quy đổi)", consecutiveAbsences),
                            triggeredBy);
                    log.info("Created WARNING for student {}: {} consecutive absences (converted)", student.getStudentCode(), consecutiveAbsences);
                }
            }

            // Kiểm tra nghỉ trong tháng (quy đổi: ABSENT +1, 2 EXCUSED = +1, 3 LATE = +1, ngưỡng CRITICAL)
            int monthlyAbsences = countMonthlyAbsences(studentId, today.getYear(), today.getMonthValue());
            if (monthlyAbsences >= MONTHLY_ABSENCES_THRESHOLD) {
                // Kiểm tra đã có cảnh báo CRITICAL cho ngày hôm nay chưa
                Optional<AttendanceWarning> existingWarning = warningRepository.findByStudentAndLevelAndDate(studentId, WarningLevel.CRITICAL, today);
                if (existingWarning.isEmpty()) {
                    createWarningInternal(student, WarningLevel.CRITICAL,
                            String.format("Học sinh nghỉ %d buổi (quy đổi) trong tháng %d/%d", monthlyAbsences, today.getMonthValue(), today.getYear()),
                            triggeredBy);
                    log.info("Created CRITICAL for student {}: {} monthly absences (converted)", student.getStudentCode(), monthlyAbsences);
                }
            }

        } catch (BusinessException e) {
            log.error("Business error while checking warning: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("Error while checking and creating warning: {}", e.getMessage(), e);
        }
    }

    private AttendanceWarning createWarningInternal(Student student, WarningLevel level, String reason, String createdBy) {
        AttendanceWarning warning = AttendanceWarning.builder()
                .student(student)
                .level(level)
                .reason(reason)
                .warningDate(LocalDate.now())
                .acknowledged(false)
                .createdBy(createdBy)
                .build();

        return warningRepository.save(warning);
    }

    @Override
    @Transactional
    public ResponseEntity<ApiResponse<AttendanceWarning>> createWarning(Long studentId, WarningLevel level, String reason, String createdBy) {
        try {
            Student student = studentRepository.findById(studentId)
                    .orElseThrow(() -> new BusinessException(ErrorCode.STUDENT_NOT_FOUND));

            AttendanceWarning warning = createWarningInternal(student, level, reason, createdBy);

            log.info("Manual warning created for student {}: {} - {}", student.getStudentCode(), level, reason);

            return ResponseEntity.ok()
                    .body(ApiResponse.success("Warning created successfully", warning));

        } catch (BusinessException e) {
            log.error("Business error while creating warning: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage(), e.getMessage()));
        } catch (Exception e) {
            log.error("Error while creating warning: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error(ErrorCode.INTERNAL_SERVER_ERROR.getCode(), "Failed to create warning"));
        }
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseEntity<ApiResponse<List<AttendanceWarningDTO>>> getWarningsByStudent(Long studentId) {
        try {
            studentRepository.findById(studentId)
                    .orElseThrow(() -> new BusinessException(ErrorCode.STUDENT_NOT_FOUND));

            List<AttendanceWarning> warnings = warningRepository.findByStudentId(studentId);
            List<AttendanceWarningDTO> dtos = warnings.stream()
                    .map(this::convertToDTO)
                    .sorted(Comparator.comparing(AttendanceWarningDTO::getCreatedAt).reversed())
                    .collect(Collectors.toList());

            return ResponseEntity.ok()
                    .body(ApiResponse.success("Warnings retrieved successfully", dtos));

        } catch (BusinessException e) {
            log.error("Business error while fetching warnings: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage(), e.getMessage()));
        } catch (Exception e) {
            log.error("Error while fetching warnings: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error(ErrorCode.INTERNAL_SERVER_ERROR.getCode(), "Failed to fetch warnings"));
        }
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseEntity<ApiResponse<List<AttendanceWarningDTO>>> getUnacknowledgedWarnings() {
        try {
            List<AttendanceWarning> warnings = warningRepository.findAllUnacknowledged();
            List<AttendanceWarningDTO> dtos = warnings.stream()
                    .map(this::convertToDTO)
                    .sorted(Comparator.comparing(AttendanceWarningDTO::getCreatedAt).reversed())
                    .collect(Collectors.toList());

            return ResponseEntity.ok()
                    .body(ApiResponse.success("Unacknowledged warnings retrieved successfully", dtos));

        } catch (Exception e) {
            log.error("Error while fetching unacknowledged warnings: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error(ErrorCode.INTERNAL_SERVER_ERROR.getCode(), "Failed to fetch unacknowledged warnings"));
        }
    }

    @Override
    @Transactional
    public ResponseEntity<ApiResponse<AttendanceWarningDTO>> acknowledgeWarning(Long warningId, String acknowledgedBy, String notes) {
        try {
            AttendanceWarning warning = warningRepository.findById(warningId)
                    .orElseThrow(() -> new BusinessException(ErrorCode.ATTENDANCE_NOT_FOUND, "Warning not found"));

            warning.setAcknowledged(true);
            warning.setAcknowledgedBy(acknowledgedBy);
            warning.setAcknowledgedAt(LocalDateTime.now());
            if (notes != null && !notes.isEmpty()) {
                warning.setReason(warning.getReason() + " | Ghi chú xác nhận: " + notes);
            }

            AttendanceWarning updated = warningRepository.save(warning);

            log.info("Warning {} acknowledged by {}", warningId, acknowledgedBy);

            return ResponseEntity.ok()
                    .body(ApiResponse.success("Warning acknowledged successfully", convertToDTO(updated)));

        } catch (BusinessException e) {
            log.error("Business error while acknowledging warning: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage(), e.getMessage()));
        } catch (Exception e) {
            log.error("Error while acknowledging warning: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error(ErrorCode.INTERNAL_SERVER_ERROR.getCode(), "Failed to acknowledge warning"));
        }
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseEntity<ApiResponse<WarningStatsDTO>> getWarningStats() {
        try {
            long totalWarnings = warningRepository.count();
            long unacknowledgedWarnings = warningRepository.countUnacknowledged();

            LocalDate startOfMonth = LocalDate.now().withDayOfMonth(1);
            LocalDate endOfMonth = YearMonth.now().atEndOfMonth();

            List<AttendanceWarning> monthWarnings = warningRepository.findByWarningDateBetween(startOfMonth, endOfMonth);
            long warningCount = monthWarnings.stream().filter(w -> w.getLevel() == WarningLevel.WARNING).count();
            long criticalCount = monthWarnings.stream().filter(w -> w.getLevel() == WarningLevel.CRITICAL).count();

            WarningStatsDTO stats = WarningStatsDTO.builder()
                    .totalWarnings(totalWarnings)
                    .unacknowledgedWarnings(unacknowledgedWarnings)
                    .warningCount(warningCount)
                    .criticalCount(criticalCount)
                    .build();

            return ResponseEntity.ok()
                    .body(ApiResponse.success("Warning stats retrieved successfully", stats));

        } catch (Exception e) {
            log.error("Error while fetching warning stats: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error(ErrorCode.INTERNAL_SERVER_ERROR.getCode(), "Failed to fetch warning stats"));
        }
    }

    @Override
    @Transactional
    public ResponseEntity<ApiResponse<Void>> deleteWarning(Long warningId) {
        try {
            AttendanceWarning warning = warningRepository.findById(warningId)
                    .orElseThrow(() -> new BusinessException(ErrorCode.ATTENDANCE_NOT_FOUND, "Warning not found"));

            warning.setIsDeleted(true);
            warningRepository.save(warning);

            log.info("Warning {} soft deleted", warningId);

            return ResponseEntity.ok()
                    .body(ApiResponse.success("Warning deleted successfully", null));

        } catch (BusinessException e) {
            log.error("Business error while deleting warning: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage(), e.getMessage()));
        } catch (Exception e) {
            log.error("Error while deleting warning: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error(ErrorCode.INTERNAL_SERVER_ERROR.getCode(), "Failed to delete warning"));
        }
    }

    @Override
    @Transactional(readOnly = true)
    public int countConsecutiveAbsences(Long studentId, LocalDate fromDate) {
        // Lấy lịch sử điểm danh sắp xếp theo ngày giảm dần
        List<Attendance> attendances = attendanceRepository.findByStudentId(studentId);

        // Lọc và sắp xếp theo ngày giảm dần (mới nhất trước)
        List<Attendance> sortedAttendances = attendances.stream()
                .filter(a -> !a.getIsDeleted())
                .filter(a -> !a.getAttendanceDate().isAfter(fromDate))
                .sorted(Comparator.comparing(Attendance::getAttendanceDate).reversed())
                .collect(Collectors.toList());

        int consecutiveCount = 0;
        int lateStreak = 0;

        for (Attendance attendance : sortedAttendances) {
            AttendanceStatus status = attendance.getStatus();
            if (status == AttendanceStatus.ABSENT) {
                consecutiveCount++;
                lateStreak = 0;
            } else if (status == AttendanceStatus.LATE) {
                // 3 buổi đi muộn liên tiếp quy đổi = 1 buổi vắng
                lateStreak++;
                if (lateStreak == LATE_STREAK_PER_ABSENCE) {
                    consecutiveCount++;
                    lateStreak = 0;
                }
            } else if (status == AttendanceStatus.PRESENT) {
                // Đi học đúng giờ thì dừng đếm và reset chuỗi đi muộn
                break;
            }
            // EXCUSED (có phép) không tính là nghỉ, không reset chuỗi liên tiếp/chuỗi đi muộn
        }

        return consecutiveCount;
    }

    @Override
    @Transactional(readOnly = true)
    public int countMonthlyAbsences(Long studentId, int year, int month) {
        YearMonth yearMonth = YearMonth.of(year, month);
        LocalDate startOfMonth = yearMonth.atDay(1);
        LocalDate endOfMonth = yearMonth.atEndOfMonth();

        List<Attendance> attendances = attendanceRepository.findByStudentIdAndAttendanceDateBetween(
                studentId, startOfMonth, endOfMonth);

        List<Attendance> activeAttendances = attendances.stream()
                .filter(a -> !a.getIsDeleted())
                .collect(Collectors.toList());

        long absentCount = activeAttendances.stream()
                .filter(a -> a.getStatus() == AttendanceStatus.ABSENT)
                .count();
        long excusedCount = activeAttendances.stream()
                .filter(a -> a.getStatus() == AttendanceStatus.EXCUSED)
                .count();
        long lateCount = activeAttendances.stream()
                .filter(a -> a.getStatus() == AttendanceStatus.LATE)
                .count();

        // Quy đổi: 2 EXCUSED = 1 vắng, 3 LATE = 1 vắng
        return (int) (absentCount + excusedCount / EXCUSED_PER_ABSENCE + lateCount / LATE_STREAK_PER_ABSENCE);
    }

    private AttendanceWarningDTO convertToDTO(AttendanceWarning warning) {
        String className = null;
        if (warning.getStudent() != null) {
            List<Enrollment> enrollments = enrollmentRepository.findByStudentId(warning.getStudent().getId());
            if (!enrollments.isEmpty()) {
                className = enrollments.get(0).getClassEntity().getClassName();
            }
        }

        return AttendanceWarningDTO.builder()
                .id(warning.getId())
                .studentId(warning.getStudent() != null ? warning.getStudent().getId() : null)
                .studentCode(warning.getStudent() != null ? warning.getStudent().getStudentCode() : null)
                .studentName(warning.getStudent() != null ? warning.getStudent().getFullName() : null)
                .className(className)
                .level(warning.getLevel())
                .reason(warning.getReason())
                .warningDate(warning.getWarningDate())
                .acknowledged(warning.getAcknowledged())
                .acknowledgedBy(warning.getAcknowledgedBy())
                .acknowledgedAt(warning.getAcknowledgedAt())
                .createdAt(warning.getCreatedAt())
                .createdBy(warning.getCreatedBy())
                .build();
    }
}
