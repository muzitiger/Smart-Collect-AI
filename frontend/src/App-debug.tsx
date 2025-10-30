import React from 'react';
import { BrowserRouter as Router } from 'react-router-dom';
import { ConfigProvider } from 'antd';
import zhCN from 'antd/locale/zh_CN';
import { ErrorBoundary } from './components/ErrorBoundary';

// Debug component to test basic functionality
const DebugApp: React.FC = () => {
  console.log('DebugApp rendering...');
  
  return (
    <div style={{ padding: 20 }}>
      <h1>调试页面</h1>
      <p>如果你能看到这个页面，说明基本的React渲染是正常的。</p>
      <p>当前时间: {new Date().toLocaleString()}</p>
      <p>环境变量:</p>
      <ul>
        <li>VITE_USE_MOCK_AUTH: {import.meta.env.VITE_USE_MOCK_AUTH}</li>
        <li>VITE_API_BASE_URL: {import.meta.env.VITE_API_BASE_URL}</li>
        <li>DEV: {import.meta.env.DEV ? 'true' : 'false'}</li>
      </ul>
    </div>
  );
};

function App() {
  console.log('App component rendering...');
  
  return (
    <ErrorBoundary>
      <ConfigProvider locale={zhCN}>
        <Router>
          <DebugApp />
        </Router>
      </ConfigProvider>
    </ErrorBoundary>
  );
}

export default App;