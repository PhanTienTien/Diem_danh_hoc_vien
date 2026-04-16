package com.tientien.tntt.service.impl;

import com.tientien.common.response.ApiResponse;
import com.tientien.tntt.dto.AttendanceRecordRequest;
import com.tientien.tntt.entity.Attendance;
import com.tientien.tntt.entity.AttendanceConfig;
import com.tientien.tntt.entity.Student;
import com.tientien.tntt.entity.Attendance.AttendanceStatus;
import com.tientien.tntt.repository.AttendanceConfigRepository;
import com.tientien.tntt.repository.AttendanceRepository;
import com.tientien.tntt.repository.StudentRepository;
import com.tientien.tntt.service.AttendanceService;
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

    // Manual log variable to bypass @Slf4 issue
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(AttendanceServiceImpl.class);

    /**
     * Tự động xác định trạng thái điểm danh dựa vào giờ check-in và config
     * @return PRESENT nếu đúng giờ, LATE nếu đi muộn
     */
    private AttendanceStatus calculateStatus(LocalDateTime checkInTime) {
        Optional<AttendanceConfig> configOpt = configRepository.findFirstByIsActiveTrueOrderByCreatedAtDesc();

        if (configOpt.isEmpty()) {
            // Default: sau 08:15 là muộn
            LocalTime lateThreshold = LocalTime.of(8, 15);
            return checkInTime.toLocalTime().isAfter(lateThreshold) ? AttendanceStatus.LATE : AttendanceStatus.PRESENT;
        }

        AttendanceConfig config = configOpt.get();
        LocalTime lateThreshold = config.getLateThreshold();

        return checkInTime.toLocalTime().isAfter(lateThreshold) ? AttendanceStatus.LATE : AttendanceStatus.PRESENT;
    }
    
    @Override
    @Transactional
    public ResponseEntity<ApiResponse<Attendance>> recordAttendance(Long studentId, AttendanceStatus status, String notes, String recordedBy) {
        Student student = null;
        LocalDate today = null;
        try {
            student = studentRepository.findById(studentId)
                    .orElseThrow(() -> new BusinessException(ErrorCode.STUDENT_NOT_FOUND));

            today = LocalDate.now();
            LocalDateTime checkInTime = LocalDateTime.now();

            if (attendanceRepository.findByStudentIdAndAttendanceDate(studentId, today).isPresent()) {
                log.warn("Attendance already recorded for student: {} on {}", student.getStudentCode(), today);
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error(ErrorCode.ATTENDANCE_ALREADY_RECORDED.getCode(), "Attendance already recorded for today"));
            }

            // Auto-calculate status if PRESENT or null (not ABSENT or EXCUSED)
            AttendanceStatus finalStatus = status;
            if (status == null || status == AttendanceStatus.PRESENT) {
                finalStatus = calculateStatus(checkInTime);
            }

            Attendance attendance = Attendance.builder()
                    .student(student)
                    .attendanceDate(today)
                    .status(finalStatus)
                    .checkInTime(checkInTime)
                    .notes(notes)
                    .updatedBy(recordedBy)
                    .build();

            Attendance savedAttendance = attendanceRepository.save(attendance);
            log.info("Attendance recorded for student: {} on {} at {} with status {}",
                    student.getStudentCode(), today, checkInTime, finalStatus);

            return ResponseEntity.ok()
                    .body(ApiResponse.success("Attendance recorded successfully", savedAttendance));

        } catch (DataIntegrityViolationException e) {
            log.warn("Attendance already recorded for student: {} on {} (race condition)", student.getStudentCode(), today);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(ErrorCode.ATTENDANCE_ALREADY_RECORDED.getCode(), "Attendance already recorded for today"));
        } catch (BusinessException e) {
            log.error("Business error while recording attendance: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage(), e.getMessage()));
        } catch (Exception e) {
            log.error("Unexpected error while recording attendance: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error(ErrorCode.INTERNAL_SERVER_ERROR.getCode(), "Failed to record attendance"));
        }
    }
    
    @Override
    @Transactional
    public ResponseEntity<ApiResponse<Attendance>> recordAttendanceByQrCode(String qrCode, String recordedBy) {
        final Student student = studentRepository.findByQrCode(qrCode)
                .orElseThrow(() -> new BusinessException(ErrorCode.QR_CODE_INVALID));
        final LocalDate today = LocalDate.now();
        final LocalDateTime checkInTime = LocalDateTime.now();
        try {
            return attendanceRepository.findByStudentIdAndAttendanceDate(student.getId(), today)
                    .map(existing -> {
                        log.info("Attendance already exists for student: {} on {}", student.getStudentCode(), today);
                        return ResponseEntity.ok()
                                .body(ApiResponse.success("Attendance already recorded", existing));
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
            return ResponseEntity.ok()
                    .body(ApiResponse.success("Attendance already recorded", attendanceRepository.findByStudentIdAndAttendanceDate(student.getId(), today).orElse(null)));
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
                        ResponseEntity<ApiResponse<Attendance>> response = recordAttendance(
                            request.getStudentId(), request.getStatus(), request.getNotes(), recordedBy);
                        return response.getBody().getData();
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
            List<Attendance> attendanceList = attendanceRepository.findByAttendanceDateBetween(date, date);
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
}
