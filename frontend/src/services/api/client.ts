// API client configuration and instances

import { ApiClient, ApiClientConfig } from './base';
import { LocalTokenStorage } from './tokenStorage';

// API client configuration
const API_CONFIG: ApiClientConfig = {
  baseURL: import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api',
  timeout: 30000, // 30 seconds
  retries: 3,
  retryDelay: 1000, // 1 second
  tokenStorage: new LocalTokenStorage(),
};

// Create singleton API client instance
export const apiClient = new ApiClient(API_CONFIG);

// Export for testing or custom configurations
export { ApiClient, API_CONFIG };
