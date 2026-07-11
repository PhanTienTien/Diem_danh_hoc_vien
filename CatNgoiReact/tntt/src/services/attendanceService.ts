import api from './api';
import type {
  ApiResponse,
  Attendance,
  CreateAttendanceRequest,
  QrAttendanceRequest,
  PageResponse,
} from '../types';

export const attendanceService = {
  recordAttendance: async (data: CreateAttendanceRequest): Promise<ApiResponse<Attendance>> => {
    const response = await api.post<ApiResponse<Attendance>>('/api/attendance', data);
    return response.data;
  },

  recordBatchAttendance: async (data: CreateAttendanceRequest[]): Promise<ApiResponse<Attendance[]>> => {
    const response = await api.post<ApiResponse<Attendance[]>>('/api/attendance/batch', data);
    return response.data;
  },

  recordAttendanceByQr: async (data: QrAttendanceRequest): Promise<ApiResponse<Attendance>> => {
    const response = await api.post<ApiResponse<Attendance>>('/api/attendance/qr', data);
    return response.data;
  },

  getStudentAttendance: async (studentId: number, params?: {
    startDate?: string;
    endDate?: string;
  }): Promise<ApiResponse<Attendance[]>> => {
    const response = await api.get<ApiResponse<Attendance[]>>(`/api/attendance/student/${studentId}`, { params });
    return response.data;
  },

  getAttendanceByDate: async (date: string): Promise<ApiResponse<Attendance[]>> => {
    const response = await api.get<ApiResponse<Attendance[]>>(`/api/attendance/date/${date}`);
    return response.data;
  },

  searchAttendance: async (params?: {
    studentId?: number;
    startDate?: string;
    endDate?: string;
    status?: 'PRESENT' | 'ABSENT' | 'LATE' | 'EXCUSED';
    page?: number;
    size?: number;
  }): Promise<ApiResponse<PageResponse<Attendance>>> => {
    const response = await api.get<ApiResponse<PageResponse<Attendance>>>('/api/attendance/search', { params });
    return response.data;
  },

  getAttendanceStats: async (studentId: number, params: {
    startDate: string;
    endDate: string;
  }): Promise<ApiResponse<number>> => {
    const response = await api.get<ApiResponse<number>>(`/api/attendance/stats/${studentId}`, { params });
    return response.data;
  },

  getStudentsInClassForAttendance: async (classId: number, academicYear: string): Promise<ApiResponse<any[]>> => {
    const response = await api.get<ApiResponse<any[]>>(`/api/attendance/class/${classId}/students`, {
      params: { academicYear }
    });
    return response.data;
  },

  saveClassAttendanceSummary: async (data: {
    classId: number;
    attendanceDate: string;
    totalStudents: number;
    presentCount: number;
    lateCount: number;
    absentCount: number;
    excusedCount: number;
    notes?: string;
  }): Promise<ApiResponse<void>> => {
    const response = await api.post<ApiResponse<void>>('/api/attendance/summary', data);
    return response.data;
  },
};
