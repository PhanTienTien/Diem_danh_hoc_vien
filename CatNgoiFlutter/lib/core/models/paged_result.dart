class PagedResult<T> {
  const PagedResult({
    required this.items,
    required this.page,
    required this.pageSize,
    required this.totalItems,
  });

  final List<T> items;
  final int page;
  final int pageSize;
  final int totalItems;

  bool get hasMore => page * pageSize < totalItems;
}

class PagedListState<T> {
  const PagedListState({
    required this.items,
    required this.page,
    required this.pageSize,
    required this.hasMore,
    required this.isInitialLoading,
    required this.isLoadingMore,
    required this.query,
    required this.filters,
    this.errorMessage,
  });

  factory PagedListState.initial({int pageSize = 20}) {
    return PagedListState(
      items: const [],
      page: 1,
      pageSize: pageSize,
      hasMore: true,
      isInitialLoading: false,
      isLoadingMore: false,
      query: '',
      filters: const <String, String?>{},
      errorMessage: null,
    );
  }

  final List<T> items;
  final int page;
  final int pageSize;
  final bool hasMore;
  final bool isInitialLoading;
  final bool isLoadingMore;
  final String query;
  final Map<String, String?> filters;
  final String? errorMessage;

  PagedListState<T> copyWith({
    List<T>? items,
    int? page,
    int? pageSize,
    bool? hasMore,
    bool? isInitialLoading,
    bool? isLoadingMore,
    String? query,
    Map<String, String?>? filters,
    String? errorMessage,
  }) {
    return PagedListState<T>(
      items: items ?? this.items,
      page: page ?? this.page,
      pageSize: pageSize ?? this.pageSize,
      hasMore: hasMore ?? this.hasMore,
      isInitialLoading: isInitialLoading ?? this.isInitialLoading,
      isLoadingMore: isLoadingMore ?? this.isLoadingMore,
      query: query ?? this.query,
      filters: filters ?? this.filters,
      errorMessage: errorMessage,
    );
  }
}
