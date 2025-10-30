// Overdue Follow-up API service implementation

import { apiClient } from './client';
import { OverdueFollowAPI } from '../../types/api';
import {
  OverdueCustomer,
  FollowUpRecord,
  FollowUpRequest,
  OverdueStatistics,
} from '../../types/overdue';
import { TimeRange, ApiResponse } from '../../types/common';
import { MOCK_OVERDUE_CUSTOMERS, MOCK_FOLLOWUP_RECORDS } from './mockData';

export class OverdueFollowService implements OverdueFollowAPI {
  async getOverdueCustomers(
    userId?: string
  ): Promise<ApiResponse<OverdueCustomer[]>> {
    // Use mock data in development when backend is not available
    if (import.meta.env.VITE_USE_MOCK_AUTH === 'true') {
      return new Promise((resolve) => {
        setTimeout(() => {
          let customers = [...MOCK_OVERDUE_CUSTOMERS];
          if (userId) {
            customers = customers.filter(c => c.assignedCollector === userId);
          }
          resolve({
            success: true,
            data: customers,
            message: 'Success',
            timestamp: new Date(),
          });
        }, 500);
      });
    }

    const params = userId ? `?assignedTo=${userId}` : '';
    return apiClient.get<OverdueCustomer[]>(`/overdue/customers${params}`);
  }

  async getOverdueCustomerById(
    customerId: string
  ): Promise<ApiResponse<OverdueCustomer>> {
    if (import.meta.env.VITE_USE_MOCK_AUTH === 'true') {
      return new Promise((resolve) => {
        setTimeout(() => {
          const customer = MOCK_OVERDUE_CUSTOMERS.find(c => c.id === customerId);
          if (customer) {
            resolve({
              success: true,
              data: customer,
              message: 'Success',
              timestamp: new Date(),
            });
          } else {
            resolve({
              success: false,
              message: 'Customer not found',
              timestamp: new Date(),
            });
          }
        }, 300);
      });
    }

    return apiClient.get<OverdueCustomer>(`/overdue/customers/${customerId}`);
  }

  async submitFollowUp(followUp: FollowUpRequest): Promise<ApiResponse<void>> {
    if (import.meta.env.VITE_USE_MOCK_AUTH === 'true') {
      return new Promise((resolve) => {
        setTimeout(() => {
          // Add to mock data
          const newRecord: FollowUpRecord = {
            id: `f${Date.now()}`,
            customerId: followUp.customerId,
            contactDate: new Date(),
            contactMethod: followUp.contactMethod,
            contactPerson: followUp.contactPerson || '',
            summary: followUp.summary,
            result: followUp.result,
            nextFollowUpDate: followUp.nextFollowUpDate,
            amount: followUp.amount,
            createdBy: 'current-user',
            createdAt: new Date(),
          };
          
          if (!MOCK_FOLLOWUP_RECORDS[followUp.customerId]) {
            MOCK_FOLLOWUP_RECORDS[followUp.customerId] = [];
          }
          MOCK_FOLLOWUP_RECORDS[followUp.customerId].unshift(newRecord);
          
          resolve({
            success: true,
            data: undefined,
            message: 'Follow-up record created successfully',
            timestamp: new Date(),
          });
        }, 800);
      });
    }

    return apiClient.post<void>('/overdue/follow-up', followUp);
  }

  async getFollowUpHistory(
    customerId: string
  ): Promise<ApiResponse<FollowUpRecord[]>> {
    if (import.meta.env.VITE_USE_MOCK_AUTH === 'true') {
      return new Promise((resolve) => {
        setTimeout(() => {
          const records = MOCK_FOLLOWUP_RECORDS[customerId] || [];
          resolve({
            success: true,
            data: records,
            message: 'Success',
            timestamp: new Date(),
          });
        }, 300);
      });
    }

    return apiClient.get<FollowUpRecord[]>(
      `/overdue/customers/${customerId}/follow-up`
    );
  }

  async updateFollowUpStatus(
    recordId: string,
    status: string
  ): Promise<ApiResponse<void>> {
    if (import.meta.env.VITE_USE_MOCK_AUTH === 'true') {
      return new Promise((resolve) => {
        setTimeout(() => {
          resolve({
            success: true,
            data: undefined,
            message: 'Status updated successfully',
            timestamp: new Date(),
          });
        }, 300);
      });
    }

    return apiClient.patch<void>(`/overdue/follow-up/${recordId}`, { status });
  }

  async getOverdueStatistics(
    timeRange: TimeRange
  ): Promise<ApiResponse<OverdueStatistics>> {
    if (import.meta.env.VITE_USE_MOCK_AUTH === 'true') {
      return new Promise((resolve) => {
        setTimeout(() => {
          const mockStats: OverdueStatistics = {
            totalOverdueAmount: 60000,
            totalOverdueCustomers: 3,
            averageOverdueDays: 30,
            collectionSuccessRate: 0.78,
            overdueByAge: [
              { ageRange: '1-30天', count: 1, amount: 15000 },
              { ageRange: '31-60天', count: 1, amount: 25000 },
              { ageRange: '60天以上', count: 1, amount: 20000 },
            ],
            overdueByPriority: [
              { priority: 'URGENT', count: 1, amount: 20000 },
              { priority: 'HIGH', count: 1, amount: 25000 },
              { priority: 'MEDIUM', count: 1, amount: 15000 },
            ],
            collectionTrend: [
              { date: new Date('2024-01-01'), collected: 5000, target: 8000 },
              { date: new Date('2024-01-02'), collected: 7000, target: 8000 },
              { date: new Date('2024-01-03'), collected: 6000, target: 8000 },
              { date: new Date('2024-01-04'), collected: 9000, target: 8000 },
              { date: new Date('2024-01-05'), collected: 8500, target: 8000 },
            ],
          };
          
          resolve({
            success: true,
            data: mockStats,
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

    return apiClient.get<OverdueStatistics>(`/overdue/statistics?${params}`);
  }

  async assignCustomerToUser(
    customerId: string,
    userId: string
  ): Promise<ApiResponse<void>> {
    if (import.meta.env.VITE_USE_MOCK_AUTH === 'true') {
      return new Promise((resolve) => {
        setTimeout(() => {
          const customer = MOCK_OVERDUE_CUSTOMERS.find(c => c.id === customerId);
          if (customer) {
            customer.assignedCollector = userId;
          }
          
          resolve({
            success: true,
            data: undefined,
            message: 'Customer assigned successfully',
            timestamp: new Date(),
          });
        }, 300);
      });
    }

    return apiClient.post<void>(`/overdue/customers/${customerId}/assign`, {
      userId,
    });
  }
}

// Export singleton instance
export const overdueFollowService = new OverdueFollowService();
