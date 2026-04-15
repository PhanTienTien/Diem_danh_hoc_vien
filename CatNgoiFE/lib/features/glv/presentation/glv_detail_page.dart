import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';

import '../../../core/widgets/app_states.dart';
import '../application/glv_controller.dart';
import '../data/glv_models.dart';
import '../data/glv_repository.dart';

class GlvDetailPage extends ConsumerWidget {
  const GlvDetailPage({super.key, required this.glvId});

  final String glvId;

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final glvAsync = ref.watch(_glvProvider(glvId));
    return Scaffold(
      appBar: AppBar(
        title: const Text('Chi tiết GLV'),
        actions: [
          IconButton(
            onPressed: () async {
              final result = await context.push<Object?>('/glv/$glvId/edit');
              if (result == true && context.mounted) {
                ref.invalidate(_glvProvider(glvId));
              }
            },
            icon: const Icon(Icons.edit_outlined),
          ),
          IconButton(
            onPressed: () => _deleteGlv(context, ref),
            icon: const Icon(Icons.delete_outline),
          ),
        ],
      ),
      body: glvAsync.when(
        data: (glv) {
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
                            child: Text(
                              glv.fullName,
                              style: Theme.of(context).textTheme.headlineSmall,
                            ),
                          ),
                          if (glv.isLeader) const _LeaderBadge(),
                          const SizedBox(width: 8),
                          _StatusBadge(status: glv.status),
                        ],
                      ),
                      const SizedBox(height: 8),
                      Text('Tên thánh: ${glv.christianName}'),
                      const SizedBox(height: 8),
                      Text('SĐT: ${glv.phoneNumber}'),
                      const SizedBox(height: 8),
                      Text('Chức vụ: ${glvPositionLabel(glv.position)}'),
                    ],
                  ),
                ),
              ),
              const SizedBox(height: 16),
              Card(
                child: Padding(
                  padding: const EdgeInsets.all(20),
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      Text('Lớp phụ trách', style: Theme.of(context).textTheme.titleLarge),
                      const SizedBox(height: 12),
                      if (glv.classes.isEmpty)
                        const Text(
                          'Chưa phân công',
                          style: TextStyle(color: Colors.grey),
                        )
                      else
                        Wrap(
                          spacing: 8,
                          runSpacing: 8,
                          children: glv.classes
                              .map(
                                (className) => Chip(
                                  label: Text(className),
                                ),
                              )
                              .toList(),
                        ),
                    ],
                  ),
                ),
              ),
              const SizedBox(height: 16),
              Row(
                children: [
                  Expanded(
                    child: FilledButton.tonal(
                      onPressed: () async {
                        final result = await context.push<Object?>('/glv/$glvId/edit');
                        if (result == true && context.mounted) {
                          ref.invalidate(_glvProvider(glvId));
                        }
                      },
                      child: const Text('Sửa'),
                    ),
                  ),
                  const SizedBox(width: 12),
                  Expanded(
                    child: FilledButton.tonal(
                      onPressed: () => _deleteGlv(context, ref),
                      child: const Text('Xóa'),
                    ),
                  ),
                ],
              ),
            ],
          );
        },
        error: (error, _) => AppErrorView(message: error.toString()),
        loading: () => const AppLoadingView(message: 'Đang tải GLV...'),
      ),
    );
  }

  Future<void> _deleteGlv(BuildContext context, WidgetRef ref) async {
    final confirm = await showDialog<bool>(
          context: context,
          builder: (dialogContext) => AlertDialog(
            title: const Text('Xóa GLV'),
            content: const Text('Bạn có chắc muốn xóa GLV này?'),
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
    if (!confirm) return;

    await ref.read(glvListControllerProvider.notifier).deleteGlv(glvId);
    if (!context.mounted) return;
    context.pop(true);
  }
}

final _glvProvider = FutureProvider.family<GlvMember, String>((ref, String glvId) {
  return ref.read(glvRepositoryProvider).getById(glvId);
});

class _LeaderBadge extends StatelessWidget {
  const _LeaderBadge();

  @override
  Widget build(BuildContext context) {
    return const Chip(
      label: Text('⭐ Leader'),
      backgroundColor: Color(0xFFFFF2CC),
      visualDensity: VisualDensity.compact,
    );
  }
}

class _StatusBadge extends StatelessWidget {
  const _StatusBadge({required this.status});

  final String status;

  @override
  Widget build(BuildContext context) {
    final active = status.toUpperCase() == 'ACTIVE';
    return Chip(
      label: Text(active ? 'ACTIVE' : 'INACTIVE'),
      backgroundColor: active
          ? Colors.green.withValues(alpha: 0.12)
          : Colors.grey.withValues(alpha: 0.2),
      visualDensity: VisualDensity.compact,
    );
  }
}
