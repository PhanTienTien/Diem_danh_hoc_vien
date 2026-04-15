class AppConstants {
  const AppConstants._();

  static const appName = 'Cat Ngoi FE';
  static const defaultPageSize = 20;
  static const requestTimeoutSeconds = 25;
  static const useMockData = bool.fromEnvironment(
    'USE_MOCK_DATA',
    defaultValue: true,
  );
  static const apiBaseUrl = String.fromEnvironment(
    'API_BASE_URL',
    defaultValue: 'http://localhost:8080',
  );
}
