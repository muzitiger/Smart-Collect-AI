import React from 'react';
import { Layout, Menu, theme } from 'antd';
import { useNavigate, useLocation } from 'react-router-dom';
import type { MenuProps } from 'antd';
import { 
  DashboardOutlined, 
  ClockCircleOutlined, 
  MonitorOutlined, 
  BarChartOutlined,
  TeamOutlined,
  CreditCardOutlined,
  AlertOutlined
} from '@ant-design/icons';
import { usePermissions } from '../auth/withPermission';
import { Permission } from '../../types/user';

const { Sider } = Layout;

interface SidebarProps {
  collapsed: boolean;
}

export const Sidebar: React.FC<SidebarProps> = ({ collapsed }) => {
  const navigate = useNavigate();
  const location = useLocation();
  const { hasPermission } = usePermissions();
  const {
    token: { colorBgContainer },
  } = theme.useToken();

  // Build menu items based on user permissions
  const menuItems: MenuProps['items'] = [
    {
      key: '/dashboard',
      icon: <DashboardOutlined />,
      label: '仪表板',
      onClick: () => navigate('/dashboard'),
    },
    ...(hasPermission(Permission.MANAGE_CUSTOMERS) ? [{
      key: 'customer-management',
      icon: <TeamOutlined />,
      label: '客户管理',
      children: [
        {
          key: '/customer-credit',
          icon: <CreditCardOutlined />,
          label: '信用管理',
          onClick: () => navigate('/customer-credit'),
        },
      ],
    }] : []),
    ...(hasPermission(Permission.FOLLOW_UP_CUSTOMERS) ? [{
      key: 'collection-management',
      icon: <AlertOutlined />,
      label: '催收管理',
      children: [
        {
          key: '/overdue-follow',
          icon: <ClockCircleOutlined />,
          label: '逾期跟进',
          onClick: () => navigate('/overdue-follow'),
        },
      ],
    }] : []),
    ...(hasPermission(Permission.VIEW_REPORTS) ? [{
      key: '/reports',
      icon: <BarChartOutlined />,
      label: '报表分析',
      onClick: () => navigate('/reports'),
    }] : []),
    ...(hasPermission(Permission.MANAGE_SYSTEM) ? [{
      key: 'system-management',
      icon: <MonitorOutlined />,
      label: '系统管理',
      children: [
        {
          key: '/system-monitor',
          icon: <MonitorOutlined />,
          label: '系统监控',
          onClick: () => navigate('/system-monitor'),
        },
      ],
    }] : []),
  ];

  // Get selected keys based on current path
  const getSelectedKeys = () => {
    const path = location.pathname;
    return [path];
  };

  // Get open keys for submenus
  const getOpenKeys = () => {
    const path = location.pathname;
    const openKeys: string[] = [];
    
    if (path.startsWith('/customer')) {
      openKeys.push('customer-management');
    }
    if (path.startsWith('/overdue')) {
      openKeys.push('collection-management');
    }
    if (path.startsWith('/system')) {
      openKeys.push('system-management');
    }
    
    return openKeys;
  };

  return (
    <Sider 
      trigger={null}
      collapsible
      collapsed={collapsed}
      width={250}
      collapsedWidth={80}
      style={{ 
        background: colorBgContainer,
        boxShadow: '2px 0 8px rgba(0,0,0,0.1)',
        position: 'sticky',
        top: 64,
        height: 'calc(100vh - 64px)',
        overflow: 'auto',
      }}
      breakpoint="lg"
      onBreakpoint={(broken) => {
        // Handle responsive behavior if needed
        console.log('Sidebar breakpoint:', broken);
      }}
    >
      <Menu
        mode="inline"
        selectedKeys={getSelectedKeys()}
        defaultOpenKeys={getOpenKeys()}
        style={{ 
          height: '100%', 
          borderRight: 0, 
          paddingTop: '16px',
        }}
        items={menuItems}
        inlineCollapsed={collapsed}
      />
    </Sider>
  );
};