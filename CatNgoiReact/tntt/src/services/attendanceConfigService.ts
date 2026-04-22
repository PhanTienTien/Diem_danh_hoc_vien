import api from './api';
import type { ApiResponse } from '../types';

export interface AttendanceConfig {
  id: number;
  dayOfWeek: number;      // 0=Sunday, 1=Monday, ..., 6=Saturday
  startTime: string;      // Format: "HH:mm" (e.g., "07:30")
  lateThreshold: string;  // Format: "HH:mm" (e.g., "07:40")
  isActive: boolean;
  description?: string;
  createdAt?: string;
  updatedAt?: string;
}

export interface AttendanceConfigRequest {
  dayOfWeek: number;      // 0=Sunday, 1=Monday, ..., 6=Saturday
  startTime: string;
  lateThreshold: string;
  description?: string;
  isActive?: boolean;
}

export const attendanceConfigService = {
  getCurrentConfig: async (): Promise<ApiResponse<AttendanceConfig>> => {
    const response = await api.get<ApiResponse<AttendanceConfig>>('/api/attendance/config');
    return response.data;
  },

  saveConfig: async (data: AttendanceConfigRequest): Promise<ApiResponse<AttendanceConfig>> => {
    const response = await api.post<ApiResponse<AttendanceConfig>>('/api/attendance/config', data);
    return response.data;
  },

  updateConfig: async (id: number, data: AttendanceConfigRequest): Promise<ApiResponse<AttendanceConfig>> => {
    const response = await api.put<ApiResponse<AttendanceConfig>>(`/api/attendance/config/${id}`, data);
    return response.data;
  },
};
