import React, { useEffect } from 'react';
import { useTokenRefresh } from '../../hooks/useTokenRefresh';
import { useAuthStore } from '../../store/authStore';

interface AuthProviderProps {
  children: React.ReactNode;
}

export const AuthProvider: React.FC<AuthProviderProps> = ({ children }) => {
  const { getCurrentUser, isAuthenticated } = useAuthStore();
  
  // Initialize token refresh mechanism
  useTokenRefresh();

  useEffect(() => {
    // Try to get current user on app initialization if we think we're authenticated
    if (isAuthenticated) {
      getCurrentUser().catch(() => {
        // If getCurrentUser fails, the store will handle logout
      });
    }
  }, []);

  return <>{children}</>;
};