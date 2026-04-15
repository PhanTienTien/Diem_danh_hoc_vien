import api from './api';
import type {
  ApiResponse,
  GLV,
  CreateGlvRequest,
  TeacherPosition,
} from '../types';

export const glvService = {
  getAllGlvs: async (params?: {
    page?: number;
    size?: number;
  }): Promise<ApiResponse<GLV[]>> => {
    const response = await api.get<ApiResponse<GLV[]>>('/api/glv', { params });
    return response.data;
  },

  getGlvById: async (id: number): Promise<ApiResponse<GLV>> => {
    const response = await api.get<ApiResponse<GLV>>(`/api/glv/${id}`);
    return response.data;
  },

  createGlv: async (data: CreateGlvRequest): Promise<ApiResponse<GLV>> => {
    const response = await api.post<ApiResponse<GLV>>('/api/glv', data);
    return response.data;
  },

  updateGlv: async (id: number, data: CreateGlvRequest): Promise<ApiResponse<GLV>> => {
    const response = await api.put<ApiResponse<GLV>>(`/api/glv/${id}`, data);
    return response.data;
  },

  deleteGlv: async (id: number): Promise<ApiResponse<string>> => {
    const response = await api.delete<ApiResponse<string>>(`/api/glv/${id}`);
    return response.data;
  },

  getGlvsByPosition: async (position: TeacherPosition): Promise<ApiResponse<GLV[]>> => {
    const response = await api.get<ApiResponse<GLV[]>>(`/api/glv/position/${position}`);
    return response.data;
  },

  getGlvsByClass: async (className: string): Promise<ApiResponse<GLV[]>> => {
    const response = await api.get<ApiResponse<GLV[]>>(`/api/glv/class/${className}`);
    return response.data;
  },

  getLeaderByClass: async (className: string): Promise<ApiResponse<GLV>> => {
    const response = await api.get<ApiResponse<GLV>>(`/api/glv/class/${className}/leader`);
    return response.data;
  },

  searchGlvs: async (keyword: string): Promise<ApiResponse<GLV[]>> => {
    const response = await api.get<ApiResponse<GLV[]>>(`/api/glv/search?keyword=${keyword}`);
    return response.data;
  },

  getAllLeaders: async (): Promise<ApiResponse<GLV[]>> => {
    const response = await api.get<ApiResponse<GLV[]>>('/api/glv/leaders');
    return response.data;
  },
};
