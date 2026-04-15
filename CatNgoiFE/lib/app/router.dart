import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';

import '../features/auth/application/auth_providers.dart';
import '../features/auth/data/auth_models.dart';
import '../features/auth/presentation/login_page.dart';
import '../features/auth/presentation/register_page.dart';
import '../features/auth/presentation/otp_page.dart';
import '../features/auth/presentation/splash_page.dart';
import '../features/dashboard/presentation/home_page.dart';
import '../features/students/presentation/student_list_page.dart';
import '../features/students/presentation/student_detail_page.dart';
import '../features/students/presentation/student_form_page.dart';
import '../features/classes/presentation/class_list_page.dart';
import '../features/classes/presentation/class_detail_page.dart';
import '../features/glv/presentation/glv_list_page.dart';
import '../features/glv/presentation/glv_detail_page.dart';
import '../features/glv/presentation/glv_form_page.dart';
import '../features/attendance/presentation/attendance_page.dart';
import '../features/attendance/presentation/attendance_history_page.dart';
import '../features/attendance/presentation/attendance_stats_page.dart';
import 'shell.dart';

final appRouterProvider = Provider<GoRouter>((ref) {
  final router = GoRouter(
    initialLocation: '/splash',
    refreshListenable: RouterRefreshListenable(ref),
    redirect: (context, state) {
      final authState = ref.read(sessionControllerProvider);
      final loggingIn = state.matchedLocation == '/login';
      final onSplash = state.matchedLocation == '/splash';
      final isAuthed = authState.status == AuthStatus.authenticated;
      final isBooting = authState.status == AuthStatus.unknown ||
          authState.status == AuthStatus.loading;

      if (isBooting) {
        return onSplash ? null : '/splash';
      }

      if (!isAuthed) {
        return loggingIn ? null : '/login';
      }

      if (loggingIn || onSplash) {
        return '/';
      }

      return null;
    },
    routes: [
      GoRoute(
        path: '/splash',
        builder: (context, state) => const SplashPage(),
      ),
      GoRoute(
        path: '/login',
        builder: (context, state) => const LoginPage(),
      ),
      GoRoute(
        path: '/register',
        builder: (context, state) => const RegisterPage(),
      ),
      GoRoute(
        path: '/otp',
        builder: (context, state) => OtpPage(email: state.extra as String?),
      ),
      ShellRoute(
        builder: (context, state, child) => AppShell(child: child),
        routes: [
          GoRoute(
            path: '/',
            builder: (context, state) => const HomePage(),
          ),
          GoRoute(
            path: '/students',
            builder: (context, state) => const StudentListPage(),
            routes: [
              GoRoute(
                path: 'new',
                builder: (context, state) => const StudentFormPage(),
              ),
              GoRoute(
                path: ':id',
                builder: (context, state) => StudentDetailPage(
                  studentId: state.pathParameters['id']!,
                ),
              ),
              GoRoute(
                path: ':id/edit',
                builder: (context, state) => StudentFormPage(
                  studentId: state.pathParameters['id']!,
                ),
              ),
            ],
          ),
          GoRoute(
            path: '/classes',
            builder: (context, state) => const ClassListPage(),
            routes: [
              GoRoute(
                path: ':id',
                builder: (context, state) => ClassDetailPage(
                  classId: state.pathParameters['id']!,
                ),
              ),
            ],
          ),
          GoRoute(
            path: '/glv',
            builder: (context, state) => const GlvListPage(),
            routes: [
              GoRoute(
                path: 'new',
                builder: (context, state) => const GlvFormPage(),
              ),
              GoRoute(
                path: ':id',
                builder: (context, state) => GlvDetailPage(
                  glvId: state.pathParameters['id']!,
                ),
              ),
              GoRoute(
                path: ':id/edit',
                builder: (context, state) => GlvFormPage(
                  glvId: state.pathParameters['id']!,
                ),
              ),
            ],
          ),
          GoRoute(
            path: '/attendance',
            builder: (context, state) => const AttendancePage(),
            routes: [
              GoRoute(
                path: 'history/:id',
                builder: (context, state) => AttendanceHistoryPage(
                  studentId: state.pathParameters['id']!,
                ),
              ),
              GoRoute(
                path: 'stats/:id',
                builder: (context, state) => AttendanceStatsPage(
                  studentId: state.pathParameters['id']!,
                ),
              ),
            ],
          ),
        ],
      ),
    ],
  );
  return router;
});

class RouterRefreshListenable extends ChangeNotifier {
  RouterRefreshListenable(this.ref) {
    ref.listen<AuthState>(
        sessionControllerProvider,
        (previous, next) => notifyListeners(),
      );
  }

  final Ref ref;
}
