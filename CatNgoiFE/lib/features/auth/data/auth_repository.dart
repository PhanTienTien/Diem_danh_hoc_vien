import 'dart:io';

import 'package:dio/dio.dart';

import '../../../core/constants/api_paths.dart';
import '../../../core/constants/app_constants.dart';
import '../../../core/network/api_exception.dart';
import 'auth_models.dart';

abstract class AuthRepository {
  Future<AuthLoginResult> login(LoginRequest request);
  Future<AuthMessage> register(RegisterRequest request);
  Future<AuthMessage> verifyOtp(OtpRequest request);
  Future<AuthMessage> resendOtp(String email);
  Future<TokenPair> refreshToken(String refreshToken);
  Future<AuthUser> fetchProfile(String accessToken);
}

class RemoteAuthRepository implements AuthRepository {
  RemoteAuthRepository(this._dio);

  final Dio _dio;

  @override
  Future<AuthLoginResult> login(LoginRequest request) async {
    try {
      final response = await _dio.post<Map<String, dynamic>>(
        ApiPaths.login,
        data: request.toJson(),
      );
      final data = response.data ?? const <String, dynamic>{};
      final tokens = TokenPair.fromJson(data);
      final user = _parseUser(data) ?? AuthUser.demo();
      return AuthLoginResult(tokens: tokens, user: user);
    } catch (error) {
      if (AppConstants.useMockData) {
        return AuthLoginResult(
          tokens: TokenPair(
            accessToken: 'mock-access-token',
            refreshToken: 'mock-refresh-token',
          ),
          user: AuthUser.demo(),
        );
      }
      throw _mapError(error);
    }
  }

  @override
  Future<AuthMessage> register(RegisterRequest request) async {
    try {
      final response = await _dio.post<Map<String, dynamic>>(
        ApiPaths.register,
        data: request.toJson(),
      );
      final data = response.data ?? const <String, dynamic>{};
      return AuthMessage(
        success: data['success'] as bool? ?? true,
        message: data['message']?.toString() ?? 'Đăng ký thành công',
        email: request.email,
      );
    } catch (error) {
      if (AppConstants.useMockData) {
        return AuthMessage(
          success: true,
          message: 'Đã gửi OTP xác thực tới ${request.email}',
          email: request.email,
        );
      }
      throw _mapError(error);
    }
  }

  @override
  Future<AuthMessage> verifyOtp(OtpRequest request) async {
    try {
      final response = await _dio.post<Map<String, dynamic>>(
        ApiPaths.verifyOtp,
        data: request.toJson(),
      );
      final data = response.data ?? const <String, dynamic>{};
      return AuthMessage(
        success: data['success'] as bool? ?? true,
        message: data['message']?.toString() ?? 'Xác thực OTP thành công',
        email: request.email,
      );
    } catch (error) {
      if (AppConstants.useMockData) {
        if (request.otp == '000000') {
          throw ApiException('OTP không hợp lệ');
        }
        return AuthMessage(
          success: true,
          message: 'OTP xác thực thành công',
          email: request.email,
        );
      }
      throw _mapError(error);
    }
  }

  @override
  Future<AuthMessage> resendOtp(String email) async {
    try {
      final response = await _dio.post<Map<String, dynamic>>(
        ApiPaths.resendOtp,
        data: {'email': email},
      );
      final data = response.data ?? const <String, dynamic>{};
      return AuthMessage(
        success: data['success'] as bool? ?? true,
        message: data['message']?.toString() ?? 'Đã gửi lại OTP',
        email: email,
      );
    } catch (error) {
      if (AppConstants.useMockData) {
        return AuthMessage(
          success: true,
          message: 'Đã gửi lại OTP tới $email',
          email: email,
        );
      }
      throw _mapError(error);
    }
  }

  @override
  Future<TokenPair> refreshToken(String refreshToken) async {
    try {
      final response = await _dio.post<Map<String, dynamic>>(
        ApiPaths.refreshToken,
        data: {'refreshToken': refreshToken},
      );
      final data = response.data ?? const <String, dynamic>{};
      final tokens = TokenPair.fromJson(data);
      if (tokens.accessToken.isEmpty || tokens.refreshToken.isEmpty) {
        throw ApiException('Phản hồi refresh token không hợp lệ');
      }
      return tokens;
    } catch (error) {
      if (AppConstants.useMockData) {
        return const TokenPair(
          accessToken: 'mock-access-token-refreshed',
          refreshToken: 'mock-refresh-token-refreshed',
        );
      }
      throw _mapError(error);
    }
  }

  @override
  Future<AuthUser> fetchProfile(String accessToken) async {
    try {
      final response = await _dio.get<Map<String, dynamic>>(
        ApiPaths.me,
        options: Options(
          headers: {'Authorization': 'Bearer $accessToken'},
        ),
      );
      final data = response.data ?? const <String, dynamic>{};
      return _parseUser(data) ?? AuthUser.demo();
    } catch (error) {
      if (AppConstants.useMockData) {
        return AuthUser.demo();
      }
      throw _mapError(error);
    }
  }

  AuthUser? _parseUser(Map<String, dynamic> data) {
    final user = data['user'];
    if (user is Map<String, dynamic>) {
      return AuthUser.fromJson(user);
    }
    if (data.isNotEmpty) {
      return AuthUser.fromJson(data);
    }
    return null;
  }

  ApiException _mapError(Object error) {
    if (error is DioException) {
      final statusCode = error.response?.statusCode;
      if (statusCode == 401) {
        return ApiException('Phiên đăng nhập hết hạn', statusCode: statusCode);
      }
      if (error.error is SocketException) {
        return ApiException('Không thể kết nối tới máy chủ', statusCode: statusCode);
      }
      final message = error.response?.data is Map
          ? (error.response?.data as Map)['message']?.toString()
          : null;
      return ApiException(
        message ?? error.message ?? 'Lỗi kết nối API',
        statusCode: statusCode,
      );
    }
    if (error is ApiException) {
      return error;
    }
    return ApiException(error.toString());
  }
}
