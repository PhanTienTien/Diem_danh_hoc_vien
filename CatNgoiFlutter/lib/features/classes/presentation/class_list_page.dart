import 'dart:async';

import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';

import '../../../core/models/paged_result.dart';
import '../../../core/widgets/app_states.dart';
import '../application/class_controller.dart';
import '../data/class_models.dart';

class ClassListPage extends ConsumerStatefulWidget {
  const ClassListPage({super.key});

  @override
  ConsumerState<ClassListPage> createState() => _ClassListPageState();
}

class _ClassListPageState extends ConsumerState<ClassListPage> {
  final _scrollController = ScrollController();
  final _searchController = TextEditingController();
  Timer? _debounce;
  String? _selectedYear;
  String? _selectedGrade;

  @override
  void initState() {
    super.initState();
    WidgetsBinding.instance.addPostFrameCallback((_) {
      ref.read(classListControllerProvider.notifier).loadFirstPage();
    });
    _scrollController.addListener(_onScroll);
  }

  void _onScroll() {
    if (_scrollController.position.pixels >=
        _scrollController.position.maxScrollExtent - 200) {
      ref.read(classListControllerProvider.notifier).loadMore();
    }
  }

  void _onSearchChanged(String value) {
    _debounce?.cancel();
    _debounce = Timer(const Duration(milliseconds: 350), () {
      ref.read(classListControllerProvider.notifier).search(value);
    });
  }

  @override
  void dispose() {
    _debounce?.cancel();
    _scrollController.dispose();
    _searchController.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final state = ref.watch(classListControllerProvider);
    return Scaffold(
      appBar: AppBar(
        title: const Text('Danh sách lớp'),
        actions: [
          IconButton(
            onPressed: () => ref.read(classListControllerProvider.notifier).refresh(),
            icon: const Icon(Icons.refresh),
          ),
        ],
      ),
      body: Column(
        children: [
          Padding(
            padding: const EdgeInsets.fromLTRB(16, 12, 16, 8),
            child: TextField(
              controller: _searchController,
              onChanged: _onSearchChanged,
              decoration: const InputDecoration(
                prefixIcon: Icon(Icons.search),
                hintText: 'Tìm theo tên lớp, khối hoặc leader',
              ),
            ),
          ),
          Padding(
            padding: const EdgeInsets.symmetric(horizontal: 16),
            child: Row(
              children: [
                Expanded(
                  child: DropdownButtonFormField<String?>(
                    initialValue: _selectedYear,
                    decoration: const InputDecoration(labelText: 'Năm'),
                    items: const <DropdownMenuItem<String?>>[
                      DropdownMenuItem<String?>(value: null, child: Text('Tất cả')),
                      DropdownMenuItem<String?>(value: '2026', child: Text('2026')),
                    ],
                    onChanged: (value) {
                      setState(() => _selectedYear = value);
                      ref.read(classListControllerProvider.notifier).setFilter('year', value);
                    },
                  ),
                ),
                const SizedBox(width: 12),
                Expanded(
                  child: DropdownButtonFormField<String?>(
                    initialValue: _selectedGrade,
                    decoration: const InputDecoration(labelText: 'Khối'),
                    items: const <DropdownMenuItem<String?>>[
                      DropdownMenuItem<String?>(value: null, child: Text('Tất cả')),
                      DropdownMenuItem<String?>(value: 'Khai Tâm', child: Text('Khai Tâm')),
                      DropdownMenuItem<String?>(value: 'Hiệp Nhất', child: Text('Hiệp Nhất')),
                      DropdownMenuItem<String?>(value: 'Thêm Sức', child: Text('Thêm Sức')),
                    ],
                    onChanged: (value) {
                      setState(() => _selectedGrade = value);
                      ref.read(classListControllerProvider.notifier).setFilter('grade', value);
                    },
                  ),
                ),
              ],
            ),
          ),
          Expanded(child: _buildBody(state)),
        ],
      ),
    );
  }

  Widget _buildBody(PagedListState<ClassRoom> state) {
    if (state.isInitialLoading) {
      return const AppLoadingView(message: 'Đang tải danh sách lớp...');
    }
    if (state.errorMessage != null && state.items.isEmpty) {
      return AppErrorView(
        message: state.errorMessage!,
        onRetry: () => ref.read(classListControllerProvider.notifier).refresh(),
      );
    }
    if (state.items.isEmpty) {
      return const AppEmptyView(
        title: 'Chưa có lớp',
        subtitle: 'Không có lớp nào thỏa điều kiện hiện tại.',
      );
    }

    return RefreshIndicator(
      onRefresh: () => ref.read(classListControllerProvider.notifier).refresh(),
      child: ListView.separated(
        controller: _scrollController,
        padding: const EdgeInsets.fromLTRB(16, 4, 16, 24),
        itemBuilder: (context, index) {
          if (index >= state.items.length) {
            return state.isLoadingMore
                ? const Padding(
                    padding: EdgeInsets.all(16),
                    child: Center(child: CircularProgressIndicator()),
                  )
                : const SizedBox.shrink();
          }
          final room = state.items[index];
          return _ClassCard(room: room);
        },
        separatorBuilder: (context, index) => const SizedBox(height: 10),
        itemCount: state.items.length + 1,
      ),
    );
  }
}

class _ClassCard extends StatelessWidget {
  const _ClassCard({required this.room});

  final ClassRoom room;

  @override
  Widget build(BuildContext context) {
    return InkWell(
      onTap: () => context.go('/classes/${room.id}'),
      borderRadius: BorderRadius.circular(20),
      child: Card(
        child: Padding(
          padding: const EdgeInsets.all(16),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Row(
                children: [
                  Expanded(
                    child: Text(room.name, style: Theme.of(context).textTheme.titleMedium),
                  ),
                  Chip(label: Text(room.grade)),
                ],
              ),
              const SizedBox(height: 8),
              Text(room.description ?? ''),
              const SizedBox(height: 14),
              Wrap(
                spacing: 10,
                runSpacing: 10,
                children: [
                  _InfoChip(label: 'Học viên', value: '${room.studentCount}'),
                  _InfoChip(label: 'GLV', value: '${room.glvCount}'),
                  _InfoChip(label: 'Leader', value: room.leaderName),
                ],
              ),
            ],
          ),
        ),
      ),
    );
  }
}

class _InfoChip extends StatelessWidget {
  const _InfoChip({required this.label, required this.value});

  final String label;
  final String value;

  @override
  Widget build(BuildContext context) {
    return Container(
      padding: const EdgeInsets.symmetric(horizontal: 12, vertical: 10),
      decoration: BoxDecoration(
        color: Theme.of(context).colorScheme.surfaceContainerHighest.withValues(alpha: 0.45),
        borderRadius: BorderRadius.circular(14),
      ),
      child: Text('$label: $value'),
    );
  }
}
