import 'package:flutter_riverpod/flutter_riverpod.dart';

import '../../../core/models/paged_result.dart';
import 'class_models.dart';

class ClassRepository {
  ClassRepository()
      : _classes = _seedClasses(),
        _classGlvs = _seedClassGlvs();

  final List<ClassRoom> _classes;
  final Map<String, List<ClassGlv>> _classGlvs;

  Future<PagedResult<ClassRoom>> fetchClasses({
    required int page,
    required int pageSize,
    required String query,
    required Map<String, String?> filters,
  }) async {
    final yearFilter = filters['year'];
    final gradeFilter = filters['grade'];
    final filtered = _classes.where((room) {
      final matchesQuery = query.isEmpty ||
          room.name.toLowerCase().contains(query.toLowerCase()) ||
          room.grade.toLowerCase().contains(query.toLowerCase()) ||
          room.leaderName.toLowerCase().contains(query.toLowerCase());
      final matchesYear = yearFilter == null || room.year.toString() == yearFilter;
      final matchesGrade = gradeFilter == null || room.grade == gradeFilter;
      return matchesQuery && matchesYear && matchesGrade;
    }).toList();

    final start = (page - 1) * pageSize;
    final end = (start + pageSize).clamp(0, filtered.length);
    final items = start >= filtered.length ? <ClassRoom>[] : filtered.sublist(start, end);
    return PagedResult<ClassRoom>(
      items: items,
      page: page,
      pageSize: pageSize,
      totalItems: filtered.length,
    );
  }

  Future<ClassDetailData> getDetail(String classId) async {
    final room = _classes.firstWhere((item) => item.id == classId);
    return ClassDetailData(
      room: room,
      glvs: List<ClassGlv>.unmodifiable(_classGlvs[classId] ?? const []),
      students: const [],
    );
  }

  Future<List<ClassRoom>> getAllClasses() async {
    return List<ClassRoom>.unmodifiable(_classes);
  }

  Future<ClassRoom> getById(String classId) async {
    return _classes.firstWhere((item) => item.id == classId);
  }

  static List<ClassRoom> _seedClasses() {
    return const [
      ClassRoom(
        id: 'cls-1',
        name: 'Lớp Khai Tâm 1',
        grade: 'Khai Tâm',
        year: 2026,
        leaderName: 'GLV An',
        studentCount: 18,
        glvCount: 3,
        description: 'Lớp nhập môn cho thiếu nhi mới.',
      ),
      ClassRoom(
        id: 'cls-2',
        name: 'Lớp Hiệp Nhất 2',
        grade: 'Hiệp Nhất',
        year: 2026,
        leaderName: 'GLV Bình',
        studentCount: 21,
        glvCount: 4,
        description: 'Tập trung học giáo lý theo chủ đề.',
      ),
      ClassRoom(
        id: 'cls-3',
        name: 'Lớp Thêm Sức 3',
        grade: 'Thêm Sức',
        year: 2026,
        leaderName: 'GLV Chi',
        studentCount: 24,
        glvCount: 5,
        description: 'Lớp chuẩn bị lãnh nhận bí tích.',
      ),
    ];
  }

  static Map<String, List<ClassGlv>> _seedClassGlvs() {
    return {
      'cls-1': const [
        ClassGlv(
          id: 'glv-1',
          name: 'GLV An',
          role: 'Leader',
          phone: '0900000001',
          isLeader: true,
        ),
        ClassGlv(
          id: 'glv-2',
          name: 'GLV Bình',
          role: 'Assistant',
          phone: '0900000002',
          isLeader: false,
        ),
        ClassGlv(
          id: 'glv-3',
          name: 'GLV Châu',
          role: 'Assistant',
          phone: '0900000003',
          isLeader: false,
        ),
      ],
      'cls-2': const [
        ClassGlv(
          id: 'glv-4',
          name: 'GLV Bình',
          role: 'Leader',
          phone: '0900000011',
          isLeader: true,
        ),
        ClassGlv(
          id: 'glv-5',
          name: 'GLV Dung',
          role: 'Assistant',
          phone: '0900000012',
          isLeader: false,
        ),
      ],
      'cls-3': const [
        ClassGlv(
          id: 'glv-6',
          name: 'GLV Chi',
          role: 'Leader',
          phone: '0900000021',
          isLeader: true,
        ),
        ClassGlv(
          id: 'glv-7',
          name: 'GLV Giang',
          role: 'Assistant',
          phone: '0900000022',
          isLeader: false,
        ),
      ],
    };
  }
}

final classRepositoryProvider = Provider<ClassRepository>((ref) {
  return ClassRepository();
});
