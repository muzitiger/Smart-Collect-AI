// API interface definitions

import { User, LoginCredentials, AuthResponse, TokenResponse } from './user';
import { Customer, CustomerQueryParams } from './customer';
import {
  CreditDetail,
  CreditAdjustment,
  CreditAdjustmentRequest,
  CreditHistory,
} from './credit';
import {
  OverdueCustomer,
  FollowUpRecord,
  FollowUpRequest,
  OverdueStatistics,
} from './overdue';
import {
  ServiceStatus,
  SystemMetrics,
  LogEntry,
  SystemAlert,
  HealthCheckResult,
} from './system';
import {
  ReportTemplate,
  ReportConfig,
  ReportData,
  ReportSchedule,
  ExportFormat,
} from './report';
import {
  OperationLog,
  OperationLogRequest,
  OperationLogQueryParams,
} from './operationLog';
import { TimeRange, PageResponse, ApiResponse } from './common';

// Dashboard API interfaces
export interface DashboardMetrics {
  totalReceivables: number;
  overdueAmount: number;
  collectionSuccessRate: number;
  riskCustomerCount: number;
  trends: {
    receivablesTrend: TrendData[];
    collectionTrend: TrendData[];
    riskTrend: TrendData[];
  };
  lastUpdated: Date;
}

export interface TrendData {
  date: Date;
  value: number;
  label?: string;
}

export interface DashboardAPI {
  getMetrics(timeRange: TimeRange): Promise<ApiResponse<DashboardMetrics>>;
  subscribeToUpdates(): EventSource;
}

// Authentication API interfaces
export interface AuthAPI {
  login(credentials: LoginCredentials): Promise<ApiResponse<AuthResponse>>;
  logout(): Promise<ApiResponse<void>>;
  refreshToken(): Promise<ApiResponse<TokenResponse>>;
  getCurrentUser(): Promise<ApiResponse<User>>;
  validateToken(token: string): Promise<ApiResponse<boolean>>;
}

// Customer Credit API interfaces
export interface CustomerCreditAPI {
  getCustomers(
    params: CustomerQueryParams
  ): Promise<ApiResponse<PageResponse<Customer>>>;
  getCustomerById(customerId: string): Promise<ApiResponse<Customer>>;
  getCreditDetail(customerId: string): Promise<ApiResponse<CreditDetail>>;
  adjustCreditLevel(
    customerId: string,
    adjustment: CreditAdjustmentRequest
  ): Promise<ApiResponse<void>>;
  getCreditHistory(customerId: string): Promise<ApiResponse<CreditHistory[]>>;
  getAdjustmentHistory(
    customerId: string
  ): Promise<ApiResponse<CreditAdjustment[]>>;
  approveCreditAdjustment(adjustmentId: string): Promise<ApiResponse<void>>;
  rejectCreditAdjustment(
    adjustmentId: string,
    reason: string
  ): Promise<ApiResponse<void>>;
}

// Overdue Follow-up API interfaces
export interface OverdueFollowAPI {
  getOverdueCustomers(userId?: string): Promise<ApiResponse<OverdueCustomer[]>>;
  getOverdueCustomerById(
    customerId: string
  ): Promise<ApiResponse<OverdueCustomer>>;
  submitFollowUp(followUp: FollowUpRequest): Promise<ApiResponse<void>>;
  getFollowUpHistory(
    customerId: string
  ): Promise<ApiResponse<FollowUpRecord[]>>;
  updateFollowUpStatus(
    recordId: string,
    status: string
  ): Promise<ApiResponse<void>>;
  getOverdueStatistics(
    timeRange: TimeRange
  ): Promise<ApiResponse<OverdueStatistics>>;
  assignCustomerToUser(
    customerId: string,
    userId: string
  ): Promise<ApiResponse<void>>;
}

// System Monitor API interfaces
export interface SystemMonitorAPI {
  getServiceStatus(): Promise<ApiResponse<ServiceStatus[]>>;
  getServiceById(serviceName: string): Promise<ApiResponse<ServiceStatus>>;
  getSystemMetrics(): Promise<ApiResponse<SystemMetrics>>;
  getServiceLogs(
    serviceName: string,
    limit?: number
  ): Promise<ApiResponse<LogEntry[]>>;
  getSystemAlerts(resolved?: boolean): Promise<ApiResponse<SystemAlert[]>>;
  resolveAlert(alertId: string): Promise<ApiResponse<void>>;
  getHealthCheck(serviceName: string): Promise<ApiResponse<HealthCheckResult>>;
  subscribeToAlerts(): WebSocket;
}

// Report API interfaces
export interface ReportAPI {
  getReportTemplates(): Promise<ApiResponse<ReportTemplate[]>>;
  getReportTemplate(templateId: string): Promise<ApiResponse<ReportTemplate>>;
  generateReport(config: ReportConfig): Promise<ApiResponse<ReportData>>;
  getReportData(reportId: string): Promise<ApiResponse<ReportData>>;
  exportReport(reportId: string, format: ExportFormat): Promise<Blob>;
  scheduleReport(schedule: ReportSchedule): Promise<ApiResponse<void>>;
  getScheduledReports(): Promise<ApiResponse<ReportSchedule[]>>;
  updateReportSchedule(
    scheduleId: string,
    schedule: Partial<ReportSchedule>
  ): Promise<ApiResponse<void>>;
  deleteReportSchedule(scheduleId: string): Promise<ApiResponse<void>>;
  getReportHistory(limit?: number): Promise<ApiResponse<ReportData[]>>;
}

// Operation Log API interfaces
export interface OperationLogAPI {
  getOperationLogs(
    params: OperationLogQueryParams
  ): Promise<ApiResponse<PageResponse<OperationLog>>>;
  createOperationLog(
    logRequest: OperationLogRequest
  ): Promise<ApiResponse<OperationLog>>;
  getOperationLogById(logId: string): Promise<ApiResponse<OperationLog>>;
}
