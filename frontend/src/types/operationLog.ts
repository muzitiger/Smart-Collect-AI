// Operation log related types

export interface OperationLog {
  id: string;
  userId: string;
  userName: string;
  operation: OperationType;
  targetType: string;
  targetId: string;
  targetName: string;
  description: string;
  details: Record<string, any>;
  ipAddress: string;
  userAgent: string;
  timestamp: Date;
  status: OperationStatus;
  errorMessage?: string;
}

export enum OperationType {
  CREATE = 'CREATE',
  UPDATE = 'UPDATE',
  DELETE = 'DELETE',
  VIEW = 'VIEW',
  EXPORT = 'EXPORT',
  APPROVE = 'APPROVE',
  REJECT = 'REJECT',
  CREDIT_ADJUST = 'CREDIT_ADJUST',
  FOLLOW_UP = 'FOLLOW_UP',
}

export enum OperationStatus {
  SUCCESS = 'SUCCESS',
  FAILED = 'FAILED',
  PENDING = 'PENDING',
}

export interface OperationLogRequest {
  operation: OperationType;
  targetType: string;
  targetId: string;
  targetName: string;
  description: string;
  details?: Record<string, any>;
}

export interface OperationLogQueryParams {
  userId?: string;
  operation?: OperationType;
  targetType?: string;
  targetId?: string;
  startDate?: Date;
  endDate?: Date;
  status?: OperationStatus;
  page: number;
  pageSize: number;
}