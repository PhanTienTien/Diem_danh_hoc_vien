import api from './api';
import type {
  ApiResponse,
  AttendanceWarningDTO,
  WarningStatsDTO,
  AcknowledgeWarningRequest,
  WarningLevel,
} from '../types';

export const attendanceWarningService = {
  getWarningsByStudent: async (studentId: number): Promise<ApiResponse<AttendanceWarningDTO[]>> => {
    const response = await api.get<ApiResponse<AttendanceWarningDTO[]>>(`/api/attendance-warnings/student/${studentId}`);
    return response.data;
  },

  getUnacknowledgedWarnings: async (): Promise<ApiResponse<AttendanceWarningDTO[]>> => {
    const response = await api.get<ApiResponse<AttendanceWarningDTO[]>>('/api/attendance-warnings/unacknowledged');
    return response.data;
  },

  getWarningStats: async (): Promise<ApiResponse<WarningStatsDTO>> => {
    const response = await api.get<ApiResponse<WarningStatsDTO>>('/api/attendance-warnings/stats');
    return response.data;
  },

  createWarning: async (
    studentId: number,
    level: WarningLevel,
    reason: string
  ): Promise<ApiResponse<AttendanceWarningDTO>> => {
    const response = await api.post<ApiResponse<AttendanceWarningDTO>>(
      '/api/attendance-warnings',
      null,
      { params: { studentId, level, reason } }
    );
    return response.data;
  },

  acknowledgeWarning: async (
    warningId: number,
    notes?: string
  ): Promise<ApiResponse<AttendanceWarningDTO>> => {
    const response = await api.post<ApiResponse<AttendanceWarningDTO>>(
      `/api/attendance-warnings/${warningId}/acknowledge-simple`,
      null,
      { params: { notes } }
    );
    return response.data;
  },

  deleteWarning: async (warningId: number): Promise<ApiResponse<void>> => {
    const response = await api.delete<ApiResponse<void>>(`/api/attendance-warnings/${warningId}`);
    return response.data;
  },
};
