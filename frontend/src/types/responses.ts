// API response data types

import { Customer } from './customer';
import { OverdueCustomer } from './overdue';
import { ServiceStatus, SystemMetrics } from './system';

// Dashboard response types
export interface DashboardResponse {
  metrics: {
    totalReceivables: number;
    overdueAmount: number;
    collectionSuccessRate: number;
    riskCustomerCount: number;
  };
  trends: {
    receivablesTrend: Array<{ date: string; value: number }>;
    collectionTrend: Array<{ date: string; value: number }>;
    riskTrend: Array<{ date: string; value: number }>;
  };
  lastUpdated: string;
}

// Customer list response
export interface CustomerListResponse {
  customers: Customer[];
  total: number;
  page: number;
  pageSize: number;
}

// Overdue customers response
export interface OverdueCustomersResponse {
  customers: OverdueCustomer[];
  statistics: {
    totalCount: number;
    totalAmount: number;
    averageDays: number;
    urgentCount: number;
  };
}

// System status response
export interface SystemStatusResponse {
  services: ServiceStatus[];
  systemMetrics: SystemMetrics;
  overallHealth: 'HEALTHY' | 'DEGRADED' | 'UNHEALTHY';
  lastCheck: string;
}

// Collection task response
export interface CollectionTaskResponse {
  id: string;
  customerId: string;
  customerName: string;
  taskType: string;
  priority: number;
  status: string;
  assignedTo: string;
  dueDate: string;
  createdAt: string;
  updatedAt: string;
}

// Notification response
export interface NotificationResponse {
  id: string;
  type: string;
  title: string;
  message: string;
  level: 'INFO' | 'WARNING' | 'ERROR' | 'SUCCESS';
  read: boolean;
  createdAt: string;
  data?: Record<string, any>;
}
