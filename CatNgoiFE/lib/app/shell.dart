import 'package:flutter/material.dart';
import 'package:go_router/go_router.dart';

class AppShell extends StatelessWidget {
  const AppShell({super.key, required this.child});

  final Widget child;

  int _selectedIndex(BuildContext context) {
    final location = GoRouterState.of(context).matchedLocation;
    if (location.startsWith('/students')) return 1;
    if (location.startsWith('/classes')) return 2;
    if (location.startsWith('/glv')) return 3;
    if (location.startsWith('/attendance')) return 4;
    return 0;
  }

  @override
  Widget build(BuildContext context) {
    final index = _selectedIndex(context);
    return Scaffold(
      body: child,
      bottomNavigationBar: NavigationBar(
        selectedIndex: index,
        onDestinationSelected: (value) {
          switch (value) {
            case 0:
              context.go('/');
              break;
            case 1:
              context.go('/students');
              break;
            case 2:
              context.go('/classes');
              break;
            case 3:
              context.go('/glv');
              break;
            case 4:
              context.go('/attendance');
              break;
          }
        },
        destinations: const [
          NavigationDestination(icon: Icon(Icons.dashboard_outlined), label: 'Tổng quan'),
          NavigationDestination(icon: Icon(Icons.groups_outlined), label: 'Thiếu nhi'),
          NavigationDestination(icon: Icon(Icons.class_outlined), label: 'Lớp'),
          NavigationDestination(icon: Icon(Icons.person_pin_outlined), label: 'GLV'),
          NavigationDestination(icon: Icon(Icons.qr_code_scanner_outlined), label: 'Điểm danh'),
        ],
      ),
    );
  }
}
