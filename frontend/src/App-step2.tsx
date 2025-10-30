import React from 'react';
import { BrowserRouter as Router, Routes, Route, Navigate } from 'react-router-dom';
import { ConfigProvider } from 'antd';
import zhCN from 'antd/locale/zh_CN';
import { ErrorBoundary } from './components/ErrorBoundary';
import { AuthProvider } from './components/auth';
import { LoginForm } from './components/auth/LoginForm';

// Step 2: Test with basic routing
const TestDashboard: React.FC = () => {
  return (
    <div style={{ padding: 20 }}>
      <h1>Step 2: 基础路由测试</h1>
      <p>如果你能看到这个页面，说明基础路由工作正常。</p>
      <p>当前路径: {window.location.pathname}</p>
    </div>
  );
};

function App() {
  console.log('App Step 2 rendering...');
  
  return (
    <ErrorBoundary>
      <ConfigProvider locale={zhCN}>
        <Router>
          <AuthProvider>
            <Routes>
              <Route path="/login" element={<LoginForm />} />
              <Route path="/test" element={<TestDashboard />} />
              <Route path="*" element={<Navigate to="/test" replace />} />
            </Routes>
          </AuthProvider>
        </Router>
      </ConfigProvider>
    </ErrorBoundary>
  );
}

export default App;