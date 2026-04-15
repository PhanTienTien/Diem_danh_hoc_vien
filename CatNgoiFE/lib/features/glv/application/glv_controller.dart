import 'package:flutter_riverpod/flutter_riverpod.dart';

import '../../../core/models/paged_result.dart';
import '../../../core/state/paged_controller.dart';
import '../data/glv_models.dart';
import '../data/glv_repository.dart';

final glvListControllerProvider =
    StateNotifierProvider<GlvListController, PagedListState<GlvMember>>((ref) {
  return GlvListController(ref.read(glvRepositoryProvider));
});

class GlvListController extends PagedController<GlvMember> {
  GlvListController(this._repository)
      : super(
          ({
            required int page,
            required int pageSize,
            required String query,
            required Map<String, String?> filters,
          }) =>
              _repository.fetchGlvs(
                page: page,
                pageSize: pageSize,
                query: query,
                filters: filters,
              ),
        );

  final GlvRepository _repository;

  Future<void> deleteGlv(String id) async {
    await _repository.deleteGlv(id);
    final currentPage = state.page;
    await loadPage(currentPage);
    if (state.items.isEmpty && currentPage > 1) {
      await loadPage(currentPage - 1);
    }
  }
}
