import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:intl/intl.dart';
import 'package:mobile_scanner/mobile_scanner.dart';

import '../../../core/widgets/app_states.dart';
import '../application/attendance_controller.dart';
import '../data/attendance_models.dart';

class AttendancePage extends ConsumerStatefulWidget {
  const AttendancePage({super.key});

  @override
  ConsumerState<AttendancePage> createState() => _AttendancePageState();
}

class _AttendancePageState extends ConsumerState<AttendancePage>
    with SingleTickerProviderStateMixin {
  late final TabController _tabController = TabController(length: 2, vsync: this);
  final MobileScannerController _scannerController = MobileScannerController();
  final ScrollController _horizontalController = ScrollController();
  bool _confirmingExit = false;

  @override
  void dispose() {
    _tabController.dispose();
    _scannerController.dispose();
    _horizontalController.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final state = ref.watch(attendanceControllerProvider);
    final controller = ref.read(attendanceControllerProvider.notifier);
    final navigator = Navigator.of(context);
    return PopScope(
      canPop: !state.hasUnsavedChanges,
      onPopInvokedWithResult: (didPop, _) async {
        if (didPop || !state.hasUnsavedChanges || _confirmingExit) return;
        _confirmingExit = true;
        final leave = await showDialog<bool>(
              context: context,
              builder: (dialogContext) => AlertDialog(
                title: const Text('Bạn chưa lưu điểm danh'),
                content: const Text('Bạn chắc chắn muốn thoát mà chưa submit không?'),
                actions: [
                  TextButton(
                    onPressed: () => Navigator.pop(dialogContext, false),
                    child: const Text('Ở lại'),
                  ),
                  FilledButton(
                    onPressed: () => Navigator.pop(dialogContext, true),
                    child: const Text('Thoát'),
                  ),
                ],
              ),
            ) ??
            false;
        _confirmingExit = false;
        if (leave && mounted) {
          navigator.pop();
        }
      },
      child: Scaffold(
        appBar: AppBar(
          title: const Text('Điểm danh'),
          bottom: TabBar(
            controller: _tabController,
            tabs: const [
              Tab(text: 'Manual'),
              Tab(text: 'QR Scan'),
            ],
            onTap: (index) {
              controller.setMode(index == 0 ? AttendanceMode.manual : AttendanceMode.qr);
            },
          ),
        ),
        body: TabBarView(
          controller: _tabController,
          children: [
            _ManualTab(
              state: state,
              controller: controller,
              horizontalController: _horizontalController,
            ),
            _QrTab(
              state: state,
              controller: controller,
              scannerController: _scannerController,
            ),
          ],
        ),
      ),
    );
  }
}

class _ManualTab extends StatelessWidget {
  const _ManualTab({
    required this.state,
    required this.controller,
    required this.horizontalController,
  });

  final AttendanceState state;
  final AttendanceController controller;
  final ScrollController horizontalController;

  Color _rowColor(AttendanceStatus status) {
    switch (status) {
      case AttendanceStatus.present:
        return Colors.green.withValues(alpha: 0.06);
      case AttendanceStatus.late:
        return Colors.amber.withValues(alpha: 0.14);
      case AttendanceStatus.absent:
        return Colors.red.withValues(alpha: 0.08);
    }
  }

  String _statusLabel(AttendanceStatus status) {
    switch (status) {
      case AttendanceStatus.present:
        return 'Đúng giờ';
      case AttendanceStatus.late:
        return 'Muộn';
      case AttendanceStatus.absent:
        return 'Vắng';
    }
  }

  Color _statusColor(AttendanceStatus status) {
    switch (status) {
      case AttendanceStatus.present:
        return Colors.green;
      case AttendanceStatus.late:
        return Colors.amber.shade800;
      case AttendanceStatus.absent:
        return Colors.red;
    }
  }

