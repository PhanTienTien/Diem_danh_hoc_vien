import '../../../core/helpers/json_helper.dart';

class ClassRoom {
  const ClassRoom({
    required this.id,
    required this.name,
    required this.grade,
    required this.year,
    required this.leaderName,
    required this.studentCount,
    required this.glvCount,
    this.description,
  });

  final String id;
  final String name;
  final String grade;
  final int year;
  final String leaderName;
  final int studentCount;
  final int glvCount;
  final String? description;

  factory ClassRoom.fromJson(Map<String, dynamic> json) {
    return ClassRoom(
      id: JsonHelper.pick(json, const ['id', '_id'])?.toString() ?? '',
      name: JsonHelper.pick(json, const ['name', 'className'])?.toString() ?? '',
      grade: JsonHelper.pick(json, const ['grade'])?.toString() ?? '',
      year: (JsonHelper.pick(json, const ['year']) as num?)?.toInt() ?? 0,
      leaderName: JsonHelper.pick(json, const ['leaderName'])?.toString() ?? '',
      studentCount: (JsonHelper.pick(json, const ['studentCount']) as num?)?.toInt() ?? 0,
      glvCount: (JsonHelper.pick(json, const ['glvCount']) as num?)?.toInt() ?? 0,
      description: JsonHelper.pick(json, const ['description'])?.toString(),
    );
  }
}

class ClassGlv {
  const ClassGlv({
    required this.id,
    required this.name,
    required this.role,
    required this.phone,
    required this.isLeader,
  });

  final String id;
  final String name;
  final String role;
  final String phone;
  final bool isLeader;
}

class ClassStudent {
  const ClassStudent({
    required this.id,
    required this.code,
    required this.name,
    required this.attendanceRate,
  });

  final String id;
  final String code;
  final String name;
  final double attendanceRate;
}

class ClassDetailData {
  const ClassDetailData({
    required this.room,
    required this.glvs,
    required this.students,
  });

  final ClassRoom room;
  final List<ClassGlv> glvs;
  final List<ClassStudent> students;
}
