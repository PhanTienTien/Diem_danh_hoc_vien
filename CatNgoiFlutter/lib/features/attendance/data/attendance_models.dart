enum AttendanceMode { manual, qr }

enum AttendanceStatus { absent, present, late }

class AttendanceItem {
  const AttendanceItem({
    required this.studentId,
    required this.studentCode,
    required this.christianName,
    required this.fullName,
    required this.classId,
    required this.className,
    required this.isChecked,
    required this.checkInTime,
    required this.status,
    required this.note,
    required this.qrCode,
  });

  final String studentId;
  final String studentCode;
  final String christianName;
  final String fullName;
  final String classId;
  final String className;
  final bool isChecked;
  final DateTime? checkInTime;
  final AttendanceStatus status;
  final String note;
  final String qrCode;

  AttendanceItem copyWith({
    bool? isChecked,
    DateTime? checkInTime,
    AttendanceStatus? status,
    String? note,
  }) {
    return AttendanceItem(
      studentId: studentId,
      studentCode: studentCode,
      christianName: christianName,
      fullName: fullName,
      classId: classId,
      className: className,
      isChecked: isChecked ?? this.isChecked,
      checkInTime: checkInTime ?? this.checkInTime,
      status: status ?? this.status,
      note: note ?? this.note,
      qrCode: qrCode,
    );
  }
}

class AttendanceClassOption {
  const AttendanceClassOption({
    required this.id,
    required this.name,
    required this.year,
    required this.grade,
  });

  final String id;
  final String name;
  final int year;
  final String grade;
}

class AttendanceSubmitRow {
  const AttendanceSubmitRow({
    required this.studentId,
    required this.status,
    required this.note,
    required this.checkInTime,
  });

  final String studentId;
  final AttendanceStatus status;
  final String note;
  final DateTime? checkInTime;
}

class AttendanceSubmitResult {
  const AttendanceSubmitResult({
    required this.success,
    required this.message,
    this.referenceCode,
  });

  final bool success;
  final String message;
  final String? referenceCode;
}

class AttendanceRecord {
  const AttendanceRecord({
    required this.date,
    required this.status,
    required this.note,
  });

  final String date;
  final String status;
  final String note;
}

class AttendanceStats {
  const AttendanceStats({
    required this.totalSessions,
    required this.presentSessions,
    required this.attendanceRate,
  });

  final int totalSessions;
  final int presentSessions;
  final double attendanceRate;
}
