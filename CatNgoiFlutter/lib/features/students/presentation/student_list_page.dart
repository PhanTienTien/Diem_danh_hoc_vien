import 'dart:async';

import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';

import '../../../core/models/paged_result.dart';
import '../../../core/widgets/app_states.dart';
import '../application/student_controller.dart';
import '../data/student_models.dart';

class StudentListPage extends ConsumerStatefulWidget {
  const StudentListPage({super.key});

  @override
  ConsumerState<StudentListPage> createState() => _StudentListPageState();
}

class _StudentListPageState extends ConsumerState<StudentListPage> {
  final _searchController = TextEditingController();
  Timer? _debounce;
  String _statusFilter = 'ALL';

  @override
  void initState() {
    super.initState();
    WidgetsBinding.instance.addPostFrameCallback((_) {
      ref.read(studentListControllerProvider.notifier).loadPage(1);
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
      ref.read(studentListControllerProvider.notifier).search(value.trim());
    });
  }

  Future<void> _openCreate() async {
    final result = await context.push<Object?>('/students/new');
    if (result == true && mounted) {
      await ref.read(studentListControllerProvider.notifier).loadPage(1);
    }
  }

  Future<void> _openEdit(String id) async {
    final result = await context.push<Object?>('/students/$id/edit');
    if (result == true && mounted) {
      await ref.read(studentListControllerProvider.notifier).loadPage(
            ref.read(studentListControllerProvider).page,
          );
    }
  }

  Future<void> _openDetail(String id) async {
    final result = await context.push<Object?>('/students/$id');
    if (result == true && mounted) {
      await ref.read(studentListControllerProvider.notifier).loadPage(
            ref.read(studentListControllerProvider).page,
          );
    }
  }

