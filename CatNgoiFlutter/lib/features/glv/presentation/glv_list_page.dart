import 'dart:async';

import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';

import '../../../core/models/paged_result.dart';
import '../../../core/widgets/app_states.dart';
import '../application/glv_controller.dart';
import '../data/glv_models.dart';
import '../data/glv_repository.dart';

final _glvClassOptionsProvider = FutureProvider<List<String>>((ref) {
  return ref.read(glvRepositoryProvider).getAvailableClasses();
});

class GlvListPage extends ConsumerStatefulWidget {
  const GlvListPage({super.key});

  @override
  ConsumerState<GlvListPage> createState() => _GlvListPageState();
}

class _GlvListPageState extends ConsumerState<GlvListPage> {
  final _searchController = TextEditingController();
  Timer? _debounce;
  String _positionFilter = 'ALL';
  String _classFilter = 'ALL';

  @override
  void initState() {
    super.initState();
    WidgetsBinding.instance.addPostFrameCallback((_) {
      ref.read(glvListControllerProvider.notifier).loadPage(1);
    });
  }

  @override
  void dispose() {
    _debounce?.cancel();
    _searchController.dispose();
    super.dispose();
  }

  void _onSearchChanged(String value) {
    _debounce?.cancel();
    _debounce = Timer(const Duration(milliseconds: 500), () {
      ref.read(glvListControllerProvider.notifier).search(value.trim());
    });
  }

  Future<void> _openCreate() async {
    final result = await context.push<Object?>('/glv/new');
    if (result == true && mounted) {
      await ref.read(glvListControllerProvider.notifier).loadPage(1);
    }
  }

  Future<void> _openEdit(String id) async {
    final result = await context.push<Object?>('/glv/$id/edit');
    if (result == true && mounted) {
      await ref.read(glvListControllerProvider.notifier).loadPage(
            ref.read(glvListControllerProvider).page,
          );
    }
  }

  Future<void> _openDetail(String id) async {
    final result = await context.push<Object?>('/glv/$id');
    if (result == true && mounted) {
      await ref.read(glvListControllerProvider.notifier).loadPage(
            ref.read(glvListControllerProvider).page,
          );
    }
  }

  Future<void> _deleteGlv(String id, String name) async {
    final confirm = await showDialog<bool>(
          context: context,
          builder: (dialogContext) => AlertDialog(
            title: const Text('Xóa GLV'),
            content: Text('Bạn có chắc muốn xóa $name?'),
            actions: [
              TextButton(
                onPressed: () => Navigator.pop(dialogContext, false),
                child: const Text('Hủy'),
              ),
              FilledButton(
                onPressed: () => Navigator.pop(dialogContext, true),
                child: const Text('Xóa'),
              ),
            ],
          ),
        ) ??
        false;
    if (!confirm || !mounted) return;

    await ref.read(glvListControllerProvider.notifier).deleteGlv(id);
    if (!mounted) return;
    ScaffoldMessenger.of(context).showSnackBar(
      const SnackBar(content: Text('Đã xóa GLV')),
    );
  }

