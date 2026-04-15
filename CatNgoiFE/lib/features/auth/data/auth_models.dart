import '../../../core/helpers/json_helper.dart';

enum AuthStatus { unknown, loading, authenticated, unauthenticated }

class TokenPair {
  const TokenPair({
    required this.accessToken,
    required this.refreshToken,
  });

  final String accessToken;
  final String refreshToken;

  factory TokenPair.fromJson(Map<String, dynamic> json) {
    final accessToken = JsonHelper.pick(json, const [
      'accessToken',
      'access_token',
      'token',
      'jwt',
    ]);
    final refreshToken = JsonHelper.pick(json, const [
      'refreshToken',
      'refresh_token',
      'refreshTokenValue',
    ]);
    return TokenPair(
      accessToken: accessToken?.toString() ?? '',
      refreshToken: refreshToken?.toString() ?? '',
    );
  }
}

class AuthUser {
  const AuthUser({
    required this.id,
    required this.name,
    required this.email,
    required this.role,
    this.phone,
    this.avatarUrl,
  });

  final String id;
  final String name;
  final String email;
  final String role;
  final String? phone;
  final String? avatarUrl;

  factory AuthUser.fromJson(Map<String, dynamic> json) {
    return AuthUser(
      id: JsonHelper.pick(json, const ['id', '_id', 'userId'])?.toString() ??
          '',
      name: JsonHelper.pick(json, const ['name', 'fullName', 'displayName'])
              ?.toString() ??
          'Người dùng',
      email: JsonHelper.pick(json, const ['email', 'username'])
              ?.toString() ??
          '',
      role: JsonHelper.pick(json, const ['role', 'userRole'])
              ?.toString() ??
          'member',
      phone: JsonHelper.pick(json, const ['phone', 'mobile'])?.toString(),
      avatarUrl: JsonHelper.pick(json, const ['avatarUrl', 'avatar'])
          ?.toString(),
    );
  }

  factory AuthUser.demo() {
    return const AuthUser(
      id: 'demo-user',
      name: 'Admin Cát Nổi',
      email: 'admin@example.com',
      role: 'admin',
    );
  }
}

class LoginRequest {
  const LoginRequest({
    required this.email,
    required this.password,
  });

  final String email;
  final String password;

  Map<String, dynamic> toJson() => {
        'email': email,
        'password': password,
      };
}

class RegisterRequest {
  const RegisterRequest({
    required this.fullName,
    required this.email,
    required this.password,
    required this.confirmPassword,
    required this.phone,
  });

  final String fullName;
  final String email;
  final String password;
  final String confirmPassword;
  final String phone;

  Map<String, dynamic> toJson() => {
        'fullName': fullName,
        'email': email,
        'password': password,
        'confirmPassword': confirmPassword,
        'phone': phone,
      };
}

class OtpRequest {
  const OtpRequest({
    required this.email,
    required this.otp,
  });

  final String email;
  final String otp;

  Map<String, dynamic> toJson() => {
        'email': email,
        'otp': otp,
      };
}

class AuthMessage {
  const AuthMessage({
    required this.success,
    required this.message,
    this.email,
  });

  final bool success;
  final String message;
  final String? email;
}

class AuthLoginResult {
  const AuthLoginResult({
    required this.tokens,
    required this.user,
  });

  final TokenPair tokens;
  final AuthUser user;
}

class AuthState {
  const AuthState({
    required this.status,
    this.user,
    this.tokens,
    this.errorMessage,
  });

  const AuthState.unknown()
      : status = AuthStatus.unknown,
        user = null,
        tokens = null,
        errorMessage = null;

  const AuthState.loading()
      : status = AuthStatus.loading,
        user = null,
        tokens = null,
        errorMessage = null;

  const AuthState.authenticated({
    required this.user,
    required this.tokens,
  })  : status = AuthStatus.authenticated,
        errorMessage = null;

  const AuthState.unauthenticated({String? message})
      : status = AuthStatus.unauthenticated,
        user = null,
        tokens = null,
        errorMessage = message;

  final AuthStatus status;
  final AuthUser? user;
  final TokenPair? tokens;
  final String? errorMessage;

  bool get isAuthenticated => status == AuthStatus.authenticated;
  bool get isBusy => status == AuthStatus.loading;

  AuthState copyWith({
    AuthStatus? status,
    AuthUser? user,
    TokenPair? tokens,
    String? errorMessage,
  }) {
    return AuthState(
      status: status ?? this.status,
      user: user ?? this.user,
      tokens: tokens ?? this.tokens,
      errorMessage: errorMessage,
    );
  }
}
