import React from 'react';
import { BrowserRouter as Router, Routes, Route } from 'react-router-dom';
import { ConfigProvider } from 'antd';
import zhCN from 'antd/locale/zh_CN';

// Simple test component
const TestPage: React.FC = () => {
  return (
    <div style={{ padding: 20 }}>
      <h1>测试页面</h1>
      <p>如果你能看到这个页面，说明基本配置是正确的。</p>
    </div>
  );
};

function SimpleApp() {
  return (
    <ConfigProvider locale={zhCN}>
      <Router>
        <Routes>
          <Route path="*" element={<TestPage />} />
        </Routes>
      </Router>
    </ConfigProvider>
  );
}

export default SimpleApp;