  @override
  Widget build(BuildContext context) {
    final state = ref.watch(glvListControllerProvider);
    final controller = ref.read(glvListControllerProvider.notifier);
    final classOptionsAsync = ref.watch(_glvClassOptionsProvider);

    return Scaffold(
      appBar: AppBar(
        title: const Text('GLV'),
        actions: [
          IconButton(
            onPressed: () => controller.loadPage(state.page),
            icon: const Icon(Icons.refresh),
          ),
        ],
      ),
      body: Column(
        children: [
          Padding(
            padding: const EdgeInsets.all(16),
            child: Wrap(
              spacing: 12,
              runSpacing: 12,
              crossAxisAlignment: WrapCrossAlignment.center,
              children: [
                FilledButton.icon(
                  onPressed: _openCreate,
                  icon: const Icon(Icons.add),
                  label: const Text('Thêm GLV'),
                ),
                SizedBox(
                  width: 320,
                  child: TextField(
                    controller: _searchController,
                    onChanged: _onSearchChanged,
                    decoration: const InputDecoration(
                      prefixIcon: Icon(Icons.search),
                      hintText: 'Search tên hoặc SĐT',
                    ),
                  ),
                ),
                SizedBox(
                  width: 190,
                  child: DropdownButtonFormField<String>(
                    initialValue: _positionFilter,
                    decoration: const InputDecoration(labelText: 'Chức vụ'),
                    items: const [
                      DropdownMenuItem(value: 'ALL', child: Text('Tất cả')),
                      DropdownMenuItem(value: 'MAIN_TEACHER', child: Text('MAIN_TEACHER')),
                      DropdownMenuItem(value: 'ASSISTANT', child: Text('ASSISTANT')),
                      DropdownMenuItem(value: 'COORDINATOR', child: Text('COORDINATOR')),
                    ],
                    onChanged: (value) {
                      setState(() => _positionFilter = value ?? 'ALL');
                      controller.setFilter('position', _positionFilter == 'ALL' ? null : _positionFilter);
                    },
                  ),
                ),
                SizedBox(
                  width: 220,
                  child: classOptionsAsync.when(
                    data: (classes) {
                      final items = <DropdownMenuItem<String>>[
                        const DropdownMenuItem(value: 'ALL', child: Text('Tất cả lớp')),
                        ...classes.map(
                          (className) => DropdownMenuItem(
                            value: className,
                            child: Text(
                              className,
                              overflow: TextOverflow.ellipsis,
                            ),
                          ),
                        ),
                      ];
                      return DropdownButtonFormField<String>(
                        initialValue: _classFilter,
                        decoration: const InputDecoration(labelText: 'Lớp'),
                        items: items,
                        onChanged: (value) {
                          setState(() => _classFilter = value ?? 'ALL');
                          controller.setFilter('class', _classFilter == 'ALL' ? null : _classFilter);
                        },
                      );
                    },
                    loading: () => const InputDecorator(
                      decoration: InputDecoration(labelText: 'Lớp'),
                      child: SizedBox(
                        height: 24,
                        child: Align(
                          alignment: Alignment.centerLeft,
                          child: Text('Đang tải...'),
                        ),
                      ),
                    ),
                    error: (error, stackTrace) => DropdownButtonFormField<String>(
                      initialValue: 'ALL',
                      decoration: const InputDecoration(labelText: 'Lớp'),
                      items: const [
                        DropdownMenuItem(value: 'ALL', child: Text('Tất cả lớp')),
                      ],
                      onChanged: null,
                    ),
                  ),
                ),
              ],
            ),
          ),
          Expanded(child: _buildBody(context, state, controller)),
        ],
      ),
    );
  }

  Widget _buildBody(
    BuildContext context,
    PagedListState<GlvMember> state,
    GlvListController controller,
  ) {
    if (state.isInitialLoading) {
      return const AppLoadingView(message: 'Đang tải danh sách GLV...');
    }
    if (state.errorMessage != null && state.items.isEmpty) {
      return AppErrorView(
        message: state.errorMessage!,
        onRetry: () => controller.loadPage(1),
      );
    }
    if (state.items.isEmpty) {
      return const AppEmptyView(
        title: 'Không có dữ liệu',
        subtitle: 'Không tìm thấy GLV phù hợp.',
      );
    }

    return Column(
      children: [
        if (state.isLoadingMore) const LinearProgressIndicator(minHeight: 2),
        Padding(
          padding: const EdgeInsets.symmetric(horizontal: 16),
          child: Container(
            decoration: BoxDecoration(
              color: Theme.of(context).colorScheme.surfaceContainerHighest,
              borderRadius: const BorderRadius.vertical(top: Radius.circular(14)),
            ),
            padding: const EdgeInsets.symmetric(vertical: 14),
            child: const _GlvTableHeader(),
          ),
        ),
        Expanded(
          child: Padding(
            padding: const EdgeInsets.symmetric(horizontal: 16),
            child: Container(
              decoration: BoxDecoration(
                border: Border.all(color: Theme.of(context).colorScheme.outlineVariant),
                borderRadius: const BorderRadius.vertical(bottom: Radius.circular(14)),
              ),
              child: RefreshIndicator(
                onRefresh: () => controller.loadPage(state.page),
                child: Scrollbar(
                  child: SingleChildScrollView(
                    scrollDirection: Axis.horizontal,
                    child: SizedBox(
                      width: _GlvTableLayout.totalWidth,
                      child: ListView.separated(
                        physics: const AlwaysScrollableScrollPhysics(),
                        itemCount: state.items.length,
                        separatorBuilder: (context, index) => const Divider(height: 1),
                        itemBuilder: (context, index) {
                          final glv = state.items[index];
                          return InkWell(
                            onTap: () => _openDetail(glv.id),
                            child: _GlvTableRow(
                              index: state.page <= 1
                                  ? index + 1
                                  : ((state.page - 1) * state.pageSize) + index + 1,
                              glv: glv,
                              onView: () => _openDetail(glv.id),
                              onEdit: () => _openEdit(glv.id),
                              onDelete: () => _deleteGlv(glv.id, glv.fullName),
                            ),
                          );
                        },
                      ),
                    ),
                  ),
                ),
              ),
            ),
          ),
        ),
        Padding(
          padding: const EdgeInsets.all(16),
          child: Row(
            children: [
              Text('Trang ${state.page}'),
              const Spacer(),
              FilledButton.tonal(
                onPressed: state.page > 1 ? () => controller.loadPage(state.page - 1) : null,
                child: const Text('Trước'),
              ),
              const SizedBox(width: 8),
              FilledButton.tonal(
                onPressed: state.hasMore ? () => controller.loadPage(state.page + 1) : null,
                child: const Text('Sau'),
              ),
            ],
          ),
        ),
      ],
    );
  }
}

