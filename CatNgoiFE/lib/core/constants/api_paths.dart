class ApiPaths {
  const ApiPaths._();

  static const login = '/api/auth/login';
  static const register = '/api/auth/register';
  static const me = '/api/auth/me';
  static const verifyOtp = '/api/auth/verify-otp';
  static const resendOtp = '/api/auth/resend-otp';
  static const refreshToken = '/api/auth/refresh-token';
  static const logout = '/api/auth/logout';

  static const students = '/api/students';
  static const classes = '/api/classes';
  static const glv = '/api/glv';
  static const attendanceBatch = '/api/attendance/batch';
  static const attendanceQr = '/api/attendance/qr';
}
