import 'package:flutter_riverpod/flutter_riverpod.dart';

import '../../../core/models/paged_result.dart';
import '../../../core/state/paged_controller.dart';
import '../data/student_models.dart';
import '../data/student_repository.dart';

final studentListControllerProvider =
    StateNotifierProvider<StudentListController, PagedListState<Student>>((ref) {
  return StudentListController(ref.read(studentRepositoryProvider));
});

final studentDetailProvider = FutureProvider.family<Student, String>((ref, id) {
  return ref.read(studentRepositoryProvider).getStudentById(id);
});

class StudentListController extends PagedController<Student> {
  StudentListController(this._repository)
      : super(
          ({
            required int page,
            required int pageSize,
            required String query,
            required Map<String, String?> filters,
          }) =>
              _repository.fetchStudents(
                page: page,
                pageSize: pageSize,
                query: query,
                filters: filters,
              ),
          pageSize: 10,
        );

  final StudentRepository _repository;

  Future<void> goToPage(int page) => loadPage(page);

  Future<void> deleteStudent(String id) async {
    await _repository.deleteStudent(id);
    await loadPage(state.page);
    if (state.items.isEmpty && state.page > 1) {
      await loadPage(state.page - 1);
    }
  }

  Future<Student> getStudent(String id) {
    return _repository.getStudentById(id);
  }
}
