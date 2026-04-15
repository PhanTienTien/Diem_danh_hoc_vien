import 'package:flutter_riverpod/flutter_riverpod.dart';

import '../models/paged_result.dart';

typedef PagedLoader<T> = Future<PagedResult<T>> Function({
  required int page,
  required int pageSize,
  required String query,
  required Map<String, String?> filters,
});

class PagedController<T> extends StateNotifier<PagedListState<T>> {
  PagedController(
    this._loader, {
    int pageSize = 20,
  })  : _pageSize = pageSize,
        super(PagedListState.initial(pageSize: pageSize));

  final PagedLoader<T> _loader;
  final int _pageSize;

  Future<void> loadFirstPage() async {
    await loadPage(1);
  }

  Future<void> loadPage(int page) async {
    final isFirstPage = page <= 1;
    state = state.copyWith(
      isInitialLoading: isFirstPage,
      isLoadingMore: !isFirstPage,
      errorMessage: null,
    );
    try {
      final result = await _loader(
        page: page,
        pageSize: _pageSize,
        query: state.query,
        filters: state.filters,
      );
      state = state.copyWith(
        items: result.items,
        page: result.page,
        hasMore: result.hasMore,
        isInitialLoading: false,
        isLoadingMore: false,
      );
    } catch (error) {
      state = state.copyWith(
        isInitialLoading: false,
        isLoadingMore: false,
        errorMessage: error.toString(),
      );
    }
  }

  Future<void> refresh() => loadFirstPage();

  Future<void> loadMore() async {
    if (!state.hasMore || state.isInitialLoading || state.isLoadingMore) {
      return;
    }
    state = state.copyWith(isLoadingMore: true, errorMessage: null);
    try {
      final nextPage = state.page + 1;
      final result = await _loader(
        page: nextPage,
        pageSize: _pageSize,
        query: state.query,
        filters: state.filters,
      );
      state = state.copyWith(
        items: [...state.items, ...result.items],
        page: result.page,
        hasMore: result.hasMore,
        isLoadingMore: false,
      );
    } catch (error) {
      state = state.copyWith(
        isLoadingMore: false,
        errorMessage: error.toString(),
      );
    }
  }

  Future<void> search(String query) async {
    state = state.copyWith(query: query, page: 1);
    await loadPage(1);
  }

  Future<void> setFilter(String key, String? value) async {
    final nextFilters = Map<String, String?>.from(state.filters);
    if (value == null || value.isEmpty) {
      nextFilters.remove(key);
    } else {
      nextFilters[key] = value;
    }
    state = state.copyWith(filters: nextFilters, page: 1);
    await loadPage(1);
  }
}
