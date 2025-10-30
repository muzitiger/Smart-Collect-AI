// System Monitor API service implementation

import { apiClient } from './client';
import { SystemMonitorAPI } from '../../types/api';
import {
  ServiceStatus,
  SystemMetrics,
  LogEntry,
  SystemAlert,
  HealthCheckResult,
} from '../../types/system';
import { ApiResponse } from '../../types/common';
import { MOCK_SERVICE_STATUS, MOCK_SYSTEM_METRICS } from './mockData';

export class SystemMonitorService implements SystemMonitorAPI {
  async getServiceStatus(): Promise<ApiResponse<ServiceStatus[]>> {
    if (import.meta.env.VITE_USE_MOCK_AUTH === 'true') {
      return new Promise((resolve) => {
        setTimeout(() => {
          resolve({
            success: true,
            data: MOCK_SERVICE_STATUS,
            message: 'Success',
            timestamp: new Date(),
          });
        }, 500);
      });
    }

    return apiClient.get<ServiceStatus[]>('/system/services');
  }

  async getServiceById(
    serviceName: string
  ): Promise<ApiResponse<ServiceStatus>> {
    if (import.meta.env.VITE_USE_MOCK_AUTH === 'true') {
      return new Promise((resolve) => {
        setTimeout(() => {
          const service = MOCK_SERVICE_STATUS.find(s => s.name === serviceName);
          if (service) {
            resolve({
              success: true,
              data: service,
              message: 'Success',
              timestamp: new Date(),
            });
          } else {
            resolve({
              success: false,
              message: 'Service not found',
              timestamp: new Date(),
            });
          }
        }, 300);
      });
    }

    return apiClient.get<ServiceStatus>(`/system/services/${serviceName}`);
  }

  async getSystemMetrics(): Promise<ApiResponse<SystemMetrics>> {
    if (import.meta.env.VITE_USE_MOCK_AUTH === 'true') {
      return new Promise((resolve) => {
        setTimeout(() => {
          // Add some randomness to make it look live
          const metrics = {
            ...MOCK_SYSTEM_METRICS,
            cpu: {
              ...MOCK_SYSTEM_METRICS.cpu,
              usage: Math.round((40 + Math.random() * 20) * 10) / 10,
            },
            memory: {
              ...MOCK_SYSTEM_METRICS.memory,
              usage: Math.round((35 + Math.random() * 15) * 10) / 10,
            },
            timestamp: new Date(),
          };
          
          resolve({
            success: true,
            data: metrics,
            message: 'Success',
            timestamp: new Date(),
          });
        }, 400);
      });
    }

    return apiClient.get<SystemMetrics>('/system/metrics');
  }

  async getServiceLogs(
    serviceName: string,
    limit = 100
  ): Promise<ApiResponse<LogEntry[]>> {
    if (import.meta.env.VITE_USE_MOCK_AUTH === 'true') {
      return new Promise((resolve) => {
        setTimeout(() => {
          const mockLogs: LogEntry[] = [
            {
              id: '1',
              timestamp: new Date(),
              level: 'INFO',
              message: `${serviceName} service started successfully`,
              service: serviceName,
              source: 'application',
            },
            {
              id: '2',
              timestamp: new Date(Date.now() - 60000),
              level: 'DEBUG',
              message: 'Processing request',
              service: serviceName,
              source: 'request-handler',
            },
            {
              id: '3',
              timestamp: new Date(Date.now() - 120000),
              level: 'WARN',
              message: 'High memory usage detected',
              service: serviceName,
              source: 'monitor',
            },
          ].slice(0, limit);
          
          resolve({
            success: true,
            data: mockLogs,
            message: 'Success',
            timestamp: new Date(),
          });
        }, 300);
      });
    }

    const params = new URLSearchParams({ limit: String(limit) });
    return apiClient.get<LogEntry[]>(
      `/system/services/${serviceName}/logs?${params}`
    );
  }