  @override
  Widget build(BuildContext context) {
    if (state.isLoading) {
      return const AppLoadingView(message: 'Đang tải lớp và học viên...');
    }
    if (state.availableClasses.isEmpty) {
      return const AppEmptyView(
        title: 'Chưa có lớp',
        subtitle: 'Không có dữ liệu lớp để điểm danh.',
      );
    }

    return Column(
      children: [
        _Header(
          state: state,
          onClassChanged: controller.selectClass,
          onDateChanged: controller.setDate,
        ),
        _SummaryBar(state: state),
        const SizedBox(height: 10),
        Container(
          margin: const EdgeInsets.symmetric(horizontal: 16),
          padding: const EdgeInsets.symmetric(vertical: 12),
          color: Theme.of(context).colorScheme.surfaceContainerHighest,
          child: const _TableHeader(),
        ),
        Expanded(
          child: state.items.isEmpty
              ? const AppEmptyView(
                  title: 'Không có học viên',
                  subtitle: 'Lớp này chưa có học viên nào.',
                )
              : SingleChildScrollView(
                  scrollDirection: Axis.horizontal,
                  controller: horizontalController,
                  child: SizedBox(
                    width: 1200,
                    child: ListView.builder(
                      itemCount: state.items.length,
                      itemBuilder: (context, index) {
                        final item = state.items[index];
                        return ColoredBox(
                          color: _rowColor(item.status),
                          child: _AttendanceRow(
                            item: item,
                            statusLabel: _statusLabel(item.status),
                            statusColor: _statusColor(item.status),
                            onToggle: () => controller.toggleStudent(item.studentId),
                            onNoteChanged: (value) => controller.setNote(item.studentId, value),
                          ),
                        );
                      },
                    ),
                  ),
                ),
        ),
        Padding(
          padding: const EdgeInsets.all(16),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              if (state.lastMessage != null) ...[
                Text(state.lastMessage!),
                const SizedBox(height: 10),
              ],
              FilledButton.icon(
                onPressed: state.isSubmitting
                    ? null
                    : () async {
                        final result = await controller.submit();
                        if (context.mounted) {
                          ScaffoldMessenger.of(context).showSnackBar(
                            SnackBar(content: Text(result.message)),
                          );
                        }
                      },
                icon: const Icon(Icons.save),
                label: state.isSubmitting
                    ? const SizedBox(
                        width: 18,
                        height: 18,
                        child: CircularProgressIndicator(strokeWidth: 2),
                      )
                    : const Text('Submit điểm danh'),
              ),
            ],
          ),
        ),
      ],
    );
  }
}

class _Header extends StatelessWidget {
  const _Header({
    required this.state,
    required this.onClassChanged,
    required this.onDateChanged,
  });

  final AttendanceState state;
  final Future<void> Function(String classId) onClassChanged;
  final void Function(DateTime date) onDateChanged;

  @override
  Widget build(BuildContext context) {
    return Padding(
      padding: const EdgeInsets.all(16),
      child: Row(
        children: [
          Expanded(
            child: DropdownButtonFormField<String>(
              initialValue: state.selectedClassId,
              decoration: const InputDecoration(labelText: 'Chọn lớp'),
              items: state.availableClasses
                  .map(
                    (item) => DropdownMenuItem(
                      value: item.id,
                      child: Text('${item.name} - ${item.grade}'),
                    ),
                  )
                  .toList(),
              onChanged: (value) {
                if (value != null) {
                  onClassChanged(value);
                }
              },
            ),
          ),
          const SizedBox(width: 12),
          InkWell(
            onTap: () async {
              final picked = await showDatePicker(
                context: context,
                firstDate: DateTime(2020),
                lastDate: DateTime(2035),
                initialDate: state.selectedDate ?? DateTime.now(),
              );
              if (picked != null) {
                onDateChanged(picked);
              }
            },
            child: Container(
              padding: const EdgeInsets.symmetric(horizontal: 14, vertical: 16),
              decoration: BoxDecoration(
                color: Theme.of(context).colorScheme.surfaceContainerHighest.withValues(alpha: 0.55),
                borderRadius: BorderRadius.circular(14),
              ),
              child: Text(DateFormat('dd/MM/yyyy').format(state.selectedDate ?? DateTime.now())),
            ),
          ),
        ],
      ),
    );
  }
}

