// Dashboard API service implementation

import { apiClient } from './client';
import { DashboardAPI, DashboardMetrics } from '../../types/api';
import { TimeRange, ApiResponse } from '../../types/common';
import { MOCK_DASHBOARD_METRICS } from './mockData';

export class DashboardService implements DashboardAPI {
  async getMetrics(
    timeRange: TimeRange
  ): Promise<ApiResponse<DashboardMetrics>> {
    // Use mock data in development when backend is not available
    if (import.meta.env.VITE_USE_MOCK_AUTH === 'true') {
      return new Promise((resolve) => {
        setTimeout(() => {
          resolve({
            success: true,
            data: MOCK_DASHBOARD_METRICS,
            message: 'Success',
            timestamp: new Date(),
          });
        }, 500);
      });
    }

    const params = new URLSearchParams({
      startDate: timeRange.start.toISOString(),
      endDate: timeRange.end.toISOString(),
    });

    return apiClient.get<DashboardMetrics>(`/dashboard/metrics?${params}`);
  }

  subscribeToUpdates(): EventSource {
    if (import.meta.env.VITE_USE_MOCK_AUTH === 'true') {
      // Create a mock EventSource for development
      const mockEventSource = new EventSource('data:text/plain,');
      setTimeout(() => {
        const event = new MessageEvent('message', {
          data: JSON.stringify(MOCK_DASHBOARD_METRICS),
        });
        mockEventSource.dispatchEvent(event);
      }, 1000);
      return mockEventSource;
    }

    return apiClient.createEventSource('/dashboard/updates');
  }
}

// Export singleton instance
export const dashboardService = new DashboardService();
