import api from './api';
import type {
  ApiResponse,
  Class,
  CreateClassRequest,
  GLV,
  PageResponse,
  ClassAttendanceSummary,
} from '../types';

export const classService = {
  getAllClasses: async (params?: {
    academicYear?: string;
    gradeLevel?: number;
    page?: number;
    size?: number;
  }): Promise<ApiResponse<PageResponse<Class>>> => {
    const response = await api.get<ApiResponse<PageResponse<Class>>>('/api/classes', { params });
    return response.data;
  },

  getClassById: async (id: number): Promise<ApiResponse<Class>> => {
    const response = await api.get<ApiResponse<Class>>(`/api/classes/${id}`);
    return response.data;
  },

  createClass: async (data: CreateClassRequest): Promise<ApiResponse<Class>> => {
    const response = await api.post<ApiResponse<Class>>('/api/classes', data);
    return response.data;
  },

  updateClass: async (id: number, data: CreateClassRequest): Promise<ApiResponse<Class>> => {
    const response = await api.put<ApiResponse<Class>>(`/api/classes/${id}`, data);
    return response.data;
  },

  deleteClass: async (id: number): Promise<ApiResponse<string>> => {
    const response = await api.delete<ApiResponse<string>>(`/api/classes/${id}`);
    return response.data;
  },

  searchClasses: async (params?: {
    academicYear?: string;
    gradeLevel?: number;
    keyword?: string;
    page?: number;
    size?: number;
  }): Promise<ApiResponse<PageResponse<Class>>> => {
    const response = await api.get<ApiResponse<PageResponse<Class>>>('/api/classes/search', { params });
    return response.data;
  },

  getClassGlvs: async (id: number): Promise<ApiResponse<GLV[]>> => {
    const response = await api.get<ApiResponse<GLV[]>>(`/api/classes/${id}/glv`);
    return response.data;
  },

  getClassLeader: async (id: number): Promise<ApiResponse<GLV>> => {
    const response = await api.get<ApiResponse<GLV>>(`/api/classes/${id}/leader`);
    return response.data;
  },

  getClassAttendanceSummary: async (
    id: number,
    startDate?: string,
    endDate?: string
  ): Promise<ApiResponse<ClassAttendanceSummary>> => {
    const params: any = {};
    if (startDate) params.startDate = startDate;
    if (endDate) params.endDate = endDate;
    const response = await api.get<ApiResponse<ClassAttendanceSummary>>(`/api/classes/${id}/attendance-summary`, { params });
    return response.data;
  },

  getClassesWithoutAttendanceForToday: async (): Promise<ApiResponse<Class[]>> => {
    const response = await api.get<ApiResponse<Class[]>>('/api/classes/without-attendance-today');
    return response.data;
  },

  assignGlv: async (classId: number, glvId: number): Promise<ApiResponse<GLV>> => {
    const response = await api.post<ApiResponse<GLV>>(`/api/classes/${classId}/assign-glv`, null, { params: { glvId } });
    return response.data;
  },

  removeGlv: async (classId: number, glvId: number): Promise<ApiResponse<string>> => {
    const response = await api.delete<ApiResponse<string>>(`/api/classes/${classId}/assign-glv/${glvId}`);
    return response.data;
  },
};
