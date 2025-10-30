// Base API client with authentication, error handling, and interceptors

import { ApiResponse } from '../../types/common';

export interface RequestConfig extends RequestInit {
  timeout?: number;
  retries?: number;
  retryDelay?: number;
}

export interface ApiClientConfig {
  baseURL: string;
  timeout: number;
  retries: number;
  retryDelay: number;
  tokenStorage: TokenStorage;
}

export interface TokenStorage {
  getAccessToken(): string | null;
  getRefreshToken(): string | null;
  setTokens(accessToken: string, refreshToken: string): void;
  clearTokens(): void;
}

export class ApiError extends Error {
  constructor(
    public code: string,
    message: string,
    public status?: number,
    public details?: any
  ) {
    super(message);
    this.name = 'ApiError';
  }
}

export class ApiClient {
  private config: ApiClientConfig;
  private refreshPromise: Promise<void> | null = null;

  constructor(config: ApiClientConfig) {
    this.config = config;
  }

  async request<T>(
    endpoint: string,
    config: RequestConfig = {}
  ): Promise<ApiResponse<T>> {
    const url = `${this.config.baseURL}${endpoint}`;
    const requestConfig = this.buildRequestConfig(config);

    try {
      const response = await this.executeRequest(url, requestConfig);
      return await this.handleResponse<T>(response);
    } catch (error) {
      throw this.handleError(error);
    }
  }

  async get<T>(endpoint: string, config?: RequestConfig): Promise<ApiResponse<T>> {
    return this.request<T>(endpoint, { ...config, method: 'GET' });
  }

  async post<T>(
    endpoint: string,
    data?: any,
    config?: RequestConfig
  ): Promise<ApiResponse<T>> {
    return this.request<T>(endpoint, {
      ...config,
      method: 'POST',
      body: data ? JSON.stringify(data) : undefined,
    });
  }

  async put<T>(
    endpoint: string,
    data?: any,
    config?: RequestConfig
  ): Promise<ApiResponse<T>> {
    return this.request<T>(endpoint, {
      ...config,
      method: 'PUT',
      body: data ? JSON.stringify(data) : undefined,
    });
  }

  async delete<T>(endpoint: string, config?: RequestConfig): Promise<ApiResponse<T>> {
    return this.request<T>(endpoint, { ...config, method: 'DELETE' });
  }

  async patch<T>(
    endpoint: string,
    data?: any,
    config?: RequestConfig
  ): Promise<ApiResponse<T>> {
    return this.request<T>(endpoint, {
      ...config,
      method: 'PATCH',
      body: data ? JSON.stringify(data) : undefined,
    });
  }

  private buildRequestConfig(config: RequestConfig): RequestInit {
    const headers = new Headers({
      'Content-Type': 'application/json',
      ...((config.headers as Record<string, string>) || {}),
    });

    // Add authorization header if token exists
    const accessToken = this.config.tokenStorage.getAccessToken();
    if (accessToken) {
      headers.set('Authorization', `Bearer ${accessToken}`);
    }

    return {
      ...config,
      headers,
      signal: this.createAbortSignal(config.timeout || this.config.timeout),
    };
  }

  private createAbortSignal(timeout: number): AbortSignal {
    const controller = new AbortController();
    setTimeout(() => controller.abort(), timeout);
    return controller.signal;
  }

  private async executeRequest(
    url: string,
    config: RequestInit,
    retryCount = 0
  ): Promise<Response> {
    try {
      const response = await fetch(url, config);

      // Handle 401 Unauthorized - attempt token refresh
      if (response.status === 401 && retryCount === 0) {
        await this.refreshTokenIfNeeded();
        // Retry with new token
        const newConfig = this.buildRequestConfig(config as RequestConfig);
        return this.executeRequest(url, newConfig, retryCount + 1);
      }

      return response;
    } catch (error) {
      const maxRetries = (config as RequestConfig).retries || this.config.retries;
      
      if (retryCount < maxRetries && this.isRetryableError(error)) {
        const delay = (config as RequestConfig).retryDelay || this.config.retryDelay;
        await this.delay(delay * Math.pow(2, retryCount)); // Exponential backoff
        return this.executeRequest(url, config, retryCount + 1);
      }

      throw error;
    }
  }