class _SummaryBar extends StatelessWidget {
  const _SummaryBar({required this.state});

  final AttendanceState state;

  @override
  Widget build(BuildContext context) {
    return Padding(
      padding: const EdgeInsets.symmetric(horizontal: 16),
      child: Row(
        children: [
          _SummaryChip(label: 'Tổng', value: '${state.totalCount}', color: Colors.blue),
          const SizedBox(width: 8),
          _SummaryChip(label: 'Có mặt', value: '${state.presentCount}', color: Colors.green),
          const SizedBox(width: 8),
          _SummaryChip(label: 'Muộn', value: '${state.lateCount}', color: Colors.amber.shade800),
          const SizedBox(width: 8),
          _SummaryChip(label: 'Vắng', value: '${state.absentCount}', color: Colors.red),
        ],
      ),
    );
  }
}

class _SummaryChip extends StatelessWidget {
  const _SummaryChip({
    required this.label,
    required this.value,
    required this.color,
  });

  final String label;
  final String value;
  final Color color;

  @override
  Widget build(BuildContext context) {
    return Expanded(
      child: Container(
        padding: const EdgeInsets.symmetric(vertical: 12, horizontal: 10),
        decoration: BoxDecoration(
          color: color.withValues(alpha: 0.1),
          borderRadius: BorderRadius.circular(12),
          border: Border.all(color: color.withValues(alpha: 0.35)),
        ),
        child: Column(
          children: [
            Text(label, style: TextStyle(color: color, fontWeight: FontWeight.w600)),
            const SizedBox(height: 4),
            Text(value, style: const TextStyle(fontSize: 16, fontWeight: FontWeight.w700)),
          ],
        ),
      ),
    );
  }
}

class _TableHeader extends StatelessWidget {
  const _TableHeader();

