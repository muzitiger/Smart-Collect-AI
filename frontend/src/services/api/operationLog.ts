// Operation Log API service implementation

import { OperationLogAPI } from '../../types/api';
import {
  OperationLog,
  OperationLogRequest,
  OperationLogQueryParams,
  OperationType,
  OperationStatus,
} from '../../types/operationLog';
import { PageResponse, ApiResponse } from '../../types/common';

// Mock data for development
const mockOperationLogs: OperationLog[] = [
  {
    id: 'log1',
    userId: 'user1',
    userName: '张三',
    operation: OperationType.CREDIT_ADJUST,
    targetType: 'Customer',
    targetId: '1',
    targetName: '张三科技有限公司',
    description: '调整客户信用等级从良好到优秀',
    details: {
      previousLevel: 'GOOD',
      newLevel: 'EXCELLENT',
      previousScore: 750,
      newScore: 850,
      reason: '业务表现优秀，信用记录良好',
    },
    ipAddress: '192.168.1.100',
    userAgent: 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36',
    timestamp: new Date('2024-01-15T10:30:00'),
    status: OperationStatus.SUCCESS,
  },
  {
    id: 'log2',
    userId: 'user2',
    userName: '李四',
    operation: OperationType.CREDIT_ADJUST,
    targetType: 'Customer',
    targetId: '2',
    targetName: '李四贸易公司',
    description: '申请调整客户信用等级',
    details: {
      previousLevel: 'FAIR',
      newLevel: 'GOOD',
      reason: '客户最近付款记录改善',
    },
    ipAddress: '192.168.1.101',
    userAgent: 'Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36',
    timestamp: new Date('2024-01-14T15:20:00'),
    status: OperationStatus.PENDING,
  },
];

export class OperationLogService implements OperationLogAPI {
  async getOperationLogs(
    params: OperationLogQueryParams
  ): Promise<ApiResponse<PageResponse<OperationLog>>> {
    return new Promise((resolve) => {
      setTimeout(() => {
        let filteredLogs = [...mockOperationLogs];

        // Apply filters
        if (params.userId) {
          filteredLogs = filteredLogs.filter(log => log.userId === params.userId);
        }
        if (params.operation) {
          filteredLogs = filteredLogs.filter(log => log.operation === params.operation);
        }
        if (params.targetType) {
          filteredLogs = filteredLogs.filter(log => log.targetType === params.targetType);
        }
        if (params.targetId) {
          filteredLogs = filteredLogs.filter(log => log.targetId === params.targetId);
        }
        if (params.status) {
          filteredLogs = filteredLogs.filter(log => log.status === params.status);
        }
        if (params.startDate) {
          filteredLogs = filteredLogs.filter(log => 
            new Date(log.timestamp) >= params.startDate!
          );
        }
        if (params.endDate) {
          filteredLogs = filteredLogs.filter(log => 
            new Date(log.timestamp) <= params.endDate!
          );
        }

        // Sort by timestamp descending
        filteredLogs.sort((a, b) => 
          new Date(b.timestamp).getTime() - new Date(a.timestamp).getTime()
        );

        // Apply pagination
        const page = params.page - 1; // Convert to 0-based
        const pageSize = params.pageSize;
        const start = page * pageSize;
        const end = start + pageSize;
        const paginatedLogs = filteredLogs.slice(start, end);

        const pageResponse: PageResponse<OperationLog> = {
          content: paginatedLogs,
          totalElements: filteredLogs.length,
          totalPages: Math.ceil(filteredLogs.length / pageSize),
          number: page,
          size: pageSize,
          first: page === 0,
          last: page >= Math.ceil(filteredLogs.length / pageSize) - 1,
        };

        resolve({
          success: true,
          data: pageResponse,
          message: 'Success',
        });
      }, 300);
    });
  }

  async createOperationLog(
    logRequest: OperationLogRequest
  ): Promise<ApiResponse<OperationLog>> {
    return new Promise((resolve) => {
      setTimeout(() => {
        const newLog: OperationLog = {
          id: `log${Date.now()}`,
          userId: 'current-user', // This would come from auth context
          userName: '当前用户',
          operation: logRequest.operation,
          targetType: logRequest.targetType,
          targetId: logRequest.targetId,
          targetName: logRequest.targetName,
          description: logRequest.description,
          details: logRequest.details || {},
          ipAddress: '192.168.1.100', // This would be detected on backend
          userAgent: navigator.userAgent,
          timestamp: new Date(),
          status: OperationStatus.SUCCESS,
        };

        // Add to mock data
        mockOperationLogs.unshift(newLog);

        resolve({
          success: true,
          data: newLog,
          message: 'Operation log created successfully',
        });
      }, 200);
    });
  }

  async getOperationLogById(logId: string): Promise<ApiResponse<OperationLog>> {
    return new Promise((resolve) => {
      setTimeout(() => {
        const log = mockOperationLogs.find(l => l.id === logId);
        if (log) {
          resolve({
            success: true,
            data: log,
            message: 'Success',
          });
        } else {
          resolve({
            success: false,
            data: null as any,
            message: 'Operation log not found',
          });
        }
      }, 200);
    });
  }
}

// Export singleton instance
export const operationLogService = new OperationLogService();