  private async handleResponse<T>(response: Response): Promise<ApiResponse<T>> {
    const contentType = response.headers.get('content-type');
    
    if (!response.ok) {
      let errorData: any = {};
      
      if (contentType?.includes('application/json')) {
        try {
          errorData = await response.json();
        } catch {
          // Ignore JSON parsing errors
        }
      }

      throw new ApiError(
        errorData.code || `HTTP_${response.status}`,
        errorData.message || response.statusText,
        response.status,
        errorData.details
      );
    }

    if (contentType?.includes('application/json')) {
      return await response.json();
    }

    // For non-JSON responses, wrap in ApiResponse format
    return {
      success: true,
      data: (await response.text()) as unknown as T,
    };
  }

  private handleError(error: any): ApiError {
    if (error instanceof ApiError) {
      return error;
    }

    if (error.name === 'AbortError') {
      return new ApiError('TIMEOUT', 'Request timeout');
    }

    if (error instanceof TypeError && error.message.includes('fetch')) {
      return new ApiError('NETWORK_ERROR', 'Network connection failed');
    }

    return new ApiError(
      'UNKNOWN_ERROR',
      error.message || 'An unknown error occurred',
      undefined,
      error
    );
  }

  private async refreshTokenIfNeeded(): Promise<void> {
    // Prevent multiple simultaneous refresh attempts
    if (this.refreshPromise) {
      return this.refreshPromise;
    }

    this.refreshPromise = this.performTokenRefresh();
    
    try {
      await this.refreshPromise;
    } finally {
      this.refreshPromise = null;
    }
  }

  private async performTokenRefresh(): Promise<void> {
    const refreshToken = this.config.tokenStorage.getRefreshToken();
    
    if (!refreshToken) {
      this.config.tokenStorage.clearTokens();
      throw new ApiError('NO_REFRESH_TOKEN', 'No refresh token available');
    }

    try {
      const response = await fetch(`${this.config.baseURL}/auth/refresh`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify({ refreshToken }),
      });

      if (!response.ok) {
        throw new Error('Token refresh failed');
      }

      const data = await response.json();
      this.config.tokenStorage.setTokens(data.data.accessToken, data.data.refreshToken);
    } catch (error) {
      this.config.tokenStorage.clearTokens();
      throw new ApiError('TOKEN_REFRESH_FAILED', 'Failed to refresh authentication token');
    }
  }

  private isRetryableError(error: any): boolean {
    // Retry on network errors, timeouts, and 5xx server errors
    return (
      error.name === 'AbortError' ||
      (error instanceof TypeError && error.message.includes('fetch')) ||
      (error instanceof ApiError && error.status !== undefined && error.status >= 500)
    );
  }

  private delay(ms: number): Promise<void> {
    return new Promise(resolve => setTimeout(resolve, ms));
  }

  // Utility method to create EventSource for real-time updates
  createEventSource(endpoint: string): EventSource {
    const url = `${this.config.baseURL}${endpoint}`;
    const accessToken = this.config.tokenStorage.getAccessToken();
    
    // EventSource doesn't support custom headers, so we pass token as query param
    const urlWithToken = accessToken 
      ? `${url}${url.includes('?') ? '&' : '?'}token=${accessToken}`
      : url;
    
    return new EventSource(urlWithToken);
  }

  // Utility method to create WebSocket connection
  createWebSocket(endpoint: string): WebSocket {
    const protocol = this.config.baseURL.startsWith('https') ? 'wss' : 'ws';
    const baseWsURL = this.config.baseURL.replace(/^https?/, protocol);
    const url = `${baseWsURL}${endpoint}`;
    
    const accessToken = this.config.tokenStorage.getAccessToken();
    const urlWithToken = accessToken 
      ? `${url}${url.includes('?') ? '&' : '?'}token=${accessToken}`
      : url;
    
    return new WebSocket(urlWithToken);
  }
}