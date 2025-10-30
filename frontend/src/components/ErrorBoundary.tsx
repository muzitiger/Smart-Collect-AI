import React from 'react';
import { Result, Button } from 'antd';

interface ErrorBoundaryState {
  hasError: boolean;
  error?: Error;
}

export class ErrorBoundary extends React.Component<
  React.PropsWithChildren<{}>,
  ErrorBoundaryState
> {
  constructor(props: React.PropsWithChildren<{}>) {
    super(props);
    this.state = { hasError: false };
  }

  static getDerivedStateFromError(error: Error): ErrorBoundaryState {
    return { hasError: true, error };
  }

  componentDidCatch(error: Error, errorInfo: React.ErrorInfo) {
    console.error('ErrorBoundary caught an error:', error, errorInfo);
  }

  render() {
    if (this.state.hasError) {
      return (
        <Result
          status="500"
          title="应用程序错误"
          subTitle="抱歉，应用程序遇到了一个错误。"
          extra={
            <div>
              <Button 
                type="primary" 
                onClick={() => window.location.reload()}
              >
                刷新页面
              </Button>
              <div style={{ marginTop: 16, textAlign: 'left' }}>
                <details>
                  <summary>错误详情</summary>
                  <pre style={{ 
                    background: '#f5f5f5', 
                    padding: 16, 
                    marginTop: 8,
                    fontSize: 12,
                    overflow: 'auto'
                  }}>
                    {this.state.error?.stack || this.state.error?.message}
                  </pre>
                </details>
              </div>
            </div>
          }
        />
      );
    }

    return this.props.children;
  }
}