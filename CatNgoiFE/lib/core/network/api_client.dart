import 'package:dio/dio.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';

import '../../features/auth/application/auth_providers.dart';

final authedDioProvider = Provider<Dio>((ref) {
  final dio = Dio(
    BaseOptions(
      baseUrl: const String.fromEnvironment(
        'API_BASE_URL',
        defaultValue: 'http://localhost:8080',
      ),
      connectTimeout: const Duration(seconds: 25),
      receiveTimeout: const Duration(seconds: 25),
      sendTimeout: const Duration(seconds: 25),
      responseType: ResponseType.json,
    ),
  );

  dio.interceptors.add(
    QueuedInterceptorsWrapper(
      onRequest: (options, handler) {
        final tokens = ref.read(sessionControllerProvider).tokens;
        if (tokens != null && options.headers['Authorization'] == null) {
          options.headers['Authorization'] = 'Bearer ${tokens.accessToken}';
        }
        handler.next(options);
      },
      onError: (error, handler) async {
        final statusCode = error.response?.statusCode;
        final options = error.requestOptions;
        if (statusCode != 401 || options.extra['retried'] == true) {
          handler.next(error);
          return;
        }

        final session = ref.read(sessionControllerProvider.notifier);
        final refreshed = await session.refreshTokens();
        if (refreshed == null) {
          await session.logout(message: 'Phiên đăng nhập hết hạn');
          handler.next(error);
          return;
        }

        try {
          options.extra['retried'] = true;
          options.headers['Authorization'] = 'Bearer ${refreshed.accessToken}';
          final response = await dio.fetch(options);
          handler.resolve(response);
        } catch (retryError) {
          handler.next(retryError is DioException ? retryError : error);
        }
      },
    ),
  );

  return dio;
});