class _GlvTableHeader extends StatelessWidget {
  const _GlvTableHeader();

  @override
  Widget build(BuildContext context) {
    return const SizedBox(
      width: _GlvTableLayout.totalWidth,
      child: Row(
        mainAxisSize: MainAxisSize.min,
        children: [
          _HeaderCell('STT', width: _GlvTableLayout.sttWidth),
          _HeaderCell('Tên Thánh', width: _GlvTableLayout.christianNameWidth),
          _HeaderCell('Họ tên', width: _GlvTableLayout.fullNameWidth),
          _HeaderCell('SĐT', width: _GlvTableLayout.phoneWidth),
          _HeaderCell('Chức vụ', width: _GlvTableLayout.positionWidth),
          _HeaderCell('Lớp phụ trách', width: _GlvTableLayout.classWidth),
          _HeaderCell('Leader', width: _GlvTableLayout.leaderWidth),
          _HeaderCell('Trạng thái', width: _GlvTableLayout.statusWidth),
          _HeaderCell('Hành động', width: _GlvTableLayout.actionWidth),
        ],
      ),
    );
  }
}

class _GlvTableLayout {
  static const double sttWidth = 54;
  static const double christianNameWidth = 120;
  static const double fullNameWidth = 180;
  static const double phoneWidth = 130;
  static const double positionWidth = 140;
  static const double classWidth = 250;
  static const double leaderWidth = 100;
  static const double statusWidth = 120;
  static const double actionWidth = 246;
  static const double totalWidth =
      sttWidth +
      christianNameWidth +
      fullNameWidth +
      phoneWidth +
      positionWidth +
      classWidth +
      leaderWidth +
      statusWidth +
      actionWidth;
}

class _HeaderCell extends StatelessWidget {
  const _HeaderCell(this.label, {required this.width});

  final String label;
  final double width;

  @override
  Widget build(BuildContext context) {
    return SizedBox(
      width: width,
      child: Text(
        label,
        style: Theme.of(context).textTheme.titleSmall?.copyWith(fontWeight: FontWeight.w700),
      ),
    );
  }
}

class _GlvTableRow extends StatelessWidget {
  const _GlvTableRow({
    required this.index,
    required this.glv,
    required this.onView,
    required this.onEdit,
    required this.onDelete,
  });

  final int index;
  final GlvMember glv;
  final VoidCallback onView;
  final VoidCallback onEdit;
  final VoidCallback onDelete;

