import React, { Suspense } from 'react';
import { Routes, Route, Navigate } from 'react-router-dom';
import { Spin } from 'antd';
import { ProtectedRoute } from '../components/auth/ProtectedRoute';
import { LoginForm } from '../components/auth/LoginForm';
import { Permission } from '../types/user';

// Lazy load components for code splitting
const Dashboard = React.lazy(() => import('../pages/Dashboard'));
const CustomerCredit = React.lazy(() => import('../pages/CustomerCredit'));
const OverdueFollow = React.lazy(() => import('../pages/OverdueFollow'));
const SystemMonitor = React.lazy(() => import('../pages/SystemMonitor'));
const ReportAnalysis = React.lazy(() => import('../pages/ReportAnalysis'));
const Layout = React.lazy(() => import('../components/layout/Layout'));

// Loading component for suspense
const PageLoading: React.FC = () => (
  <div style={{ 
    display: 'flex', 
    justifyContent: 'center', 
    alignItems: 'center', 
    height: '100vh' 
  }}>
    <Spin size="large" tip="加载中..." />
  </div>
);

// Route configuration
export const AppRouter: React.FC = () => {
  return (
    <Suspense fallback={<PageLoading />}>
      <Routes>
        {/* Public routes */}
        <Route path="/login" element={<LoginForm />} />
        
        {/* Protected routes */}
        <Route
          path="/"
          element={
            <ProtectedRoute>
              <Layout />
            </ProtectedRoute>
          }
        >
          {/* Dashboard - accessible to all authenticated users */}
          <Route 
            index 
            element={<Navigate to="/dashboard" replace />} 
          />
          <Route
            path="dashboard"
            element={
              <ProtectedRoute requiredPermissions={[Permission.VIEW_DASHBOARD]}>
                <Dashboard />
              </ProtectedRoute>
            }
          />

          {/* Customer Credit Management */}
          <Route
            path="customer-credit"
            element={
              <ProtectedRoute requiredPermissions={[Permission.MANAGE_CUSTOMERS]}>
                <CustomerCredit />
              </ProtectedRoute>
            }
          />

          {/* Overdue Customer Follow-up */}
          <Route
            path="overdue-follow"
            element={
              <ProtectedRoute requiredPermissions={[Permission.FOLLOW_UP_CUSTOMERS]}>
                <OverdueFollow />
              </ProtectedRoute>
            }
          />

          {/* System Monitoring */}
          <Route
            path="system-monitor"
            element={
              <ProtectedRoute requiredPermissions={[Permission.MANAGE_SYSTEM]}>
                <SystemMonitor />
              </ProtectedRoute>
            }
          />

          {/* Report Analysis */}
          <Route
            path="reports"
            element={
              <ProtectedRoute requiredPermissions={[Permission.VIEW_REPORTS]}>
                <ReportAnalysis />
              </ProtectedRoute>
            }
          />
        </Route>

        {/* Catch all route */}
        <Route path="*" element={<Navigate to="/dashboard" replace />} />
      </Routes>
    </Suspense>
  );
};