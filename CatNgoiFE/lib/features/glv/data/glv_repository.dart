import 'package:flutter_riverpod/flutter_riverpod.dart';

import '../../../core/models/paged_result.dart';
import 'glv_models.dart';

class GlvRepository {
  GlvRepository() : _glvs = _seedGlvs();

  final List<GlvMember> _glvs;

  Future<PagedResult<GlvMember>> fetchGlvs({
    required int page,
    required int pageSize,
    required String query,
    required Map<String, String?> filters,
  }) async {
    final positionFilter = filters['position'];
    final classFilter = filters['class'];
    final filtered = _glvs.where((glv) {
      final searchText = query.toLowerCase();
      final matchesQuery = query.isEmpty ||
          glv.christianName.toLowerCase().contains(searchText) ||
          glv.fullName.toLowerCase().contains(searchText) ||
          glv.phoneNumber.toLowerCase().contains(searchText) ||
          glv.classes.any((value) => value.toLowerCase().contains(searchText));
      final matchesPosition = positionFilter == null || glv.position == positionFilter;
      final matchesClass = classFilter == null || glv.classes.contains(classFilter);
      return matchesQuery && matchesPosition && matchesClass;
    }).toList();

    final start = (page - 1) * pageSize;
    final end = (start + pageSize).clamp(0, filtered.length);
    final items = start >= filtered.length ? <GlvMember>[] : filtered.sublist(start, end);
    return PagedResult<GlvMember>(
      items: items,
      page: page,
      pageSize: pageSize,
      totalItems: filtered.length,
    );
  }

  Future<GlvMember> getById(String id) async {
    return _glvs.firstWhere((glv) => glv.id == id);
  }

  Future<List<String>> getAvailableClasses() async {
    final classes = <String>{};
    for (final glv in _glvs) {
      classes.addAll(glv.classes);
    }
    final sorted = classes.toList()..sort();
    return sorted;
  }

  Future<GlvMember> create(Map<String, dynamic> data) async {
    final member = GlvMember(
      id: 'glv-${_glvs.length + 1}',
      christianName: data['christianName']?.toString() ?? '',
      fullName: data['fullName']?.toString() ?? '',
      phoneNumber: data['phoneNumber']?.toString() ?? '',
      position: data['position']?.toString() ?? 'ASSISTANT',
      classes: _parseClasses(data['classes']),
      isLeader: data['isLeader'] == true,
      status: data['status']?.toString() ?? 'ACTIVE',
    );
    _glvs.add(member);
    return member;
  }

  Future<GlvMember> update(String id, Map<String, dynamic> data) async {
    final index = _glvs.indexWhere((glv) => glv.id == id);
    if (index == -1) {
      throw StateError('GLV not found');
    }
    final current = _glvs[index];
    final updated = current.copyWith(
      christianName: data['christianName']?.toString() ?? current.christianName,
      fullName: data['fullName']?.toString() ?? current.fullName,
      phoneNumber: data['phoneNumber']?.toString() ?? current.phoneNumber,
      position: data['position']?.toString() ?? current.position,
      classes: data['classes'] != null ? _parseClasses(data['classes']) : current.classes,
      isLeader: data['isLeader'] == null ? current.isLeader : data['isLeader'] == true,
      status: data['status']?.toString() ?? current.status,
    );
    _glvs[index] = updated;
    return updated;
  }

  Future<void> deleteGlv(String id) async {
    final index = _glvs.indexWhere((glv) => glv.id == id);
    if (index == -1) {
      throw StateError('GLV not found');
    }
    _glvs.removeAt(index);
  }

  static List<String> _parseClasses(dynamic raw) {
    if (raw is List) {
      return raw.map((item) => item.toString().trim()).where((item) => item.isNotEmpty).toList();
    }
    if (raw is String) {
      return raw
          .split(',')
          .map((item) => item.trim())
          .where((item) => item.isNotEmpty)
          .toList();
    }
    return const [];
  }

  static List<GlvMember> _seedGlvs() {
    return const [
      GlvMember(
        id: 'glv-1',
        christianName: 'An',
        fullName: 'GLV An',
        phoneNumber: '0900000001',
        position: 'MAIN_TEACHER',
        classes: ['Thiếu 1', 'Thiếu 2'],
        isLeader: true,
        status: 'ACTIVE',
      ),
      GlvMember(
        id: 'glv-2',
        christianName: 'Bình',
        fullName: 'GLV Bình',
        phoneNumber: '0900000002',
        position: 'ASSISTANT',
        classes: ['Thiếu 1'],
        isLeader: false,
        status: 'ACTIVE',
      ),
      GlvMember(
        id: 'glv-3',
        christianName: 'Chi',
        fullName: 'GLV Chi',
        phoneNumber: '0900000021',
        position: 'COORDINATOR',
        classes: ['Nghĩa 1', 'Thiếu 2'],
        isLeader: true,
        status: 'ACTIVE',
      ),
      GlvMember(
        id: 'glv-4',
        christianName: 'Dung',
        fullName: 'GLV Dung',
        phoneNumber: '0900000012',
        position: 'ASSISTANT',
        classes: ['Hiệp Nhất 2'],
        isLeader: false,
        status: 'INACTIVE',
      ),
      GlvMember(
        id: 'glv-5',
        christianName: 'Giang',
        fullName: 'GLV Giang',
        phoneNumber: '0900000022',
        position: 'MAIN_TEACHER',
        classes: ['Thêm Sức 3', 'Nghĩa 1'],
        isLeader: false,
        status: 'ACTIVE',
      ),
    ];
  }
}

final glvRepositoryProvider = Provider<GlvRepository>((ref) {
  return GlvRepository();
});
