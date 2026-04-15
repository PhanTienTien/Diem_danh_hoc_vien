import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';

import '../../../core/widgets/app_states.dart';
import '../data/attendance_repository.dart';

class AttendanceHistoryPage extends ConsumerWidget {
  const AttendanceHistoryPage({super.key, required this.studentId});

  final String studentId;

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final historyAsync = ref.watch(_historyProvider(studentId));
    return Scaffold(
      appBar: AppBar(title: const Text('Lịch sử điểm danh')),
      body: historyAsync.when(
        data: (records) => ListView.separated(
          padding: const EdgeInsets.all(20),
          itemBuilder: (context, index) {
            final record = records[index];
            return Card(
              child: ListTile(
                leading: Icon(
                  record.status == 'Present' ? Icons.check_circle : Icons.cancel,
                  color: record.status == 'Present' ? Colors.green : Colors.red,
                ),
                title: Text(record.date),
                subtitle: Text(record.note),
                trailing: Text(record.status),
              ),
            );
          },
          separatorBuilder: (context, index) => const SizedBox(height: 10),
          itemCount: records.length,
        ),
        error: (error, _) => AppErrorView(message: error.toString()),
        loading: () => const AppLoadingView(message: 'Đang tải lịch sử...'),
      ),
    );
  }
}

final _historyProvider = FutureProvider.family((ref, String studentId) {
  return ref.read(attendanceRepositoryProvider).getStudentHistory(studentId);
});
