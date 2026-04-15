import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';

import '../../../core/widgets/app_states.dart';
import '../application/class_controller.dart';

class ClassDetailPage extends ConsumerWidget {
  const ClassDetailPage({super.key, required this.classId});

  final String classId;

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final asyncValue = ref.watch(classDetailProvider(classId));
    return Scaffold(
      appBar: AppBar(title: const Text('Chi tiết lớp')),
      body: asyncValue.when(
        data: (detail) {
          return ListView(
            padding: const EdgeInsets.all(20),
            children: [
              Card(
                child: Padding(
                  padding: const EdgeInsets.all(20),
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      Text(detail.room.name, style: Theme.of(context).textTheme.headlineSmall),
                      const SizedBox(height: 8),
                      Text(detail.room.description ?? ''),
                      const SizedBox(height: 16),
                      _detailRow('Khối', detail.room.grade),
                      _detailRow('Năm', '${detail.room.year}'),
                      _detailRow('Số học viên', '${detail.room.studentCount}'),
                      _detailRow('Leader', detail.room.leaderName),
                    ],
                  ),
                ),
              ),
              const SizedBox(height: 18),
              Text('Danh sách GLV', style: Theme.of(context).textTheme.titleLarge),
              const SizedBox(height: 12),
              ...detail.glvs.map(
                (glv) => Card(
                  child: ListTile(
                    leading: CircleAvatar(
                      child: Icon(glv.isLeader ? Icons.star : Icons.person),
                    ),
                    title: Text(glv.name),
                    subtitle: Text('${glv.role} • ${glv.phone}'),
                    trailing: glv.isLeader
                        ? const Chip(label: Text('Leader'))
                        : const Chip(label: Text('GLV')),
                  ),
                ),
              ),
              const SizedBox(height: 18),
              Text('Học viên trong lớp', style: Theme.of(context).textTheme.titleLarge),
              const SizedBox(height: 12),
              if (detail.students.isEmpty)
                const Text('Chưa có danh sách học viên được gắn vào lớp này.')
              else
                ...detail.students.map(
                  (student) => Card(
                    child: ListTile(
                      leading: CircleAvatar(child: Text(student.name.isNotEmpty ? student.name[0] : '?')),
                      title: Text(student.name),
                      subtitle: Text(student.code),
                      trailing: Text('${student.attendanceRate.toStringAsFixed(0)}%'),
                    ),
                  ),
                ),
            ],
          );
        },
        error: (error, _) => AppErrorView(message: error.toString()),
        loading: () => const AppLoadingView(message: 'Đang tải chi tiết lớp...'),
      ),
    );
  }

  Widget _detailRow(String label, String value) {
    return Padding(
      padding: const EdgeInsets.only(bottom: 10),
      child: Row(
        children: [
          SizedBox(width: 110, child: Text(label)),
          Expanded(child: Text(value)),
        ],
      ),
    );
  }
}