  @override
  Widget build(BuildContext context) {
    final isActive = glv.isActive;
    final backgroundColor = isActive ? Colors.transparent : Colors.grey.withValues(alpha: 0.06);

    return Container(
      color: backgroundColor,
      padding: const EdgeInsets.symmetric(vertical: 12),
      child: Row(
        mainAxisSize: MainAxisSize.min,
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          _RowCell(width: _GlvTableLayout.sttWidth, child: Text('$index')),
          _RowCell(
            width: _GlvTableLayout.christianNameWidth,
            child: Tooltip(
              message: glv.christianName,
              child: Text(
                glv.christianName,
                maxLines: 2,
                overflow: TextOverflow.ellipsis,
              ),
            ),
          ),
          _RowCell(
            width: _GlvTableLayout.fullNameWidth,
            child: Tooltip(
              message: glv.fullName,
              child: Text(
                glv.fullName,
                maxLines: 2,
                overflow: TextOverflow.ellipsis,
              ),
            ),
          ),
          _RowCell(width: _GlvTableLayout.phoneWidth, child: Text(glv.phoneNumber)),
          _RowCell(
            width: _GlvTableLayout.positionWidth,
            child: _Badge(
              text: glvPositionLabel(glv.position),
              backgroundColor: Colors.blue.withValues(alpha: 0.12),
              foregroundColor: Colors.blue.shade800,
            ),
          ),
          _RowCell(
            width: _GlvTableLayout.classWidth,
            child: _ClassChips(classes: glv.classes),
          ),
          _RowCell(
            width: _GlvTableLayout.leaderWidth,
            child: glv.isLeader
                ? const _Badge(
                    text: '⭐ Leader',
                    backgroundColor: Color(0xFFFFF2CC),
                    foregroundColor: Color(0xFF8A6D00),
                  )
                : const Text('—'),
          ),
          _RowCell(
            width: _GlvTableLayout.statusWidth,
            child: _Badge(
              text: glvStatusLabel(glv.status),
              backgroundColor: isActive
                  ? Colors.green.withValues(alpha: 0.12)
                  : Colors.grey.withValues(alpha: 0.2),
              foregroundColor: isActive ? Colors.green.shade800 : Colors.grey.shade700,
            ),
          ),
          _RowCell(
            width: _GlvTableLayout.actionWidth,
            child: Row(
              mainAxisSize: MainAxisSize.min,
              children: [
                _ActionIconButton(
                  tooltip: 'Xem',
                  icon: Icons.visibility_outlined,
                  onPressed: onView,
                ),
                _ActionIconButton(
                  tooltip: 'Sửa',
                  icon: Icons.edit_outlined,
                  onPressed: onEdit,
                ),
                _ActionIconButton(
                  tooltip: 'Xóa',
                  icon: Icons.delete_outline,
                  onPressed: onDelete,
                ),
              ],
            ),
          ),
        ],
      ),
    );
  }
}

class _ClassChips extends StatelessWidget {
  const _ClassChips({required this.classes});

  final List<String> classes;

  @override
  Widget build(BuildContext context) {
    if (classes.isEmpty) {
      return const Text(
        'Chưa phân công',
        style: TextStyle(color: Colors.grey),
      );
    }

    return Wrap(
      spacing: 6,
      runSpacing: 6,
      children: classes
          .map(
            (className) => Tooltip(
              message: className,
              child: Chip(
                label: Text(
                  className,
                  overflow: TextOverflow.ellipsis,
                ),
                visualDensity: VisualDensity.compact,
              ),
            ),
          )
          .toList(),
    );
  }
}

class _Badge extends StatelessWidget {
  const _Badge({
    required this.text,
    required this.backgroundColor,
    required this.foregroundColor,
  });

  final String text;
  final Color backgroundColor;
  final Color foregroundColor;

  @override
  Widget build(BuildContext context) {
    return Chip(
      label: Text(
        text,
        style: TextStyle(color: foregroundColor),
      ),
      backgroundColor: backgroundColor,
      visualDensity: VisualDensity.compact,
      side: BorderSide.none,
    );
  }
}

class _RowCell extends StatelessWidget {
  const _RowCell({required this.width, required this.child});

  final double width;
  final Widget child;

  @override
  Widget build(BuildContext context) {
    return SizedBox(width: width, child: child);
  }
}

class _ActionIconButton extends StatelessWidget {
  const _ActionIconButton({
    required this.tooltip,
    required this.icon,
    required this.onPressed,
  });

  final String tooltip;
  final IconData icon;
  final VoidCallback onPressed;

  @override
  Widget build(BuildContext context) {
    return Tooltip(
      message: tooltip,
      child: IconButton(
        onPressed: onPressed,
        icon: Icon(icon, size: 20),
        visualDensity: VisualDensity.compact,
        padding: EdgeInsets.zero,
        constraints: const BoxConstraints.tightFor(width: 36, height: 36),
        splashRadius: 18,
      ),
    );
  }
}
