import 'package:flutter_riverpod/flutter_riverpod.dart';

import '../../../core/models/paged_result.dart';
import 'student_models.dart';

class StudentRepository {
  StudentRepository() : _students = _seedStudents();

  final List<Student> _students;

  Future<PagedResult<Student>> fetchStudents({
    required int page,
    required int pageSize,
    required String query,
    required Map<String, String?> filters,
  }) async {
    final statusFilter = filters['status']?.toUpperCase();
    final filtered = _students.where((student) {
      final matchesQuery = query.isEmpty ||
          student.name.toLowerCase().contains(query.toLowerCase()) ||
          student.christianName.toLowerCase().contains(query.toLowerCase()) ||
          student.code.toLowerCase().contains(query.toLowerCase()) ||
          student.phone?.toLowerCase().contains(query.toLowerCase()) == true;
      final matchesStatus = statusFilter == null || student.status.toUpperCase() == statusFilter;
      return matchesQuery && matchesStatus;
    }).toList();

    final start = (page - 1) * pageSize;
    final end = (start + pageSize).clamp(0, filtered.length);
    final items = start >= filtered.length ? <Student>[] : filtered.sublist(start, end);
    return PagedResult<Student>(
      items: items,
      page: page,
      pageSize: pageSize,
      totalItems: filtered.length,
    );
  }

  Future<Student> getStudentById(String id) async {
    return _students.firstWhere((student) => student.id == id);
  }

  Future<List<Student>> getAllStudents() async {
    return List<Student>.unmodifiable(_students);
  }

  Future<List<Student>> getStudentsByClass(String classId) async {
    return _students.where((student) => student.classId == classId).toList();
  }

  Future<Student> createStudent(Map<String, dynamic> data) async {
    final student = Student(
      id: 'stu-${_students.length + 1}',
      code: data['code']?.toString() ?? 'TN${(_students.length + 1).toString().padLeft(3, '0')}',
      christianName: data['christianName']?.toString() ?? '',
      name: data['name']?.toString() ?? '',
      classId: data['classId']?.toString() ?? 'cls-1',
      className: data['className']?.toString() ?? 'Khối Khai Tâm',
      gender: data['gender']?.toString() ?? 'Nam',
      birthday: data['birthday']?.toString() ?? '',
      attendanceRate: (data['attendanceRate'] as num?)?.toDouble() ?? 0,
      qrCode: data['qrCode']?.toString() ?? 'QR-${_students.length + 1}',
      phone: data['phone']?.toString(),
      note: data['note']?.toString(),
      status: data['status']?.toString() ?? 'ACTIVE',
    );
    _students.add(student);
    return student;
  }

  Future<Student> updateStudent(String id, Map<String, dynamic> data) async {
    final index = _students.indexWhere((student) => student.id == id);
    if (index == -1) {
      throw StateError('Student not found');
    }
    final current = _students[index];
    final updated = Student(
      id: current.id,
      code: data['code']?.toString() ?? current.code,
      christianName: data['christianName']?.toString() ?? current.christianName,
      name: data['name']?.toString() ?? current.name,
      classId: data['classId']?.toString() ?? current.classId,
      className: data['className']?.toString() ?? current.className,
      gender: data['gender']?.toString() ?? current.gender,
      birthday: data['birthday']?.toString() ?? current.birthday,
      attendanceRate: (data['attendanceRate'] as num?)?.toDouble() ?? current.attendanceRate,
      qrCode: data['qrCode']?.toString() ?? current.qrCode,
      phone: data['phone']?.toString() ?? current.phone,
      note: data['note']?.toString() ?? current.note,
      status: data['status']?.toString() ?? current.status,
    );
    _students[index] = updated;
    return updated;
  }

  Future<void> deleteStudent(String id) async {
    _students.removeWhere((student) => student.id == id);
  }

  static List<Student> _seedStudents() {
    const classNames = [
      ('cls-1', 'Khối Khai Tâm'),
      ('cls-2', 'Khối Hiệp Nhất'),
      ('cls-3', 'Khối Thêm Sức'),
    ];
    const christianNames = ['Anrê', 'Maria', 'Gioan', 'Phêrô', 'Phaolô', 'Anna'];
    return List.generate(45, (index) {
      final classInfo = classNames[index % classNames.length];
      final status = index % 5 == 0 ? 'INACTIVE' : 'ACTIVE';
      return Student(
        id: 'stu-${index + 1}',
        code: 'TN${(index + 1).toString().padLeft(3, '0')}',
        christianName: christianNames[index % christianNames.length],
        name: 'Thiếu nhi ${index + 1}',
        classId: classInfo.$1,
        className: classInfo.$2,
        gender: index.isEven ? 'Nam' : 'Nữ',
        birthday: '2012-0${(index % 9) + 1}-15',
        attendanceRate: 60 + (index % 35).toDouble(),
        qrCode: 'QR-STU-${index + 1}',
        phone: '09${(index + 1).toString().padLeft(8, '0')}',
        status: status,
      );
    });
  }
}

final studentRepositoryProvider = Provider<StudentRepository>((ref) {
  return StudentRepository();
});
