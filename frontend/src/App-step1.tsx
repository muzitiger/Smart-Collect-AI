import React from 'react';
import { BrowserRouter as Router } from 'react-router-dom';
import { ConfigProvider } from 'antd';
import zhCN from 'antd/locale/zh_CN';
import { ErrorBoundary } from './components/ErrorBoundary';
import { AuthProvider } from './components/auth';

// Step 1: Test with AuthProvider only
const TestComponent: React.FC = () => {
    return (
        <div style={{ padding: 20 }}>
            <h1>Step 1: AuthProvider 测试</h1>
            <p>如果你能看到这个页面，说明AuthProvider工作正常。</p>
        </div>
    );
};

function App() {
    console.log('App Step 1 rendering...');

    return (
        <ErrorBoundary>
            <ConfigProvider locale={zhCN}>
                <Router>
                    <AuthProvider>
                        <TestComponent />
                    </AuthProvider>
                </Router>
            </ConfigProvider>
        </ErrorBoundary>
    );
}

export default App;