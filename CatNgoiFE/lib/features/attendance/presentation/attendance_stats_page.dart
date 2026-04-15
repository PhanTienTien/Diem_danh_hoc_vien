import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';

import '../../../core/widgets/app_states.dart';
import '../data/attendance_repository.dart';

class AttendanceStatsPage extends ConsumerWidget {
  const AttendanceStatsPage({super.key, required this.studentId});

  final String studentId;

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final statsAsync = ref.watch(_statsProvider(studentId));
    return Scaffold(
      appBar: AppBar(title: const Text('Thống kê điểm danh')),
      body: statsAsync.when(
        data: (stats) {
          return Padding(
            padding: const EdgeInsets.all(20),
            child: Card(
              child: Padding(
                padding: const EdgeInsets.all(20),
                child: Column(
                  mainAxisSize: MainAxisSize.min,
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Text('Số buổi đi học: ${stats.presentSessions}', style: Theme.of(context).textTheme.titleLarge),
                    const SizedBox(height: 8),
                    Text('Tổng số buổi: ${stats.totalSessions}'),
                    const SizedBox(height: 8),
                    Text('Tỷ lệ: ${stats.attendanceRate.toStringAsFixed(1)}%'),
                  ],
                ),
              ),
            ),
          );
        },
        error: (error, _) => AppErrorView(message: error.toString()),
        loading: () => const AppLoadingView(message: 'Đang tải thống kê...'),
      ),
    );
  }
}

final _statsProvider = FutureProvider.family((ref, String studentId) {
  return ref.read(attendanceRepositoryProvider).getStudentStats(studentId);
});
