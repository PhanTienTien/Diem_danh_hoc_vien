import 'package:dio/dio.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';

import '../../../core/constants/app_constants.dart';
import '../data/auth_repository.dart';

final authDioProvider = Provider<Dio>((ref) {
  final dio = Dio(
    BaseOptions(
      baseUrl: AppConstants.apiBaseUrl,
      connectTimeout: const Duration(seconds: AppConstants.requestTimeoutSeconds),
      receiveTimeout: const Duration(seconds: AppConstants.requestTimeoutSeconds),
      sendTimeout: const Duration(seconds: AppConstants.requestTimeoutSeconds),
      responseType: ResponseType.json,
    ),
  );
  return dio;
});

final authRepositoryProvider = Provider<AuthRepository>((ref) {
  return RemoteAuthRepository(ref.read(authDioProvider));
});