  @override
  Widget build(BuildContext context) {
    return const SingleChildScrollView(
      scrollDirection: Axis.horizontal,
      child: Row(
        children: [
          _HeaderCell('STT', width: 54),
          _HeaderCell('Mã HV', width: 100),
          _HeaderCell('Tên thánh', width: 120),
          _HeaderCell('Họ tên', width: 180),
          _HeaderCell('✔', width: 70),
          _HeaderCell('Thời gian', width: 120),
          _HeaderCell('Trạng thái', width: 120),
          _HeaderCell('Note', width: 420),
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

class _AttendanceRow extends StatefulWidget {
  const _AttendanceRow({
    required this.item,
    required this.statusLabel,
    required this.statusColor,
    required this.onToggle,
    required this.onNoteChanged,
  });

  final AttendanceItem item;
  final String statusLabel;
  final Color statusColor;
  final VoidCallback onToggle;
  final ValueChanged<String> onNoteChanged;

  @override
  State<_AttendanceRow> createState() => _AttendanceRowState();
}

class _AttendanceRowState extends State<_AttendanceRow> {
  late final TextEditingController _noteController =
      TextEditingController(text: widget.item.note);

  @override
  void didUpdateWidget(covariant _AttendanceRow oldWidget) {
    super.didUpdateWidget(oldWidget);
    if (oldWidget.item.note != widget.item.note && _noteController.text != widget.item.note) {
      _noteController.text = widget.item.note;
    }
  }

  @override
  void dispose() {
    _noteController.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final timeLabel = widget.item.checkInTime == null
        ? '-'
        : DateFormat('HH:mm:ss').format(widget.item.checkInTime!);
    return Padding(
      padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 4),
      child: Row(
        children: [
          _Cell(width: 54, child: Text(widget.item.studentId.split('-').last)),
          _Cell(width: 100, child: Text(widget.item.studentCode)),
          _Cell(width: 120, child: Text(widget.item.christianName)),
          _Cell(width: 180, child: Text(widget.item.fullName)),
          _Cell(
            width: 70,
            child: Checkbox(
              value: widget.item.isChecked,
              onChanged: (_) => widget.onToggle(),
            ),
          ),
          _Cell(width: 120, child: Text(timeLabel)),
          _Cell(
            width: 120,
            child: Chip(
              label: Text(widget.statusLabel),
              labelStyle: TextStyle(color: widget.statusColor),
              backgroundColor: widget.statusColor.withValues(alpha: 0.12),
            ),
          ),
          _Cell(
            width: 420,
            child: SizedBox(
              height: 52,
              child: TextField(
                controller: _noteController,
                onChanged: widget.onNoteChanged,
                decoration: const InputDecoration(
                  hintText: 'Ghi chú',
                  isDense: true,
                ),
              ),
            ),
          ),
        ],
      ),
    );
  }
}

class _Cell extends StatelessWidget {
  const _Cell({required this.width, required this.child});

  final double width;
  final Widget child;

  @override
  Widget build(BuildContext context) {
    return SizedBox(width: width, child: child);
  }
}

class _QrTab extends StatefulWidget {
  const _QrTab({
    required this.state,
    required this.controller,
    required this.scannerController,
  });

  final AttendanceState state;
  final AttendanceController controller;
  final MobileScannerController scannerController;

  @override
  State<_QrTab> createState() => _QrTabState();
}

class _QrTabState extends State<_QrTab> {
  String? _lastScan;
  DateTime? _lastScanAt;

  @override
  Widget build(BuildContext context) {
    return Column(
      children: [
        Padding(
          padding: const EdgeInsets.all(16),
          child: Row(
            children: [
              Expanded(
                child: DropdownButtonFormField<String>(
                  initialValue: widget.state.selectedClassId,
                  decoration: const InputDecoration(labelText: 'Chọn lớp'),
                  items: widget.state.availableClasses
                      .map(
                        (item) => DropdownMenuItem(
                          value: item.id,
                          child: Text(item.name),
                        ),
                      )
                      .toList(),
                  onChanged: (value) {
                    if (value != null) {
                      widget.controller.selectClass(value);
                    }
                  },
                ),
              ),
              const SizedBox(width: 12),
              Text(DateFormat('dd/MM/yyyy').format(widget.state.selectedDate ?? DateTime.now())),
            ],
          ),
        ),
        Expanded(
          flex: 5,
          child: MobileScanner(
            controller: widget.scannerController,
            onDetect: (capture) async {
              final barcodes = capture.barcodes;
              if (barcodes.isEmpty) return;
              final code = barcodes.first.rawValue ?? '';
              final now = DateTime.now();
              if (_lastScan == code &&
                  _lastScanAt != null &&
                  now.difference(_lastScanAt!).inMilliseconds < 1000) {
                return;
              }
              _lastScan = code;
              _lastScanAt = now;
              final messenger = ScaffoldMessenger.of(context);
              final result = await widget.controller.submitQr(code);
              if (!mounted) return;
              messenger.showSnackBar(SnackBar(content: Text(result.message)));
            },
          ),
        ),
        Expanded(
          flex: 3,
          child: Padding(
            padding: const EdgeInsets.all(16),
            child: Card(
              child: Padding(
                padding: const EdgeInsets.all(16),
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Text(
                      widget.state.isSubmitting ? 'Đang xử lý...' : 'Sẵn sàng quét QR',
                      style: Theme.of(context).textTheme.titleMedium,
                    ),
                    const SizedBox(height: 10),
                    Text('Mã gần nhất: ${widget.state.lastScannedCode ?? '-'}'),
                    const SizedBox(height: 10),
                    Text(widget.state.lastMessage ?? 'Quét QR để tự động tick và ghi thời gian.'),
                    const SizedBox(height: 16),
                    const Text('QR không thuộc lớp hiện tại sẽ báo "Không thuộc lớp này".'),
                  ],
                ),
              ),
            ),
          ),
        ),
      ],
    );
  }
}
