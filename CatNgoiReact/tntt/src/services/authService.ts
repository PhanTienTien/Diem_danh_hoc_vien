import api from './api';
import type {
  ApiResponse,
  LoginRequest,
  RegisterRequest,
  VerifyOtpRequest,
  RefreshTokenRequest,
  ChangePasswordRequest,
  CreateUserRequest,
  AuthResponse,
} from '../types';

export const authService = {
  login: async (data: LoginRequest): Promise<ApiResponse<AuthResponse>> => {
    const response = await api.post<ApiResponse<AuthResponse>>('/api/auth/login', data);
    return response.data;
  },

  register: async (data: RegisterRequest): Promise<ApiResponse<string>> => {
    const response = await api.post<ApiResponse<string>>('/api/auth/register', data);
    return response.data;
  },

  verifyOtp: async (data: VerifyOtpRequest): Promise<ApiResponse<string>> => {
    const response = await api.post<ApiResponse<string>>('/api/auth/verify-otp', data);
    return response.data;
  },

  resendOtp: async (email: string): Promise<ApiResponse<string>> => {
    const response = await api.post<ApiResponse<string>>(`/api/auth/resend-otp?email=${email}`);
    return response.data;
  },

  refreshToken: async (data: RefreshTokenRequest): Promise<ApiResponse<AuthResponse>> => {
    const response = await api.post<ApiResponse<AuthResponse>>('/api/auth/refresh-token', data);
    return response.data;
  },

  logout: async (): Promise<ApiResponse<string>> => {
    const response = await api.post<ApiResponse<string>>('/api/auth/logout');
    return response.data;
  },

  changePassword: async (data: ChangePasswordRequest): Promise<ApiResponse<string>> => {
    const response = await api.post<ApiResponse<string>>('/api/auth/change-password', data);
    return response.data;
  },

  createUser: async (data: CreateUserRequest): Promise<ApiResponse<string>> => {
    const response = await api.post<ApiResponse<string>>('/api/auth/create-user', data);
    return response.data;
  },
};
