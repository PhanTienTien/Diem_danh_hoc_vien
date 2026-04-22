import api from './api';
import type { ApiResponse, MonthlyReport, StudentRanking } from '../types';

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

  getTopAttendanceStudents: async (
    startDate: string,
    endDate: string,
    academicYear: string,
    classId?: number,
    limit: number = 10
  ): Promise<ApiResponse<StudentRanking[]>> => {
    const params: any = { startDate, endDate, academicYear, limit };
    if (classId) params.classId = classId;
    const response = await api.get<ApiResponse<StudentRanking[]>>('/api/reports/top-attendance', { params });
    return response.data;
  },

  getLowAttendanceStudents: async (
    startDate: string,
    endDate: string,
    academicYear: string,
    classId?: number,
    limit: number = 10
  ): Promise<ApiResponse<StudentRanking[]>> => {
    const params: any = { startDate, endDate, academicYear, limit };
    if (classId) params.classId = classId;
    const response = await api.get<ApiResponse<StudentRanking[]>>('/api/reports/low-attendance', { params });
    return response.data;
  },
};
