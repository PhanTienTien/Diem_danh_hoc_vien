import 'dart:async';

import 'package:flutter_riverpod/flutter_riverpod.dart';

import '../../classes/data/class_repository.dart';
import '../../students/data/student_repository.dart';
import '../data/attendance_models.dart';
import '../data/attendance_repository.dart';

class AttendanceState {
  const AttendanceState({
    required this.mode,
    required this.selectedClassId,
    required this.selectedClassName,
    required this.selectedDate,
    required this.availableClasses,
    required this.items,
    required this.isLoading,
    required this.isSubmitting,
    required this.hasUnsavedChanges,
    this.lastMessage,
    this.lastScannedCode,
  });

  const AttendanceState.initial()
      : mode = AttendanceMode.manual,
        selectedClassId = null,
        selectedClassName = null,
        selectedDate = null,
        availableClasses = const [],
        items = const [],
        isLoading = false,
        isSubmitting = false,
        hasUnsavedChanges = false,
        lastMessage = null,
        lastScannedCode = null;

  final AttendanceMode mode;
  final String? selectedClassId;
  final String? selectedClassName;
  final DateTime? selectedDate;
  final List<AttendanceClassOption> availableClasses;
  final List<AttendanceItem> items;
  final bool isLoading;
  final bool isSubmitting;
  final bool hasUnsavedChanges;
  final String? lastMessage;
  final String? lastScannedCode;

  int get totalCount => items.length;
  int get presentCount => items.where((item) => item.status == AttendanceStatus.present).length;
  int get lateCount => items.where((item) => item.status == AttendanceStatus.late).length;
  int get absentCount => items.where((item) => item.status == AttendanceStatus.absent).length;

  AttendanceState copyWith({
    AttendanceMode? mode,
    String? selectedClassId,
    String? selectedClassName,
    DateTime? selectedDate,
    List<AttendanceClassOption>? availableClasses,
    List<AttendanceItem>? items,
    bool? isLoading,
    bool? isSubmitting,
    bool? hasUnsavedChanges,
    String? lastMessage,
    String? lastScannedCode,
    bool clearClass = false,
    bool clearDate = false,
  }) {
    return AttendanceState(
      mode: mode ?? this.mode,
      selectedClassId: clearClass ? null : (selectedClassId ?? this.selectedClassId),
      selectedClassName: clearClass ? null : (selectedClassName ?? this.selectedClassName),
      selectedDate: clearDate ? null : (selectedDate ?? this.selectedDate),
      availableClasses: availableClasses ?? this.availableClasses,
      items: items ?? this.items,
      isLoading: isLoading ?? this.isLoading,
      isSubmitting: isSubmitting ?? this.isSubmitting,
      hasUnsavedChanges: hasUnsavedChanges ?? this.hasUnsavedChanges,
      lastMessage: lastMessage,
      lastScannedCode: lastScannedCode ?? this.lastScannedCode,
    );
  }
}

final attendanceControllerProvider =
    StateNotifierProvider<AttendanceController, AttendanceState>((ref) {
  return AttendanceController(
    ref.read(attendanceRepositoryProvider),
    ref.read(classRepositoryProvider),
    ref.read(studentRepositoryProvider),
  );
});

class AttendanceController extends StateNotifier<AttendanceState> {
  AttendanceController(
    this._attendanceRepository,
    this._classRepository,
    this._studentRepository,
  ) : super(const AttendanceState.initial()) {
    _bootstrap();
  }

  final AttendanceRepository _attendanceRepository;
  final ClassRepository _classRepository;
  final StudentRepository _studentRepository;
  final Set<String> _recentScans = {};
  Timer? _scanCooldown;

  Future<void> _bootstrap() async {
    state = state.copyWith(isLoading: true);
    final classes = await _classRepository.getAllClasses();
    state = state.copyWith(
      availableClasses: classes
          .map(
            (room) => AttendanceClassOption(
              id: room.id,
              name: room.name,
              year: room.year,
              grade: room.grade,
            ),
          )
          .toList(),
      isLoading: false,
    );
    if (classes.isNotEmpty) {
      await selectClass(classes.first.id);
    }
  }

  void setMode(AttendanceMode mode) {
    state = state.copyWith(mode: mode);
  }

