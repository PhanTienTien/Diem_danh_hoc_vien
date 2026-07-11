package com.tientien.tntt.service.impl;

import com.tientien.common.response.ApiResponse;
import com.tientien.tntt.dto.AttendanceRecordRequest;
import com.tientien.tntt.dto.ClassAttendanceSummaryRequest;
import com.tientien.tntt.entity.Attendance;
import com.tientien.tntt.entity.AttendanceConfig;
import com.tientien.tntt.entity.ClassAttendanceSummary;
import com.tientien.tntt.entity.Enrollment;
import com.tientien.tntt.entity.Student;
import com.tientien.tntt.entity.Attendance.AttendanceStatus;
import com.tientien.tntt.repository.AttendanceConfigRepository;
import com.tientien.tntt.repository.AttendanceRepository;
import com.tientien.tntt.repository.ClassAttendanceSummaryRepository;
import com.tientien.tntt.repository.ClassRepository;
import com.tientien.tntt.repository.EnrollmentRepository;
import com.tientien.tntt.repository.StudentRepository;
import com.tientien.tntt.service.AttendanceService;
import com.tientien.tntt.service.AttendanceWarningService;
import com.tientien.common.exception.BusinessException;
import com.tientien.common.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AttendanceServiceImpl implements AttendanceService {

    private final AttendanceRepository attendanceRepository;
    private final StudentRepository studentRepository;
    private final AttendanceConfigRepository configRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final ClassRepository classRepository;
    private final ClassAttendanceSummaryRepository summaryRepository;
    private final AttendanceWarningService warningService;

    // Manual log variable to bypass @Slf4 issue
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(AttendanceServiceImpl.class);

    /**
     * Tự động xác định trạng thái điểm danh dựa vào giờ check-in và config
     * @return PRESENT nếu đúng giờ, LATE nếu đi muộn
     */
    private AttendanceStatus calculateStatus(LocalDateTime checkInTime) {
        log.info("=== DEBUG calculateStatus ===");
        log.info("Input checkInTime: {}", checkInTime);

        Optional<AttendanceConfig> configOpt = configRepository.findFirstByIsActiveTrueOrderByCreatedAtDesc();
        log.info("Config query executed. isPresent: {}", configOpt.isPresent());

        LocalTime lateThreshold;
        if (configOpt.isEmpty()) {
            // Default: sau 07:40 là muộn (theo yêu cầu mặc định)
            lateThreshold = LocalTime.of(7, 40);
            log.info("No active config found, using default late threshold: {}", lateThreshold);
        } else {
            AttendanceConfig config = configOpt.get();
            lateThreshold = config.getLateThreshold();
            log.info("Found config ID: {}, lateThreshold: {}, startTime: {}, dayOfWeek: {}",
                    config.getId(), config.getLateThreshold(), config.getStartTime(), config.getDayOfWeek());
            log.info("Using lateThreshold value: {}", lateThreshold);
        }

        LocalTime checkInLocalTime = checkInTime.toLocalTime();
        log.info("Extracted checkInLocalTime: {} (hour={}, minute={})",
                checkInLocalTime, checkInLocalTime.getHour(), checkInLocalTime.getMinute());
        log.info("Comparing: checkInLocalTime.isAfter({}) = ?", lateThreshold);

        boolean isLate = checkInLocalTime.isAfter(lateThreshold);
        log.info("Result isLate: {}", isLate);
        log.info("=== END DEBUG ===");

        return isLate ? AttendanceStatus.LATE : AttendanceStatus.PRESENT;
    }
    
    private Attendance doRecordAttendance(Long studentId, AttendanceStatus status, String notes, String recordedBy, LocalDate date) {
        return doRecordAttendance(studentId, status, notes, recordedBy, date, null);
    }

    private Attendance doRecordAttendance(Long studentId, AttendanceStatus status, String notes, String recordedBy, LocalDate date, LocalDateTime scanCheckInTime) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new BusinessException(ErrorCode.STUDENT_NOT_FOUND));

        // Load config once — derive both threshold and manual check-in reference time from it.
        // Using config.startTime (not LocalDateTime.now()) prevents the GLV's save time from
        // incorrectly flipping a manually-entered PRESENT into LATE when saved after threshold.
        Optional<AttendanceConfig> configOpt = configRepository.findFirstByIsActiveTrueOrderByCreatedAtDesc();
        LocalTime lateThreshold = configOpt
                .map(AttendanceConfig::getLateThreshold)
                .orElse(LocalTime.of(7, 40));
        LocalDateTime manualCheckInTime = configOpt
                .map(c -> date.atTime(c.getStartTime() != null ? c.getStartTime() : LocalTime.of(7, 30)))
                .orElse(date.atTime(7, 30));

        Optional<Attendance> existingAttendance = attendanceRepository.findByStudentIdAndAttendanceDate(studentId, date);
        Attendance attendance;

        if (existingAttendance.isPresent()) {
            attendance = existingAttendance.get();
            attendance.setStudent(student); // replace lazy proxy with eagerly-loaded entity
            AttendanceStatus finalStatus = status;
            if (status == AttendanceStatus.PRESENT) {
                if (scanCheckInTime != null) {
                    // Re-scanned via QR — always refresh to the latest scan/confirm time
                    attendance.setCheckInTime(scanCheckInTime);
                    finalStatus = scanCheckInTime.toLocalTime().isAfter(lateThreshold)
                            ? AttendanceStatus.LATE : AttendanceStatus.PRESENT;
                } else if (attendance.getCheckInTime() != null
                        && attendance.getStatus() != AttendanceStatus.ABSENT) {
                    // Prior record has a real QR scan time — recalculate status from it.
                    // ABSENT records also carry a checkInTime (= GLV save time, not scan time),
                    // so exclude them to avoid using an irrelevant timestamp.
                    finalStatus = attendance.getCheckInTime().toLocalTime().isAfter(lateThreshold)
                            ? AttendanceStatus.LATE : AttendanceStatus.PRESENT;
                } else {
                    // No real scan time (was ABSENT or checkInTime is null) — use config startTime
                    attendance.setCheckInTime(manualCheckInTime);
                    finalStatus = AttendanceStatus.PRESENT;
                }
            }
            attendance.setStatus(finalStatus);
            attendance.setNotes(notes);
            attendance.setUpdatedBy(recordedBy);
            log.info("Updating attendance for student: {} on {} with status {}", student.getStudentCode(), date, finalStatus);
        } else {
            AttendanceStatus finalStatus = status;
            LocalDateTime checkInTime;
            if (status == null || status == AttendanceStatus.PRESENT) {
                // Real QR scan time takes priority; otherwise use class startTime so
                // status isn't affected by when GLV presses save
                checkInTime = scanCheckInTime != null ? scanCheckInTime : manualCheckInTime;
                finalStatus = checkInTime.toLocalTime().isAfter(lateThreshold)
                        ? AttendanceStatus.LATE : AttendanceStatus.PRESENT;
            } else {
                // LATE / ABSENT / EXCUSED — GLV explicitly set this status; save time is irrelevant
                checkInTime = LocalDateTime.now();
            }
            attendance = Attendance.builder()
                    .student(student)
                    .attendanceDate(date)
                    .status(finalStatus)
                    .checkInTime(checkInTime)
                    .notes(notes)
                    .updatedBy(recordedBy)
                    .build();
            log.info("Creating attendance for student: {} on {} with status {}", student.getStudentCode(), date, finalStatus);
        }

        Attendance saved = attendanceRepository.save(attendance);

        if (saved.getStatus() == AttendanceStatus.ABSENT) {
            try {
                warningService.checkAndCreateWarning(studentId, recordedBy);
            } catch (Exception warnEx) {
                log.warn("Failed to check/create warning for student {}: {}", studentId, warnEx.getMessage());
            }
        }
        return saved;
    }

    @Override
    @Transactional
    public ResponseEntity<ApiResponse<Attendance>> recordAttendance(Long studentId, AttendanceStatus status, String notes, String recordedBy) {
        try {
            Attendance saved = doRecordAttendance(studentId, status, notes, recordedBy, LocalDate.now());
            return ResponseEntity.ok().body(ApiResponse.success("Attendance recorded successfully", saved));
        } catch (BusinessException e) {
            log.error("Business error while recording attendance: {}", e.getMessage());
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage(), e.getMessage()));
        } catch (Exception e) {
            log.error("Unexpected error while recording attendance: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error(ErrorCode.INTERNAL_SERVER_ERROR.getCode(), "Failed to record attendance"));
        }
    }
    
    @Override
    @Transactional
    public ResponseEntity<ApiResponse<Attendance>> recordAttendanceByQrCode(String qrCode, Long classId, String recordedBy, LocalDateTime clientCheckInTime) {
        final Student student = studentRepository.findByQrCode(qrCode)
                .orElseThrow(() -> new BusinessException(ErrorCode.QR_CODE_INVALID));

        // Validate student belongs to the selected class
        if (classId != null) {
            List<Enrollment> enrollments = enrollmentRepository.findByStudentId(student.getId());
            boolean isInClass = enrollments.stream()
                    .anyMatch(e -> e.getClassEntity().getId().equals(classId));

            if (!isInClass) {
                log.warn("Student {} is not enrolled in class {}", student.getStudentCode(), classId);
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error(ErrorCode.STUDENT_NOT_IN_CLASS.getCode(),
                                "Student is not enrolled in this class"));
            }
        }

        final LocalDate today = LocalDate.now();
        final LocalDateTime serverNow = LocalDateTime.now();
        // Accept client time only if within ±5 minutes of server time to prevent timestamp manipulation
        final LocalDateTime checkInTime;
        if (clientCheckInTime != null) {
            long diffSeconds = Math.abs(java.time.Duration.between(clientCheckInTime, serverNow).getSeconds());
            checkInTime = diffSeconds <= 300 ? clientCheckInTime : serverNow;
            log.info("QR check-in time: {} (from client: {}, diff: {}s)", checkInTime, "yes", diffSeconds);
        } else {
            checkInTime = serverNow;
            log.info("QR check-in time: {} (from client: no)", checkInTime);
        }
        try {
            return attendanceRepository.findByStudentIdAndAttendanceDate(student.getId(), today)
                    .map(existing -> {
                        if (existing.getStatus() == AttendanceStatus.ABSENT) {
                            // Student was previously marked absent — update via QR check-in
                            AttendanceStatus newStatus = calculateStatus(checkInTime);
                            existing.setStudent(student); // replace lazy proxy with eagerly-loaded entity
                            existing.setStatus(newStatus);
                            existing.setCheckInTime(checkInTime);
                            existing.setUpdatedBy(recordedBy);
                            Attendance saved = attendanceRepository.save(existing);
                            log.info("QR updated attendance from ABSENT to {} for student: {} on {}",
                                    newStatus, student.getStudentCode(), today);
                            return ResponseEntity.ok()
                                    .body(ApiResponse.success("Attendance updated", saved));
                        } else {
                            // Already PRESENT/LATE/EXCUSED — return existing without change
                            log.info("Attendance already exists for student: {} on {}", student.getStudentCode(), today);
                            existing.setStudent(student);
                            return ResponseEntity.ok()
                                    .body(ApiResponse.success("Attendance already recorded", existing));
                        }
                    })
                    .orElseGet(() -> {
                        // Auto-calculate status based on check-in time
                        AttendanceStatus status = calculateStatus(checkInTime);

                        Attendance attendance = Attendance.builder()
                                .student(student)
                                .attendanceDate(today)
                                .status(status)
                                .checkInTime(checkInTime)
                                .updatedBy(recordedBy)
                                .build();

                        Attendance savedAttendance = attendanceRepository.save(attendance);
                        log.info("QR Attendance recorded for student: {} on {} at {} with status {}",
                                student.getStudentCode(), today, checkInTime, status);

                        return ResponseEntity.ok()
                                .body(ApiResponse.success("QR Attendance recorded successfully", savedAttendance));
                    });

        } catch (DataIntegrityViolationException e) {
            log.warn("Attendance already recorded for student: {} on {} (race condition)", student.getStudentCode(), today);
            Attendance raceResult = attendanceRepository.findByStudentIdAndAttendanceDate(student.getId(), today).orElse(null);
            if (raceResult != null) raceResult.setStudent(student);
            return ResponseEntity.ok()
                    .body(ApiResponse.success("Attendance already recorded", raceResult));
        } catch (BusinessException e) {
            log.error("Business error while recording QR attendance: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage(), e.getMessage()));
        } catch (Exception e) {
            log.error("Unexpected error while recording QR attendance: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error(ErrorCode.INTERNAL_SERVER_ERROR.getCode(), "Failed to record QR attendance"));
        }
    }
    
    @Override
    @Transactional
    public List<Attendance> recordBatchAttendance(List<AttendanceRecordRequest> requests, String recordedBy) {
        return requests.stream()
                .map(request -> {
                    try {
                        LocalDate date = request.getAttendanceDate() != null
                                ? request.getAttendanceDate()
                                : LocalDate.now();
                        return doRecordAttendance(request.getStudentId(), request.getStatus(), request.getNotes(), recordedBy, date, request.getCheckInTime());
                    } catch (Exception e) {
                        log.warn("Failed to record attendance for student {}: {}",
                                request.getStudentId(), e.getMessage());
                        return null;
                    }
                })
                .filter(attendance -> attendance != null)
                .toList();
    }
    
    @Override
    @Transactional
    public ResponseEntity<ApiResponse<List<Attendance>>> getAttendanceByStudent(Long studentId, LocalDate startDate, LocalDate endDate, Pageable pageable) {
        try {
            Page<Attendance> attendancePage = attendanceRepository.searchAttendance(studentId, startDate, endDate, null, pageable);
            log.info("Fetched {} attendance records for student: {}", attendancePage.getContent().size(), studentId);
            
            return ResponseEntity.ok()
                    .body(ApiResponse.success("Attendance records retrieved successfully", attendancePage.getContent()));
                    
        } catch (Exception e) {
            log.error("Error while fetching attendance records: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error(ErrorCode.INTERNAL_SERVER_ERROR.getCode(), "Failed to fetch attendance records"));
        }
    }
    
    @Override
    @Transactional
    public ResponseEntity<ApiResponse<Page<Attendance>>> searchAttendance(Long studentId, LocalDate startDate, LocalDate endDate, 
                                                              AttendanceStatus status, Pageable pageable) {
        try {
            Page<Attendance> attendancePage = attendanceRepository.searchAttendance(studentId, startDate, endDate, status, pageable);
            log.info("Search completed with {} results", attendancePage.getTotalElements());
            
            return ResponseEntity.ok()
                    .body(ApiResponse.success("Attendance search completed successfully", attendancePage));
                    
        } catch (Exception e) {
            log.error("Error while searching attendance: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error(ErrorCode.INTERNAL_SERVER_ERROR.getCode(), "Failed to search attendance"));
        }
    }
    
    @Override
    @Transactional
    public ResponseEntity<ApiResponse<List<Attendance>>> getAttendanceByDate(LocalDate date) {
        try {
            List<Attendance> attendanceList = attendanceRepository.findByAttendanceDate(date);
            log.info("Fetched {} attendance records for date: {}", attendanceList.size(), date);

            return ResponseEntity.ok()
                    .body(ApiResponse.success("Attendance records retrieved successfully", attendanceList));

        } catch (Exception e) {
            log.error("Error while fetching attendance by date: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error(ErrorCode.INTERNAL_SERVER_ERROR.getCode(), "Failed to fetch attendance by date"));
        }
    }
    
    @Override
    @Transactional
    public ResponseEntity<ApiResponse<Long>> getAttendanceStats(Long studentId, LocalDate startDate, LocalDate endDate) {
        try {
            long count = attendanceRepository.countAttendanceByStatus(studentId, AttendanceStatus.PRESENT, startDate, endDate);
            log.info("Attendance count for student {}: {}", studentId, count);

            return ResponseEntity.ok()
                    .body(ApiResponse.success("Attendance count retrieved successfully", count));

        } catch (Exception e) {
            log.error("Error while counting attendance: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error(ErrorCode.INTERNAL_SERVER_ERROR.getCode(), "Failed to count attendance"));
        }
    }

    @Override
    @Transactional
    public ResponseEntity<ApiResponse<List<Student>>> getStudentsInClassForAttendance(Long classId, String academicYear) {
        try {
            List<Student> students = enrollmentRepository.findStudentsByClassAndAcademicYear(classId, academicYear);
            log.info("Found {} students in class {} for academic year {}", students.size(), classId, academicYear);

            return ResponseEntity.ok()
                    .body(ApiResponse.success("Students retrieved successfully", students));

        } catch (Exception e) {
            log.error("Error while fetching students in class: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error(ErrorCode.INTERNAL_SERVER_ERROR.getCode(), "Failed to fetch students in class"));
        }
    }

    @Override
    @Transactional
    public ResponseEntity<ApiResponse<Void>> saveClassAttendanceSummary(ClassAttendanceSummaryRequest request, String recordedBy) {
        try {
            com.tientien.tntt.entity.Class classEntity = classRepository.findById(request.getClassId())
                    .orElseThrow(() -> new BusinessException(ErrorCode.CLASS_NOT_FOUND, "Class not found"));

            // Check if summary already exists for this class and date
            Optional<ClassAttendanceSummary> existingSummary = summaryRepository.findByClassEntityIdAndAttendanceDate(request.getClassId(), request.getAttendanceDate());

            ClassAttendanceSummary summary;
            if (existingSummary.isPresent()) {
                // Update existing record
                summary = existingSummary.get();
                summary.setTotalStudents(request.getTotalStudents());
                summary.setPresentCount(request.getPresentCount());
                summary.setLateCount(request.getLateCount());
                summary.setAbsentCount(request.getAbsentCount());
                summary.setExcusedCount(request.getExcusedCount());
                summary.setNotes(request.getNotes());
                summary.setUpdatedBy(recordedBy);
                log.info("Updating existing class attendance summary for class {} on date {}", classEntity.getClassName(), request.getAttendanceDate());
            } else {
                // Create new record
                summary = ClassAttendanceSummary.builder()
                        .classEntity(classEntity)
                        .attendanceDate(request.getAttendanceDate())
                        .totalStudents(request.getTotalStudents())
                        .presentCount(request.getPresentCount())
                        .lateCount(request.getLateCount())
                        .absentCount(request.getAbsentCount())
                        .excusedCount(request.getExcusedCount())
                        .notes(request.getNotes())
                        .createdBy(recordedBy)
                        .build();
                log.info("Creating new class attendance summary for class {} on date {}", classEntity.getClassName(), request.getAttendanceDate());
            }

            summaryRepository.save(summary);

            return ResponseEntity.ok()
                    .body(ApiResponse.success("Class attendance summary saved successfully", null));

        } catch (BusinessException e) {
            log.error("Business error while saving class attendance summary: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage(), e.getMessage()));
        } catch (Exception e) {
            log.error("Unexpected error while saving class attendance summary: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error(ErrorCode.INTERNAL_SERVER_ERROR.getCode(), "Failed to save class attendance summary"));
        }
    }
}
