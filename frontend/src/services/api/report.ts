// Report API service implementation

import { apiClient } from './client';
import { ReportAPI } from '../../types/api';
import {
  ReportTemplate,
  ReportConfig,
  ReportData,
  ReportSchedule,
  ExportFormat,
} from '../../types/report';
import { ApiResponse } from '../../types/common';

// Mock data for development
const mockReportTemplates: ReportTemplate[] = [
  {
    id: '1',
    name: '客户信用报表',
    description: '客户信用评级和风险分析报表',
    category: '信用管理',
    parameters: [],
    createdAt: new Date('2024-01-01'),
    updatedAt: new Date('2024-01-15'),
  },
  {
    id: '2',
    name: '逾期催收报表',
    description: '逾期客户催收情况统计报表',
    category: '催收管理',
    parameters: [],
    createdAt: new Date('2024-01-01'),
    updatedAt: new Date('2024-01-15'),
  },
];

export class ReportService implements ReportAPI {
  async getReportTemplates(): Promise<ApiResponse<ReportTemplate[]>> {
    if (import.meta.env.VITE_USE_MOCK_AUTH === 'true') {
      return new Promise((resolve) => {
        setTimeout(() => {
          resolve({
            success: true,
            data: mockReportTemplates,
            message: 'Success',
          });
        }, 500);
      });
    }
    
    return apiClient.get<ReportTemplate[]>('/reports/templates');
  }

  async getReportTemplate(
    templateId: string
  ): Promise<ApiResponse<ReportTemplate>> {
    return apiClient.get<ReportTemplate>(`/reports/templates/${templateId}`);
  }

  async generateReport(config: ReportConfig): Promise<ApiResponse<ReportData>> {
    return apiClient.post<ReportData>('/reports/generate', config);
  }

  async getReportData(reportId: string): Promise<ApiResponse<ReportData>> {
    return apiClient.get<ReportData>(`/reports/${reportId}`);
  }

  async exportReport(reportId: string, format: ExportFormat): Promise<Blob> {
    const response = await fetch(
      `${apiClient['config'].baseURL}/reports/${reportId}/export?format=${format}`,
      {
        method: 'GET',
        headers: {
          Authorization: `Bearer ${apiClient['config'].tokenStorage.getAccessToken()}`,
        },
      }
    );

    if (!response.ok) {
      throw new Error(`Export failed: ${response.statusText}`);
    }

    return response.blob();
  }

  async scheduleReport(schedule: ReportSchedule): Promise<ApiResponse<void>> {
    return apiClient.post<void>('/reports/schedule', schedule);
  }

  async getScheduledReports(): Promise<ApiResponse<ReportSchedule[]>> {
    return apiClient.get<ReportSchedule[]>('/reports/schedules');
  }

  async updateReportSchedule(
    scheduleId: string,
    schedule: Partial<ReportSchedule>
  ): Promise<ApiResponse<void>> {
    return apiClient.patch<void>(`/reports/schedules/${scheduleId}`, schedule);
  }

  async deleteReportSchedule(scheduleId: string): Promise<ApiResponse<void>> {
    return apiClient.delete<void>(`/reports/schedules/${scheduleId}`);
  }

  async getReportHistory(limit = 50): Promise<ApiResponse<ReportData[]>> {
    const params = new URLSearchParams({ limit: String(limit) });
    return apiClient.get<ReportData[]>(`/reports/history?${params}`);
  }
}

// Export singleton instance
export const reportService = new ReportService();
