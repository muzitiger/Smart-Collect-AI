import React from 'react';
import { Result, Button } from 'antd';
import { useNavigate } from 'react-router-dom';
import { useAuthStore } from '../../store/authStore';
import { Permission } from '../../types/user';

interface WithPermissionOptions {
  requiredPermissions: Permission[];
  fallback?: React.ComponentType;
  redirectTo?: string;
}

export function withPermission<P extends object>(
  WrappedComponent: React.ComponentType<P>,
  options: WithPermissionOptions
) {
  const { requiredPermissions, fallback: Fallback, redirectTo } = options;

  return function PermissionWrapper(props: P) {
    const { user } = useAuthStore();
    const navigate = useNavigate();

    if (!user) {
      return null; // This should be handled by ProtectedRoute
    }

    const hasPermission = requiredPermissions.every(permission =>
      user.permissions.includes(permission)
    );

    if (!hasPermission) {
      if (Fallback) {
        return <Fallback />;
      }

      return (
        <Result
          status="403"
          title="403"
          subTitle="抱歉，您没有访问此页面的权限。"
          extra={
            <Button 
              type="primary" 
              onClick={() => navigate(redirectTo || '/dashboard')}
            >
              返回首页
            </Button>
          }
        />
      );
    }

    return <WrappedComponent {...props} />;
  };
}

// Convenience function for checking permissions in components
export function usePermissions() {
  const { user } = useAuthStore();

  const hasPermission = (permission: Permission): boolean => {
    return user?.permissions.includes(permission) ?? false;
  };

  const hasAnyPermission = (permissions: Permission[]): boolean => {
    return permissions.some(permission => hasPermission(permission));
  };

  const hasAllPermissions = (permissions: Permission[]): boolean => {
    return permissions.every(permission => hasPermission(permission));
  };

  return {
    hasPermission,
    hasAnyPermission,
    hasAllPermissions,
    userPermissions: user?.permissions ?? [],
  };
}