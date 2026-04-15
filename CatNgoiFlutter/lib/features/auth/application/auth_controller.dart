import 'dart:async';

import 'package:flutter_riverpod/flutter_riverpod.dart';

import '../../../core/storage/storage_providers.dart';
import '../data/auth_models.dart';
import '../data/auth_network.dart';

class AuthController extends Notifier<AuthState> {
  bool _bootstrapped = false;
  Future<TokenPair?>? _refreshing;

  @override
  AuthState build() {
    scheduleMicrotask(_bootstrap);
    return const AuthState.unknown();
  }

  Future<void> _bootstrap() async {
    if (_bootstrapped) {
      return;
    }
    _bootstrapped = true;

    final storage = ref.read(secureStorageServiceProvider);
    final tokens = await storage.readTokens();
    if (tokens == null) {
      state = const AuthState.unauthenticated();
      return;
    }

    final repository = ref.read(authRepositoryProvider);
    try {
      final user = await repository.fetchProfile(tokens.accessToken);
      state = AuthState.authenticated(user: user, tokens: tokens);
    } catch (_) {
      state = AuthState.authenticated(
        user: AuthUser.demo(),
        tokens: tokens,
      );
    }
  }

  Future<void> login({
    required String email,
    required String password,
  }) async {
    state = const AuthState.loading();
    final repository = ref.read(authRepositoryProvider);
    final storage = ref.read(secureStorageServiceProvider);
    try {
      final result = await repository.login(
        LoginRequest(email: email, password: password),
      );
      await storage.saveTokens(result.tokens);
      state = AuthState.authenticated(
        user: result.user,
        tokens: result.tokens,
      );
    } catch (error) {
      state = AuthState.unauthenticated(message: error.toString());
      rethrow;
    }
  }

  Future<AuthMessage> register({
    required String fullName,
    required String email,
    required String password,
    required String confirmPassword,
    required String phone,
  }) async {
    state = const AuthState.loading();
    final repository = ref.read(authRepositoryProvider);
    final storage = ref.read(secureStorageServiceProvider);
    try {
      final result = await repository.register(
        RegisterRequest(
          fullName: fullName,
          email: email,
          password: password,
          confirmPassword: confirmPassword,
          phone: phone,
        ),
      );
      await storage.savePendingOtpEmail(email);
      state = AuthState.unauthenticated(message: result.message);
      return result;
    } catch (error) {
      state = AuthState.unauthenticated(message: error.toString());
      rethrow;
    }
  }

  Future<AuthMessage> verifyOtp({
    required String email,
    required String otp,
  }) async {
    state = const AuthState.loading();
    final repository = ref.read(authRepositoryProvider);
    try {
      final result = await repository.verifyOtp(OtpRequest(email: email, otp: otp));
      state = const AuthState.unauthenticated();
      await ref.read(secureStorageServiceProvider).clearPendingOtpEmail();
      return result;
    } catch (error) {
      state = AuthState.unauthenticated(message: error.toString());
      rethrow;
    }
  }

  Future<AuthMessage> resendOtp({required String email}) async {
    final repository = ref.read(authRepositoryProvider);
    return repository.resendOtp(email);
  }

  Future<TokenPair?> refreshTokens() {
    if (_refreshing != null) {
      return _refreshing!;
    }
    _refreshing = _doRefresh();
    return _refreshing!.whenComplete(() {
      _refreshing = null;
    });
  }

  Future<TokenPair?> _doRefresh() async {
    final currentTokens = state.tokens ??
        await ref.read(secureStorageServiceProvider).readTokens();
    if (currentTokens == null) {
      return null;
    }

    final repository = ref.read(authRepositoryProvider);
    final storage = ref.read(secureStorageServiceProvider);
    try {
      final tokens = await repository.refreshToken(currentTokens.refreshToken);
      await storage.saveTokens(tokens);
      if (state.user != null) {
        state = state.copyWith(tokens: tokens);
      } else {
        state = AuthState.authenticated(
          user: AuthUser.demo(),
          tokens: tokens,
        );
      }
      return tokens;
    } catch (error) {
      await logout(message: error.toString());
      return null;
    }
  }

  Future<void> logout({String? message}) async {
    final storage = ref.read(secureStorageServiceProvider);
    await storage.clearTokens();
    await storage.clearPendingOtpEmail();
    state = AuthState.unauthenticated(message: message);
  }
}