  async getSystemAlerts(
    resolved?: boolean
  ): Promise<ApiResponse<SystemAlert[]>> {
    if (import.meta.env.VITE_USE_MOCK_AUTH === 'true') {
      return new Promise((resolve) => {
        setTimeout(() => {
          const mockAlerts: SystemAlert[] = [
            {
              id: '1',
              title: '催收服务响应时间过长',
              message: '催收服务平均响应时间超过200ms',
              severity: 'WARNING',
              service: 'collection-service',
              timestamp: new Date(Date.now() - 300000),
              resolved: resolved === true ? true : false,
              resolvedAt: resolved === true ? new Date() : undefined,
              resolvedBy: resolved === true ? 'admin' : undefined,
            },
            {
              id: '2',
              title: '数据库连接数过高',
              message: '数据库连接数接近最大限制',
              severity: 'ERROR',
              service: 'database',
              timestamp: new Date(Date.now() - 600000),
              resolved: resolved === true ? true : false,
              resolvedAt: resolved === true ? new Date() : undefined,
              resolvedBy: resolved === true ? 'admin' : undefined,
            },
          ];
          
          const filteredAlerts = resolved !== undefined 
            ? mockAlerts.filter(alert => alert.resolved === resolved)
            : mockAlerts;
          
          resolve({
            success: true,
            data: filteredAlerts,
            message: 'Success',
            timestamp: new Date(),
          });
        }, 400);
      });
    }

    const params = resolved !== undefined ? `?resolved=${resolved}` : '';
    return apiClient.get<SystemAlert[]>(`/system/alerts${params}`);
  }

  async resolveAlert(alertId: string): Promise<ApiResponse<void>> {
    if (import.meta.env.VITE_USE_MOCK_AUTH === 'true') {
      return new Promise((resolve) => {
        setTimeout(() => {
          resolve({
            success: true,
            data: undefined,
            message: 'Alert resolved successfully',
            timestamp: new Date(),
          });
        }, 300);
      });
    }

    return apiClient.post<void>(`/system/alerts/${alertId}/resolve`);
  }

  async getHealthCheck(
    serviceName: string
  ): Promise<ApiResponse<HealthCheckResult>> {
    if (import.meta.env.VITE_USE_MOCK_AUTH === 'true') {
      return new Promise((resolve) => {
        setTimeout(() => {
          const service = MOCK_SERVICE_STATUS.find(s => s.name === serviceName);
          const healthResult: HealthCheckResult = {
            service: serviceName,
            status: service?.status || 'UNKNOWN',
            timestamp: new Date(),
            checks: [
              { name: 'database', status: 'HEALTHY', responseTime: 45 },
              { name: 'cache', status: 'HEALTHY', responseTime: 12 },
              { name: 'external-api', status: service?.status === 'WARNING' ? 'WARNING' : 'HEALTHY', responseTime: 120 },
            ],
            uptime: service?.uptime || 99.9,
            version: service?.version || '1.0.0',
          };
          
          resolve({
            success: true,
            data: healthResult,
            message: 'Success',
            timestamp: new Date(),
          });
        }, 300);
      });
    }

    return apiClient.get<HealthCheckResult>(
      `/system/services/${serviceName}/health`
    );
  }

  subscribeToAlerts(): WebSocket {
    if (import.meta.env.VITE_USE_MOCK_AUTH === 'true') {
      // Create a mock WebSocket for development
      const mockWs = new WebSocket('ws://localhost:3000/mock');
      setTimeout(() => {
        const mockAlert = {
          type: 'alert',
          data: {
            id: Date.now().toString(),
            title: '新的系统警报',
            message: '这是一个模拟的实时警报',
            severity: 'INFO',
            service: 'mock-service',
            timestamp: new Date(),
          },
        };
        mockWs.dispatchEvent(new MessageEvent('message', {
          data: JSON.stringify(mockAlert),
        }));
      }, 2000);
      return mockWs;
    }

    return apiClient.createWebSocket('/system/alerts/subscribe');
  }
}

// Export singleton instance
export const systemMonitorService = new SystemMonitorService();
