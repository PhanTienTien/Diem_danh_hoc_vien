import 'dart:io';
import 'dart:ui' as ui;

import 'package:flutter/material.dart';
import 'package:flutter/rendering.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';
import 'package:path_provider/path_provider.dart';
import 'package:qr_flutter/qr_flutter.dart';

import '../../../core/widgets/app_states.dart';
import '../application/student_controller.dart';

class StudentDetailPage extends ConsumerStatefulWidget {
  const StudentDetailPage({super.key, required this.studentId});

  final String studentId;

  @override
  ConsumerState<StudentDetailPage> createState() => _StudentDetailPageState();
}

class _StudentDetailPageState extends ConsumerState<StudentDetailPage> {
  final GlobalKey _qrKey = GlobalKey();
  bool _downloading = false;

  Future<void> _downloadQr(String studentCode) async {
    try {
      setState(() => _downloading = true);
      final boundary = _qrKey.currentContext?.findRenderObject() as RenderRepaintBoundary?;
      if (boundary == null) {
        throw StateError('QR is not ready');
      }
      final image = await boundary.toImage(pixelRatio: 3);
      final data = await image.toByteData(format: ui.ImageByteFormat.png);
      if (data == null) {
        throw StateError('Không thể xuất QR');
      }
      final bytes = data.buffer.asUint8List();
      final dir = await getApplicationDocumentsDirectory();
      final file = File('${dir.path}/$studentCode-qr.png');
      await file.writeAsBytes(bytes);
      if (!mounted) return;
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text('Đã lưu QR tại ${file.path}')),
      );
    } catch (error) {
      if (!mounted) return;
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text(error.toString())),
      );
    } finally {
      if (mounted) setState(() => _downloading = false);
    }
  }

  Future<void> _deleteStudent() async {
    final confirm = await showDialog<bool>(
          context: context,
          builder: (context) => AlertDialog(
            title: const Text('Xóa học viên'),
            content: const Text('Bạn có chắc muốn xóa học viên này?'),
            actions: [
              TextButton(onPressed: () => Navigator.pop(context, false), child: const Text('Hủy')),
              FilledButton(onPressed: () => Navigator.pop(context, true), child: const Text('Xóa')),
            ],
          ),
        ) ??
        false;
    if (!confirm) return;
    await ref.read(studentListControllerProvider.notifier).deleteStudent(widget.studentId);
    if (!mounted) return;
    context.pop(true);
  }

  @override
  Widget build(BuildContext context) {
    final asyncValue = ref.watch(studentDetailProvider(widget.studentId));
    return Scaffold(
      appBar: AppBar(
        title: const Text('Chi tiết thiếu nhi'),
        actions: [
          IconButton(
            onPressed: () async {
              final result = await context.push<Object?>('/students/${widget.studentId}/edit');
              if (result == true && mounted) {
                ref.invalidate(studentDetailProvider(widget.studentId));
              }
            },
            icon: const Icon(Icons.edit),
          ),
          IconButton(
            onPressed: _deleteStudent,
            icon: const Icon(Icons.delete_outline),
          ),
        ],
      ),
      body: asyncValue.when(
        data: (student) {
          return ListView(
            padding: const EdgeInsets.all(20),
            children: [
              Card(
                child: Padding(
                  padding: const EdgeInsets.all(20),
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      Row(
                        children: [
                          Expanded(
                            child: Text(student.name, style: Theme.of(context).textTheme.headlineSmall),
                          ),
                          _StatusChip(status: student.status),
                        ],
                      ),
                      const SizedBox(height: 8),
                      Text('${student.code} • ${student.className}'),
                      const SizedBox(height: 16),
                      _detailRow('Tên thánh', student.christianName),
                      _detailRow('Ngày sinh', student.birthday),
                      _detailRow('Giới tính', student.gender),
                      _detailRow('Lớp', student.className),
                      _detailRow('SĐT PH', student.phone ?? '-'),
                      _detailRow('Tỷ lệ điểm danh', '${student.attendanceRate.toStringAsFixed(0)}%'),
                    ],
                  ),
                ),
              ),
              const SizedBox(height: 16),
              Row(
                children: [
                  Expanded(
                    child: FilledButton.tonal(
                      onPressed: () => context.push('/attendance/history/${widget.studentId}'),
                      child: const Text('Lịch sử'),
                    ),
                  ),
                  const SizedBox(width: 12),
                  Expanded(
                    child: FilledButton.tonal(
                      onPressed: () => context.push('/attendance/stats/${widget.studentId}'),
                      child: const Text('Thống kê'),
                    ),
                  ),
                ],
              ),
              const SizedBox(height: 16),
              Card(
                child: Padding(
                  padding: const EdgeInsets.all(20),
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      Text('QR học viên', style: Theme.of(context).textTheme.titleLarge),
                      const SizedBox(height: 12),
                      Center(
                        child: RepaintBoundary(
                          key: _qrKey,
                          child: QrImageView(
                            data: student.qrCode,
                            size: 240,
                            backgroundColor: Colors.white,
                          ),
                        ),
                      ),
                      const SizedBox(height: 12),
                      Text('Mã: ${student.qrCode}'),
                      const SizedBox(height: 14),
                      FilledButton.icon(
                        onPressed: _downloading ? null : () => _downloadQr(student.code),
                        icon: _downloading
                            ? const SizedBox(
                                width: 16,
                                height: 16,
                                child: CircularProgressIndicator(strokeWidth: 2),
                              )
                            : const Icon(Icons.download),
                        label: const Text('Tải QR'),
                      ),
                    ],
                  ),
                ),
              ),
            ],
          );
        },
        error: (error, _) => AppErrorView(message: error.toString()),
        loading: () => const AppLoadingView(message: 'Đang tải chi tiết...'),
      ),
    );
  }

  Widget _detailRow(String label, String value) {
    return Padding(
      padding: const EdgeInsets.only(bottom: 10),
      child: Row(
        children: [
          SizedBox(width: 120, child: Text(label)),
          Expanded(child: Text(value)),
        ],
      ),
    );
  }
}

class _StatusChip extends StatelessWidget {
  const _StatusChip({required this.status});

  final String status;

  @override
  Widget build(BuildContext context) {
    final active = status.toUpperCase() == 'ACTIVE';
    return Chip(
      label: Text(active ? 'ACTIVE' : 'INACTIVE'),
      backgroundColor: active
          ? Colors.green.withValues(alpha: 0.12)
          : Colors.grey.withValues(alpha: 0.2),
    );
  }
}
