import React, { useState } from 'react';
import { Outlet } from 'react-router-dom';
import { Layout as AntLayout, theme } from 'antd';
import { Header } from './Header';
import { Sidebar } from './Sidebar';
import { Breadcrumb } from './Breadcrumb';
import './Layout.css';

const { Content } = AntLayout;

const Layout: React.FC = () => {
  const [collapsed, setCollapsed] = useState(false);
  const {
    token: { colorBgLayout },
  } = theme.useToken();

  const toggleSidebar = () => {
    setCollapsed(!collapsed);
  };

  return (
    <AntLayout style={{ minHeight: '100vh' }}>
      <Header collapsed={collapsed} onToggle={toggleSidebar} />
      
      <AntLayout>
        <Sidebar collapsed={collapsed} />
        
        <Content style={{ 
          padding: '0 24px',
          background: colorBgLayout,
          minHeight: 'calc(100vh - 64px)',
          overflow: 'auto',
        }}>
          <Breadcrumb />
          
          <div className="layout-content">
            <Outlet />
          </div>
        </Content>
      </AntLayout>
    </AntLayout>
  );
};

export default Layout;