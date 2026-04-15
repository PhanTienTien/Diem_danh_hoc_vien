import 'package:flutter_riverpod/flutter_riverpod.dart';

import '../../../core/models/paged_result.dart';
import '../../../core/state/paged_controller.dart';
import '../data/class_models.dart';
import '../data/class_repository.dart';
import '../../students/data/student_repository.dart';

final classListControllerProvider =
    StateNotifierProvider<ClassListController, PagedListState<ClassRoom>>((ref) {
  return ClassListController(ref.read(classRepositoryProvider));
});

final classDetailProvider = FutureProvider.family<ClassDetailData, String>((ref, id) async {
  final classData = await ref.read(classRepositoryProvider).getDetail(id);
  final studentRepository = ref.read(studentRepositoryProvider);
  final students = await studentRepository.getStudentsByClass(id);
  return ClassDetailData(
    room: classData.room,
    glvs: classData.glvs,
    students: students
        .map(
          (student) => ClassStudent(
            id: student.id,
            code: student.code,
            name: student.name,
            attendanceRate: student.attendanceRate,
          ),
        )
        .toList(),
  );
});

final classRepositoryProvider = Provider<ClassRepository>((ref) {
  return ClassRepository();
});

class ClassListController extends PagedController<ClassRoom> {
  ClassListController(ClassRepository repository)
      : super(
          ({
            required int page,
            required int pageSize,
            required String query,
            required Map<String, String?> filters,
          }) =>
              repository.fetchClasses(
                page: page,
                pageSize: pageSize,
                query: query,
                filters: filters,
              ),
        );
}
