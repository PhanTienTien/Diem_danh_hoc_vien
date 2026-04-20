import api from './api';
import type { ApiResponse, MonthlyReport } from '../types';

export const reportService = {
  generateMonthlyReport: async (yearMonth: string, classId?: number): Promise<ApiResponse<MonthlyReport>> => {
    const params: any = { yearMonth };
    if (classId) params.classId = classId;
    const response = await api.get<ApiResponse<MonthlyReport>>('/api/reports/monthly', { params });
    return response.data;
  },

  exportMonthlyReportToExcel: async (yearMonth: string, classId?: number): Promise<Blob> => {
    const params: any = { yearMonth };
    if (classId) params.classId = classId;
    const response = await api.get('/api/reports/monthly/excel', {
      params,
      responseType: 'blob',
    });
    return response.data;
  },

  exportMonthlyReportToPdf: async (yearMonth: string, classId?: number): Promise<Blob> => {
    const params: any = { yearMonth };
    if (classId) params.classId = classId;
    const response = await api.get('/api/reports/monthly/pdf', {
      params,
      responseType: 'blob',
    });
    return response.data;
  },
};
