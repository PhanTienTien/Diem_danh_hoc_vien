package com.tientien.tntt.service;

import com.tientien.common.response.ApiResponse;
import com.tientien.tntt.dto.AttendanceWarningDTO;
import com.tientien.tntt.dto.WarningStatsDTO;
import com.tientien.tntt.entity.AttendanceWarning;
import com.tientien.common.enums.WarningLevel;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.util.List;

public interface AttendanceWarningService {

    /**
     * Kiểm tra và tạo cảnh báo khi học sinh nghỉ học
     * Rule: Nghỉ 3 buổi liên tiếp → WARNING, Nghỉ 5 buổi/tháng → CRITICAL
     */
    void checkAndCreateWarning(Long studentId, String triggeredBy);

    /**
     * Tạo cảnh báo thủ công
     */
    ResponseEntity<ApiResponse<AttendanceWarning>> createWarning(Long studentId, WarningLevel level, String reason, String createdBy);

    /**
     * Lấy tất cả cảnh báo của một học sinh
     */
    ResponseEntity<ApiResponse<List<AttendanceWarningDTO>>> getWarningsByStudent(Long studentId);

    /**
     * Lấy tất cả cảnh báo chưa được xác nhận
     */
    ResponseEntity<ApiResponse<List<AttendanceWarningDTO>>> getUnacknowledgedWarnings();

    /**
     * Xác nhận đã đọc cảnh báo
     */
    ResponseEntity<ApiResponse<AttendanceWarningDTO>> acknowledgeWarning(Long warningId, String acknowledgedBy, String notes);

    /**
     * Lấy thống kê cảnh báo
     */
    ResponseEntity<ApiResponse<WarningStatsDTO>> getWarningStats();

    /**
     * Xóa cảnh báo
     */
    ResponseEntity<ApiResponse<Void>> deleteWarning(Long warningId);

    /**
     * Đếm số buổi nghỉ liên tiếp của học sinh
     */
    int countConsecutiveAbsences(Long studentId, LocalDate fromDate);

    /**
     * Đếm số buổi nghỉ trong tháng
     */
    int countMonthlyAbsences(Long studentId, int year, int month);
}
