// Mock authentication service for development

import { AuthAPI } from '../../types/api';
import {
  LoginCredentials,
  AuthResponse,
  TokenResponse,
  User,
  UserRole,
  Permission,
} from '../../types/user';
import { ApiResponse } from '../../types/common';

// Mock users database
const MOCK_USERS: User[] = [
  {
    id: '1',
    username: 'admin',
    email: 'admin@example.com',
    fullName: '系统管理员',
    role: UserRole.ADMIN,
    department: '信息技术部',
    isActive: true,
    lastLogin: new Date('2024-01-15T10:30:00Z'),
    createdAt: new Date('2024-01-01T00:00:00Z'),
    updatedAt: new Date('2024-01-15T10:30:00Z'),
    permissions: [
      Permission.VIEW_DASHBOARD,
      Permission.MANAGE_CUSTOMERS,
      Permission.ADJUST_CREDIT,
      Permission.VIEW_REPORTS,
      Permission.MANAGE_SYSTEM,
      Permission.FOLLOW_UP_CUSTOMERS,
      Permission.EXPORT_DATA,
    ],
  },
  {
    id: '2',
    username: 'finance',
    email: 'finance@example.com',
    fullName: '财务经理',
    role: UserRole.FINANCE_SPECIALIST,
    department: '财务部',
    isActive: true,
    lastLogin: new Date('2024-01-15T09:15:00Z'),
    createdAt: new Date('2024-01-01T00:00:00Z'),
    updatedAt: new Date('2024-01-15T09:15:00Z'),
    permissions: [
      Permission.VIEW_DASHBOARD,
      Permission.MANAGE_CUSTOMERS,
      Permission.ADJUST_CREDIT,
      Permission.VIEW_REPORTS,
    ],
  },
  {
    id: '3',
    username: 'sales',
    email: 'sales@example.com',
    fullName: '销售代表',
    role: UserRole.SALES_REPRESENTATIVE,
    department: '销售部',
    isActive: true,
    lastLogin: new Date('2024-01-15T08:45:00Z'),
    createdAt: new Date('2024-01-01T00:00:00Z'),
    updatedAt: new Date('2024-01-15T08:45:00Z'),
    permissions: [
      Permission.VIEW_DASHBOARD,
      Permission.MANAGE_CUSTOMERS,
      Permission.FOLLOW_UP_CUSTOMERS,
    ],
  },
  {
    id: '4',
    username: 'collector',
    email: 'collector@example.com',
    fullName: '催收专员',
    role: UserRole.LEGAL_STAFF,
    department: '催收部',
    isActive: true,
    lastLogin: new Date('2024-01-15T07:30:00Z'),
    createdAt: new Date('2024-01-01T00:00:00Z'),
    updatedAt: new Date('2024-01-15T07:30:00Z'),
    permissions: [
      Permission.VIEW_DASHBOARD,
      Permission.FOLLOW_UP_CUSTOMERS,
    ],
  },
];

// Mock token storage
let currentUser: User | null = null;
let refreshToken: string | null = null;

// Helper function to generate mock JWT tokens
function generateMockToken(user: User, type: 'access' | 'refresh'): string {
  const payload = {
    userId: user.id,
    username: user.username,
    role: user.role,
    type,
    exp: Date.now() + (type === 'access' ? 3600000 : 86400000), // 1h for access, 24h for refresh
  };
  
  // In a real app, this would be a proper JWT
  return btoa(JSON.stringify(payload));
}

// Helper function to create API response
function createResponse<T>(data: T, success = true): ApiResponse<T> {
  return {
    success,
    data,
    message: success ? 'Success' : 'Error',
  };
}

// Helper function to simulate API delay
function delay(ms: number = 500): Promise<void> {
  return new Promise(resolve => setTimeout(resolve, ms));
}

export class MockAuthService implements AuthAPI {
  async login(credentials: LoginCredentials): Promise<ApiResponse<AuthResponse>> {
    await delay();

    // Find user by username
    const user = MOCK_USERS.find(u => u.username === credentials.username);
    
    if (!user) {
      return {
        success: false,
        data: null as any,
        message: '用户名不存在',
      };
    }

    // Simple password validation (in development, any password works for demo)
    if (credentials.password.length < 3) {
      return {
        success: false,
        data: null as any,
        message: '密码错误',
      };
    }

    // Generate tokens
    const newAccessToken = generateMockToken(user, 'access');
    const newRefreshToken = generateMockToken(user, 'refresh');

    // Update mock state
    currentUser = { ...user, lastLogin: new Date() };
    refreshToken = newRefreshToken;

    const authResponse: AuthResponse = {
      user: currentUser,
      accessToken: newAccessToken,
      refreshToken: newRefreshToken,
      expiresIn: 3600,
    };

    return createResponse(authResponse);
  }

  async logout(): Promise<ApiResponse<void>> {
    await delay(200);

    // Clear mock state
    currentUser = null;
    refreshToken = null;

    return createResponse(undefined);
  }

  async refreshToken(): Promise<ApiResponse<TokenResponse>> {
    await delay(300);

    if (!refreshToken || !currentUser) {
      return {
        success: false,
        data: null as any,
        message: '刷新令牌无效',
      };
    }

    // Generate new tokens
    const newAccessToken = generateMockToken(currentUser, 'access');
    const newRefreshToken = generateMockToken(currentUser, 'refresh');

    // Update mock state
    refreshToken = newRefreshToken;

    const tokenResponse: TokenResponse = {
      accessToken: newAccessToken,
      refreshToken: newRefreshToken,
      expiresIn: 3600,
    };

    return createResponse(tokenResponse);
  }

  async getCurrentUser(): Promise<ApiResponse<User>> {
    await delay(200);

    if (!currentUser) {
      return {
        success: false,
        data: null as any,
        message: '用户未登录',
      };
    }

    return createResponse(currentUser);
  }

  async validateToken(token: string): Promise<ApiResponse<boolean>> {
    await delay(100);

    try {
      const payload = JSON.parse(atob(token));
      const isValid = payload.exp > Date.now();
      return createResponse(isValid);
    } catch {
      return createResponse(false);
    }
  }
}

// Export singleton instance
export const mockAuthService = new MockAuthService();

// Export mock users for testing
export { MOCK_USERS };