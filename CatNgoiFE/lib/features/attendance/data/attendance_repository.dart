import 'package:flutter_riverpod/flutter_riverpod.dart';

import 'attendance_models.dart';

class AttendanceRepository {
  Future<AttendanceSubmitResult> submitBatch({
    required String classId,
    required DateTime date,
    required List<AttendanceSubmitRow> rows,
  }) async {
    if (rows.isEmpty) {
      return const AttendanceSubmitResult(
        success: false,
        message: 'Chưa có học viên nào để submit',
      );
    }
    return AttendanceSubmitResult(
      success: true,
      message:
          'Đã lưu ${rows.length} bản ghi cho lớp $classId vào ${date.toIso8601String().split('T').first}',
      referenceCode: 'batch-${date.millisecondsSinceEpoch}',
    );
  }

  Future<AttendanceSubmitResult> submitQr({
    required String classId,
    required String qrCode,
    required DateTime date,
  }) async {
    final normalized = qrCode.trim();
    if (normalized.isEmpty || normalized.toLowerCase().contains('invalid')) {
      return const AttendanceSubmitResult(
        success: false,
        message: 'QR không hợp lệ',
      );
    }
    return AttendanceSubmitResult(
      success: true,
      message: 'Điểm danh thành công',
      referenceCode: normalized,
    );
  }

  Future<List<AttendanceRecord>> getStudentHistory(String studentId) async {
    return List.generate(
      6,
      (index) => AttendanceRecord(
        date: '2026-04-${(index + 1).toString().padLeft(2, '0')}',
        status: index.isEven ? 'Present' : 'Absent',
        note: index.isEven ? 'Đi học đúng giờ' : 'Vắng có phép',
      ),
    );
  }

  Future<AttendanceStats> getStudentStats(String studentId) async {
    return const AttendanceStats(
      totalSessions: 18,
      presentSessions: 15,
      attendanceRate: 83.3,
    );
  }
}

final attendanceRepositoryProvider = Provider<AttendanceRepository>((ref) {
  return AttendanceRepository();
});
