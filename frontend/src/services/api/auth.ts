// Authentication API service implementation

import { apiClient } from './client';
import { mockAuthService } from './mockAuth';
import { AuthAPI } from '../../types/api';
import {
  LoginCredentials,
  AuthResponse,
  TokenResponse,
  User,
} from '../../types/user';
import { ApiResponse } from '../../types/common';

export class AuthService implements AuthAPI {
  async login(
    credentials: LoginCredentials
  ): Promise<ApiResponse<AuthResponse>> {
    const response = await apiClient.post<AuthResponse>(
      '/auth/login',
      credentials
    );

    // Store tokens after successful login
    if (response.success && response.data) {
      apiClient['config'].tokenStorage.setTokens(
        response.data.accessToken,
        response.data.refreshToken
      );
    }

    return response;
  }

  async logout(): Promise<ApiResponse<void>> {
    try {
      const response = await apiClient.post<void>('/auth/logout');
      return response;
    } finally {
      // Always clear tokens on logout, even if API call fails
      apiClient['config'].tokenStorage.clearTokens();
    }
  }

  async refreshToken(): Promise<ApiResponse<TokenResponse>> {
    const refreshToken = apiClient['config'].tokenStorage.getRefreshToken();

    if (!refreshToken) {
      throw new Error('No refresh token available');
    }

    const response = await apiClient.post<TokenResponse>('/auth/refresh', {
      refreshToken,
    });

    // Update stored tokens
    if (response.success && response.data) {
      apiClient['config'].tokenStorage.setTokens(
        response.data.accessToken,
        response.data.refreshToken
      );
    }

    return response;
  }

  async getCurrentUser(): Promise<ApiResponse<User>> {
    return apiClient.get<User>('/auth/me');
  }

  async validateToken(token: string): Promise<ApiResponse<boolean>> {
    return apiClient.post<boolean>('/auth/validate', { token });
  }
}

// Export singleton instance - use mock service in development when backend is not available
const useMockAuth = import.meta.env.VITE_USE_MOCK_AUTH === 'true';
export const authService: AuthAPI = useMockAuth ? mockAuthService : new AuthService();
