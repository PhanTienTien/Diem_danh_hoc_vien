import 'package:flutter_secure_storage/flutter_secure_storage.dart';

import '../../features/auth/data/auth_models.dart';

class SecureStorageService {
  SecureStorageService([FlutterSecureStorage? storage])
      : _storage = storage ??
            const FlutterSecureStorage(
              aOptions: AndroidOptions(encryptedSharedPreferences: true),
            );

  static const _accessTokenKey = 'access_token';
  static const _refreshTokenKey = 'refresh_token';
  static const _pendingOtpEmailKey = 'pending_otp_email';

  final FlutterSecureStorage _storage;

  Future<TokenPair?> readTokens() async {
    final accessToken = await _storage.read(key: _accessTokenKey);
    final refreshToken = await _storage.read(key: _refreshTokenKey);
    if (accessToken == null || refreshToken == null) {
      return null;
    }
    return TokenPair(accessToken: accessToken, refreshToken: refreshToken);
  }

  Future<void> saveTokens(TokenPair tokens) async {
    await _storage.write(key: _accessTokenKey, value: tokens.accessToken);
    await _storage.write(key: _refreshTokenKey, value: tokens.refreshToken);
  }

  Future<void> clearTokens() async {
    await _storage.delete(key: _accessTokenKey);
    await _storage.delete(key: _refreshTokenKey);
  }

  Future<void> savePendingOtpEmail(String email) async {
    await _storage.write(key: _pendingOtpEmailKey, value: email);
  }

  Future<String?> readPendingOtpEmail() {
    return _storage.read(key: _pendingOtpEmailKey);
  }

  Future<void> clearPendingOtpEmail() {
    return _storage.delete(key: _pendingOtpEmailKey);
  }
}
