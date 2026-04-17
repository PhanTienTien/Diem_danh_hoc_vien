import api from './api';
import type {
  ApiResponse,
  User,
  UpdateUserRequest,
  PageResponse,
} from '../types';

export const userService = {
  getAllUsers: async (params?: {
    page?: number;
    size?: number;
  }): Promise<ApiResponse<PageResponse<User>>> => {
    const response = await api.get<ApiResponse<PageResponse<User>>>('/api/users', { params });
    return response.data;
  },

  getUserById: async (id: number): Promise<ApiResponse<User>> => {
    const response = await api.get<ApiResponse<User>>(`/api/users/${id}`);
    return response.data;
  },

  updateUser: async (id: number, data: UpdateUserRequest): Promise<ApiResponse<User>> => {
    const response = await api.put<ApiResponse<User>>(`/api/users/${id}`, data);
    return response.data;
  },

  deleteUser: async (id: number): Promise<ApiResponse<string>> => {
    const response = await api.delete<ApiResponse<string>>(`/api/users/${id}`);
    return response.data;
  },

  updateUserStatus: async (id: number, status: string): Promise<ApiResponse<User>> => {
    const response = await api.patch<ApiResponse<User>>(`/api/users/${id}/status`, null, { params: { status } });
    return response.data;
  },
};
