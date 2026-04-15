import '../../../core/helpers/json_helper.dart';

class Student {
  const Student({
    required this.id,
    required this.code,
    required this.christianName,
    required this.name,
    required this.classId,
    required this.className,
    required this.gender,
    required this.birthday,
    required this.attendanceRate,
    required this.qrCode,
    this.phone,
    this.note,
    this.status = 'ACTIVE',
  });

  final String id;
  final String code;
  final String christianName;
  final String name;
  final String classId;
  final String className;
  final String gender;
  final String birthday;
  final double attendanceRate;
  final String qrCode;
  final String? phone;
  final String? note;
  final String status;

  bool get isActive => status.toUpperCase() == 'ACTIVE';

  factory Student.fromJson(Map<String, dynamic> json) {
    return Student(
      id: JsonHelper.pick(json, const ['id', '_id'])?.toString() ?? '',
      code: JsonHelper.pick(json, const ['code', 'studentCode'])?.toString() ?? '',
      christianName: JsonHelper.pick(json, const ['christianName', 'saintName'])
              ?.toString() ??
          '',
      name: JsonHelper.pick(json, const ['name', 'fullName'])?.toString() ?? '',
      classId: JsonHelper.pick(json, const ['classId', 'class_id'])?.toString() ?? '',
      className: JsonHelper.pick(json, const ['className', 'class_name'])?.toString() ?? '',
      gender: JsonHelper.pick(json, const ['gender'])?.toString() ?? 'Nam',
      birthday: JsonHelper.pick(json, const ['birthday', 'dob'])?.toString() ?? '',
      attendanceRate: (JsonHelper.pick(json, const ['attendanceRate']) as num?)?.toDouble() ?? 0,
      qrCode: JsonHelper.pick(json, const ['qrCode', 'qr_code'])?.toString() ?? '',
      phone: JsonHelper.pick(json, const ['phone'])?.toString(),
      note: JsonHelper.pick(json, const ['note'])?.toString(),
      status: JsonHelper.pick(json, const ['status'])?.toString() ?? 'ACTIVE',
    );
  }
}

class StudentSeed {
  const StudentSeed({
    required this.id,
    required this.code,
    required this.christianName,
    required this.name,
    required this.classId,
    required this.className,
    required this.gender,
    required this.birthday,
    required this.attendanceRate,
    required this.qrCode,
    required this.status,
  });

  final String id;
  final String code;
  final String christianName;
  final String name;
  final String classId;
  final String className;
  final String gender;
  final String birthday;
  final double attendanceRate;
  final String qrCode;
  final String status;

  Student toStudent() => Student(
        id: id,
        code: code,
        christianName: christianName,
        name: name,
        classId: classId,
        className: className,
        gender: gender,
        birthday: birthday,
        attendanceRate: attendanceRate,
        qrCode: qrCode,
        status: status,
      );
}