  Future<void> _deleteStudent(String id, String name) async {
    final confirm = await showDialog<bool>(
          context: context,
          builder: (dialogContext) => AlertDialog(
            title: const Text('Xóa học viên'),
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
    await ref.read(studentListControllerProvider.notifier).deleteStudent(id);
    if (!mounted) return;
    ScaffoldMessenger.of(context).showSnackBar(
      const SnackBar(content: Text('Đã xóa học viên')),
    );
  }

  @override
  Widget build(BuildContext context) {
    final state = ref.watch(studentListControllerProvider);
    final controller = ref.read(studentListControllerProvider.notifier);
    return Scaffold(
      appBar: AppBar(
        title: const Text('Thiếu nhi'),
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
            child: Row(
              children: [
                FilledButton.icon(
                  onPressed: _openCreate,
                  icon: const Icon(Icons.add),
                  label: const Text('Thêm học viên'),
                ),
                const SizedBox(width: 12),
                Expanded(
                  child: TextField(
                    controller: _searchController,
                    onChanged: _onSearchChanged,
                    decoration: const InputDecoration(
                      prefixIcon: Icon(Icons.search),
                      hintText: 'Search tên, mã, SĐT',
                    ),
                  ),
                ),
                const SizedBox(width: 12),
                SizedBox(
                  width: 220,
                  child: DropdownButtonFormField<String>(
                    initialValue: _statusFilter,
                    decoration: const InputDecoration(labelText: 'Trạng thái'),
                    items: const [
                      DropdownMenuItem(value: 'ALL', child: Text('Tất cả')),
                      DropdownMenuItem(value: 'ACTIVE', child: Text('ACTIVE')),
                      DropdownMenuItem(value: 'INACTIVE', child: Text('INACTIVE')),
                    ],
                    onChanged: (value) {
                      setState(() => _statusFilter = value ?? 'ALL');
                      controller.setFilter('status', _statusFilter == 'ALL' ? null : _statusFilter);
                    },
                  ),
                ),
                const Spacer(),
                if (state.isLoadingMore) const CircularProgressIndicator(),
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
    PagedListState<Student> state,
    StudentListController controller,
  ) {
    if (state.isInitialLoading) {
      return const AppLoadingView(message: 'Đang tải danh sách học viên...');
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
        subtitle: 'Không tìm thấy học viên phù hợp.',
      );
    }

    return Column(
      children: [
        Padding(
          padding: const EdgeInsets.symmetric(horizontal: 16),
          child: Container(
            decoration: BoxDecoration(
              color: Theme.of(context).colorScheme.surfaceContainerHighest,
              borderRadius: const BorderRadius.vertical(top: Radius.circular(14)),
            ),
            padding: const EdgeInsets.symmetric(vertical: 14),
            child: const _StudentTableHeader(),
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
              child: Scrollbar(
                child: SingleChildScrollView(
                  scrollDirection: Axis.horizontal,
                  child: SizedBox(
                    width: 1360,
                    child: ListView.separated(
                      itemCount: state.items.length,
                      separatorBuilder: (context, index) => const Divider(height: 1),
                      itemBuilder: (context, index) {
                        final student = state.items[index];
                        return InkWell(
                          onTap: () => _openDetail(student.id),
                          child: _StudentTableRow(
                            index: state.page <= 1
                                ? index + 1
                                : ((state.page - 1) * state.pageSize) + index + 1,
                            student: student,
                            onView: () => _openDetail(student.id),
                            onEdit: () => _openEdit(student.id),
                            onDelete: () => _deleteStudent(student.id, student.name),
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

class _StudentTableHeader extends StatelessWidget {
  const _StudentTableHeader();

  @override
  Widget build(BuildContext context) {
    return const SizedBox(
      width: _StudentTableLayout.totalWidth,
      child: Row(
        mainAxisSize: MainAxisSize.min,
        children: [
          _HeaderCell('STT', width: _StudentTableLayout.sttWidth),
          _HeaderCell('Mã HV', width: _StudentTableLayout.codeWidth),
          _HeaderCell('Tên Thánh', width: _StudentTableLayout.christianNameWidth),
          _HeaderCell('Họ tên', width: _StudentTableLayout.fullNameWidth),
          _HeaderCell('Giới tính', width: _StudentTableLayout.genderWidth),
          _HeaderCell('Ngày sinh', width: _StudentTableLayout.birthdayWidth),
          _HeaderCell('Lớp', width: _StudentTableLayout.classWidth),
          _HeaderCell('SĐT PH', width: _StudentTableLayout.phoneWidth),
          _HeaderCell('Trạng thái', width: _StudentTableLayout.statusWidth),
          _HeaderCell('Hành động', width: _StudentTableLayout.actionWidth),
        ],
      ),
    );
  }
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

class _StudentTableRow extends StatelessWidget {
  const _StudentTableRow({
    required this.index,
    required this.student,
    required this.onView,
    required this.onEdit,
    required this.onDelete,
  });

  final int index;
  final Student student;
  final VoidCallback onView;
  final VoidCallback onEdit;
  final VoidCallback onDelete;

  @override
  Widget build(BuildContext context) {
    final isActive = student.isActive;
    return Container(
      color: isActive ? Colors.transparent : Colors.grey.withValues(alpha: 0.06),
      padding: const EdgeInsets.symmetric(vertical: 12),
      child: SizedBox(
        width: _StudentTableLayout.totalWidth,
        child: Row(
          mainAxisSize: MainAxisSize.min,
          children: [
            _RowCell(width: _StudentTableLayout.sttWidth, child: Text('$index')),
            _RowCell(width: _StudentTableLayout.codeWidth, child: Text(student.code)),
            _RowCell(width: _StudentTableLayout.christianNameWidth, child: Text(student.christianName)),
            _RowCell(width: _StudentTableLayout.fullNameWidth, child: Text(student.name)),
            _RowCell(width: _StudentTableLayout.genderWidth, child: Text(student.gender)),
            _RowCell(width: _StudentTableLayout.birthdayWidth, child: Text(student.birthday)),
            _RowCell(width: _StudentTableLayout.classWidth, child: Text(student.className)),
            _RowCell(width: _StudentTableLayout.phoneWidth, child: Text(student.phone ?? '-')),
            _RowCell(
              width: _StudentTableLayout.statusWidth,
              child: Chip(
                label: Text(student.status.toUpperCase()),
                backgroundColor: isActive
                    ? Colors.green.withValues(alpha: 0.12)
                    : Colors.grey.withValues(alpha: 0.2),
              ),
            ),
            _RowCell(
              width: _StudentTableLayout.actionWidth,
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
      ),
    );
  }
}

class _StudentTableLayout {
  static const double sttWidth = 54;
  static const double codeWidth = 100;
  static const double christianNameWidth = 120;
  static const double fullNameWidth = 180;
  static const double genderWidth = 100;
  static const double birthdayWidth = 110;
  static const double classWidth = 160;
  static const double phoneWidth = 130;
  static const double statusWidth = 120;
  static const double actionWidth = 230;
  static const double totalWidth =
      sttWidth +
      codeWidth +
      christianNameWidth +
      fullNameWidth +
      genderWidth +
      birthdayWidth +
      classWidth +
      phoneWidth +
      statusWidth +
      actionWidth;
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
