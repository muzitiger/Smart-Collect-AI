import { useEffect, useRef } from 'react';
import { useAuthStore } from '../store/authStore';

const TOKEN_REFRESH_INTERVAL = 15 * 60 * 1000; // 15 minutes

export const useTokenRefresh = () => {
  const { isAuthenticated, refreshToken, logout } = useAuthStore();
  const intervalRef = useRef<NodeJS.Timeout | null>(null);

  useEffect(() => {
    if (!isAuthenticated) {
      // Clear interval if user is not authenticated
      if (intervalRef.current) {
        clearInterval(intervalRef.current);
        intervalRef.current = null;
      }
      return;
    }

    // Set up token refresh interval
    intervalRef.current = setInterval(async () => {
      try {
        await refreshToken();
      } catch (error) {
        console.error('Token refresh failed:', error);
        // If refresh fails, logout the user
        await logout();
      }
    }, TOKEN_REFRESH_INTERVAL);

    // Cleanup on unmount
    return () => {
      if (intervalRef.current) {
        clearInterval(intervalRef.current);
      }
    };
  }, [isAuthenticated, refreshToken, logout]);

  // Handle visibility change to refresh token when user returns
  useEffect(() => {
    const handleVisibilityChange = async () => {
      if (document.visibilityState === 'visible' && isAuthenticated) {
        try {
          await refreshToken();
        } catch (error) {
          console.error('Token refresh on visibility change failed:', error);
          await logout();
        }
      }
    };

    document.addEventListener('visibilitychange', handleVisibilityChange);
    
    return () => {
      document.removeEventListener('visibilitychange', handleVisibilityChange);
    };
  }, [isAuthenticated, refreshToken, logout]);
};