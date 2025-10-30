// Overdue customer and follow-up related types

import { Customer } from './customer';

export enum WarningLevel {
  LOW = 'LOW',
  MEDIUM = 'MEDIUM',
  HIGH = 'HIGH',
  CRITICAL = 'CRITICAL',
}

export enum FollowUpMethod {
  PHONE = 'PHONE',
  EMAIL = 'EMAIL',
  SMS = 'SMS',
  WECHAT = 'WECHAT',
  VISIT = 'VISIT',
  LETTER = 'LETTER',
}

export enum FollowUpStatus {
  PENDING = 'PENDING',
  COMPLETED = 'COMPLETED',
  FAILED = 'FAILED',
  SCHEDULED = 'SCHEDULED',
}

export interface OverdueCustomer {
  customer: Customer;
  overdueAmount: number;
  overdueDays: number;
  lastFollowUp?: Date;
  nextFollowUp?: Date;
  followUpRecords: FollowUpRecord[];
  warningLevel: WarningLevel;
  assignedTo?: string;
  priority: number;
  isUrgent: boolean;
}

export interface FollowUpRecord {
  id: string;
  customerId: string;
  userId: string;
  userName: string;
  method: FollowUpMethod;
  content: string;
  customerFeedback?: string;
  result: string;
  nextFollowUp?: Date;
  status: FollowUpStatus;
  createdAt: Date;
  updatedAt: Date;
}

export interface FollowUpRequest {
  customerId: string;
  method: FollowUpMethod;
  content: string;
  customerFeedback?: string;
  result: string;
  nextFollowUp?: Date;
  attachments?: string[];
}

export interface OverdueStatistics {
  totalOverdueCustomers: number;
  totalOverdueAmount: number;
  averageOverdueDays: number;
  urgentFollowUps: number;
  followUpSuccessRate: number;
  recoveryRate: number;
}
