import api from './api';
import type {
  ApiResponse,
  Student,
  CreateStudentRequest,
  UpdateStudentRequest,
  PageResponse,
  AttendanceRate,
} from '../types';

export const studentService = {
  getAllStudents: async (params?: {
    status?: 'ACTIVE' | 'INACTIVE';
    page?: number;
    size?: number;
  }): Promise<ApiResponse<PageResponse<Student>>> => {
    const response = await api.get<ApiResponse<PageResponse<Student>>>('/api/students', { params });
    return response.data;
  },

  getStudentById: async (id: number): Promise<ApiResponse<Student>> => {
    const response = await api.get<ApiResponse<Student>>(`/api/students/${id}`);
    return response.data;
  },

  getStudentByCode: async (studentCode: string): Promise<ApiResponse<Student>> => {
    const response = await api.get<ApiResponse<Student>>(`/api/students/code/${studentCode}`);
    return response.data;
  },

  createStudent: async (data: CreateStudentRequest): Promise<ApiResponse<Student>> => {
    const response = await api.post<ApiResponse<Student>>('/api/students', data);
    return response.data;
  },

  updateStudent: async (id: number, data: UpdateStudentRequest): Promise<ApiResponse<Student>> => {
    const response = await api.put<ApiResponse<Student>>(`/api/students/${id}`, data);
    return response.data;
  },

  deleteStudent: async (id: number): Promise<ApiResponse<string>> => {
    const response = await api.delete<ApiResponse<string>>(`/api/students/${id}`);
    return response.data;
  },

  searchStudents: async (params?: {
    keyword?: string;
    status?: 'ACTIVE' | 'INACTIVE';
    page?: number;
    size?: number;
  }): Promise<ApiResponse<PageResponse<Student>>> => {
    const response = await api.get<ApiResponse<PageResponse<Student>>>('/api/students/search', { params });
    return response.data;
  },

  getStudentsByClass: async (classId: number, academicYear?: string): Promise<ApiResponse<Student[]>> => {
    const params = academicYear ? { academicYear } : undefined;
    const response = await api.get<ApiResponse<Student[]>>(`/api/students/class/${classId}`, { params });
    return response.data;
  },

  getStudentAttendanceRate: async (
    id: number,
    startDate?: string,
    endDate?: string
  ): Promise<ApiResponse<AttendanceRate>> => {
    const params: any = {};
    if (startDate) params.startDate = startDate;
    if (endDate) params.endDate = endDate;
    const response = await api.get<ApiResponse<AttendanceRate>>(`/api/students/${id}/attendance-rate`, { params });
    return response.data;
  },
};
