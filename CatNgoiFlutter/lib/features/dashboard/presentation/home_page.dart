import 'package:flutter/material.dart';
import 'package:go_router/go_router.dart';

class HomePage extends StatelessWidget {
  const HomePage({super.key});

  @override
  Widget build(BuildContext context) {
    final cards = [
      _ActionCard(
        icon: Icons.groups_outlined,
        title: 'Thiếu nhi',
        subtitle: 'Danh sách, search, phân trang',
        onTap: () => context.go('/students'),
      ),
      _ActionCard(
        icon: Icons.class_outlined,
        title: 'Lớp + GLV',
        subtitle: 'Detail có leader highlight',
        onTap: () => context.go('/classes'),
      ),
      _ActionCard(
        icon: Icons.qr_code_scanner_outlined,
        title: 'Điểm danh',
        subtitle: 'Manual và QR realtime',
        onTap: () => context.go('/attendance'),
      ),
      _ActionCard(
        icon: Icons.person_pin_outlined,
        title: 'GLV',
        subtitle: 'Search + filter theo role',
        onTap: () => context.go('/glv'),
      ),
    ];

    return Scaffold(
      appBar: AppBar(
        title: const Text('Website Công giáo'),
      ),
      body: ListView(
        padding: const EdgeInsets.all(20),
        children: [
          Text(
            'Hệ thống quản lý TNTT',
            style: Theme.of(context).textTheme.headlineMedium?.copyWith(
                  fontWeight: FontWeight.w700,
                ),
          ),
          const SizedBox(height: 8),
          const Text(
            'Auth JWT, role-based access, paging lớn và điểm danh QR realtime.',
          ),
          const SizedBox(height: 20),
          Wrap(
            spacing: 14,
            runSpacing: 14,
            children: cards,
          ),
        ],
      ),
    );
  }
}

class _ActionCard extends StatelessWidget {
  const _ActionCard({
    required this.icon,
    required this.title,
    required this.subtitle,
    required this.onTap,
  });

  final IconData icon;
  final String title;
  final String subtitle;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    return SizedBox(
      width: 240,
      child: InkWell(
        onTap: onTap,
        borderRadius: BorderRadius.circular(20),
        child: Card(
          child: Padding(
            padding: const EdgeInsets.all(18),
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Icon(icon, size: 30),
                const SizedBox(height: 14),
                Text(title, style: Theme.of(context).textTheme.titleLarge),
                const SizedBox(height: 8),
                Text(subtitle),
              ],
            ),
          ),
        ),
      ),
    );
  }
}
