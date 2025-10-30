// User related types

export enum UserRole {
  ADMIN = 'ADMIN',
  FINANCE_SPECIALIST = 'FINANCE_SPECIALIST',
  SALES_REPRESENTATIVE = 'SALES_REPRESENTATIVE',
  LEGAL_STAFF = 'LEGAL_STAFF',
  SYSTEM_ADMIN = 'SYSTEM_ADMIN',
}

export enum Permission {
  VIEW_DASHBOARD = 'VIEW_DASHBOARD',
  MANAGE_CUSTOMERS = 'MANAGE_CUSTOMERS',
  ADJUST_CREDIT = 'ADJUST_CREDIT',
  VIEW_REPORTS = 'VIEW_REPORTS',
  MANAGE_SYSTEM = 'MANAGE_SYSTEM',
  FOLLOW_UP_CUSTOMERS = 'FOLLOW_UP_CUSTOMERS',
  EXPORT_DATA = 'EXPORT_DATA',
}

export interface User {
  id: string;
  username: string;
  email: string;
  fullName: string;
  role: UserRole;
  permissions: Permission[];
  department: string;
  avatar?: string;
  isActive: boolean;
  lastLogin?: Date;
  createdAt: Date;
  updatedAt: Date;
}

export interface LoginCredentials {
  username: string;
  password: string;
  rememberMe?: boolean;
}

export interface AuthResponse {
  user: User;
  accessToken: string;
  refreshToken: string;
  expiresIn: number;
}

export interface TokenResponse {
  accessToken: string;
  refreshToken: string;
  expiresIn: number;
}