  Future<void> selectClass(String classId) async {
    state = state.copyWith(isLoading: true);
    final room = await _classRepository.getById(classId);
    final students = await _studentRepository.getStudentsByClass(classId);
    final items = students
        .map(
          (student) => AttendanceItem(
            studentId: student.id,
            studentCode: student.code,
            christianName: _deriveChristianName(student.name),
            fullName: student.name,
            classId: student.classId,
            className: student.className,
            isChecked: false,
            checkInTime: null,
            status: AttendanceStatus.absent,
            note: '',
            qrCode: student.qrCode,
          ),
        )
        .toList();
    state = state.copyWith(
      isLoading: false,
      selectedClassId: room.id,
      selectedClassName: room.name,
      items: items,
      selectedDate: state.selectedDate ?? DateTime.now(),
      hasUnsavedChanges: false,
      lastMessage: 'Đã tải ${items.length} học viên của ${room.name}',
    );
  }

  void setDate(DateTime date) {
    state = state.copyWith(selectedDate: date, hasUnsavedChanges: true);
  }

  void toggleStudent(String studentId) {
    final now = DateTime.now();
    final deadline = DateTime(now.year, now.month, now.day, 19, 15);
    final updated = state.items
        .map((item) {
          if (item.studentId != studentId) return item;
          if (item.isChecked) {
            return item.copyWith(
              isChecked: false,
              checkInTime: null,
              status: AttendanceStatus.absent,
            );
          }
          final status = now.isAfter(deadline) ? AttendanceStatus.late : AttendanceStatus.present;
          return item.copyWith(
            isChecked: true,
            checkInTime: now,
            status: status,
          );
        })
        .toList();
    state = state.copyWith(items: updated, hasUnsavedChanges: true);
  }

  void setNote(String studentId, String note) {
    final updated = state.items
        .map((item) => item.studentId == studentId ? item.copyWith(note: note) : item)
        .toList();
    state = state.copyWith(items: updated, hasUnsavedChanges: true);
  }

  Future<void> scanQr(String qrCode) async {
    final normalized = qrCode.trim();
    if (normalized.isEmpty || state.isLoading) return;
    if (_recentScans.contains(normalized)) return;
    _recentScans.add(normalized);
    _scanCooldown?.cancel();
    _scanCooldown = Timer(const Duration(seconds: 1), () {
      _recentScans.remove(normalized);
    });

    final index = state.items.indexWhere((item) => item.qrCode == normalized);
    if (index == -1) {
      state = state.copyWith(lastMessage: 'Không thuộc lớp này', lastScannedCode: normalized);
      return;
    }

    final now = DateTime.now();
    final deadline = DateTime(now.year, now.month, now.day, 19, 15);
    final status = now.isAfter(deadline) ? AttendanceStatus.late : AttendanceStatus.present;
    final updated = [...state.items];
    updated[index] = updated[index].copyWith(
      isChecked: true,
      checkInTime: now,
      status: status,
    );
    state = state.copyWith(
      items: updated,
      lastMessage: status == AttendanceStatus.late
          ? 'Đã điểm danh: ${updated[index].fullName} (muộn)'
          : 'Đã điểm danh: ${updated[index].fullName}',
      lastScannedCode: normalized,
      hasUnsavedChanges: true,
    );
  }

  Future<AttendanceSubmitResult> submit() async {
    final classId = state.selectedClassId;
    final date = state.selectedDate;
    if (classId == null || date == null) {
      return const AttendanceSubmitResult(
        success: false,
        message: 'Vui lòng chọn lớp và ngày điểm danh',
      );
    }
    final rows = state.items
        .map(
          (item) => AttendanceSubmitRow(
            studentId: item.studentId,
            status: item.isChecked ? item.status : AttendanceStatus.absent,
            note: item.note,
            checkInTime: item.checkInTime,
          ),
        )
        .toList();
    state = state.copyWith(isSubmitting: true);
    final result = await _attendanceRepository.submitBatch(
      classId: classId,
      date: date,
      rows: rows,
    );
    state = state.copyWith(
      isSubmitting: false,
      hasUnsavedChanges: false,
      lastMessage: result.message,
    );
    return result;
  }

  Future<AttendanceSubmitResult> submitQr(String qrCode) async {
    final classId = state.selectedClassId;
    final date = state.selectedDate ?? DateTime.now();
    if (classId == null) {
      return const AttendanceSubmitResult(success: false, message: 'Chưa chọn lớp');
    }
    final result = await _attendanceRepository.submitQr(
      classId: classId,
      qrCode: qrCode,
      date: date,
    );
    if (result.success) {
      await scanQr(qrCode);
    } else {
      state = state.copyWith(lastMessage: result.message, lastScannedCode: qrCode);
    }
    return result;
  }

  String _deriveChristianName(String fullName) {
    final parts = fullName.trim().split(RegExp(r'\s+'));
    return parts.isEmpty ? fullName : parts.first;
  }

  @override
  void dispose() {
    _scanCooldown?.cancel();
    super.dispose();
  }
}
