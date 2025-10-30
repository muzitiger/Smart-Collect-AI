import React from 'react';
import { Breadcrumb as AntBreadcrumb } from 'antd';
import { Link, useLocation } from 'react-router-dom';
import { 
  HomeOutlined,
  DashboardOutlined, 
  UserOutlined, 
  ClockCircleOutlined, 
  MonitorOutlined, 
  BarChartOutlined 
} from '@ant-design/icons';

interface BreadcrumbItem {
  path: string;
  title: string;
  icon?: React.ReactNode;
}

// Route configuration for breadcrumbs
const routeConfig: Record<string, BreadcrumbItem> = {
  '/': {
    path: '/',
    title: '首页',
    icon: <HomeOutlined />,
  },
  '/dashboard': {
    path: '/dashboard',
    title: '仪表板',
    icon: <DashboardOutlined />,
  },
  '/customer-credit': {
    path: '/customer-credit',
    title: '客户信用管理',
    icon: <UserOutlined />,
  },
  '/overdue-follow': {
    path: '/overdue-follow',
    title: '逾期客户跟进',
    icon: <ClockCircleOutlined />,
  },
  '/system-monitor': {
    path: '/system-monitor',
    title: '系统监控',
    icon: <MonitorOutlined />,
  },
  '/reports': {
    path: '/reports',
    title: '报表分析',
    icon: <BarChartOutlined />,
  },
};

export const Breadcrumb: React.FC = () => {
  const location = useLocation();
  
  // Generate breadcrumb items based on current path
  const generateBreadcrumbItems = () => {
    const pathSegments = location.pathname.split('/').filter(Boolean);
    const items: any[] = [];
    
    // Always add home as first item
    items.push({
      title: (
        <Link to="/dashboard">
          <HomeOutlined />
          <span style={{ marginLeft: 8 }}>首页</span>
        </Link>
      ),
    });
    
    // Build path progressively
    let currentPath = '';
    pathSegments.forEach((segment, index) => {
      currentPath += `/${segment}`;
      const config = routeConfig[currentPath];
      
      if (config) {
        const isLast = index === pathSegments.length - 1;
        
        items.push({
          title: isLast ? (
            <span>
              {config.icon}
              <span style={{ marginLeft: 8 }}>{config.title}</span>
            </span>
          ) : (
            <Link to={config.path}>
              {config.icon}
              <span style={{ marginLeft: 8 }}>{config.title}</span>
            </Link>
          ),
        });
      }
    });
    
    return items;
  };

  // Don't show breadcrumb on login page
  if (location.pathname === '/login') {
    return null;
  }

  return (
    <AntBreadcrumb
      style={{ 
        margin: '16px 0',
        fontSize: '14px',
      }}
      items={generateBreadcrumbItems()}
    />
  );
};