import React from 'react';
import { Dropdown, Avatar, Typography, Space, Button, Modal, message } from 'antd';
import { UserOutlined, LogoutOutlined, SettingOutlined, ExclamationCircleOutlined } from '@ant-design/icons';
import type { MenuProps } from 'antd';
import { useAuthStore } from '../../store/authStore';
import { useNavigate } from 'react-router-dom';
import { UserRole } from '../../types/user';

const { Text } = Typography;
const { confirm } = Modal;

// Role display mapping
const roleDisplayMap: Record<UserRole, string> = {
  [UserRole.ADMIN]: '系统管理员',
  [UserRole.FINANCE_SPECIALIST]: '财务专员',
  [UserRole.SALES_REPRESENTATIVE]: '销售代表',
  [UserRole.LEGAL_STAFF]: '法务人员',
  [UserRole.SYSTEM_ADMIN]: '系统管理员',
};

export const UserProfile: React.FC = () => {
  const { user, logout, isLoading } = useAuthStore();
  const navigate = useNavigate();

  const handleLogout = () => {
    confirm({
      title: '确认退出',
      icon: <ExclamationCircleOutlined />,
      content: '您确定要退出登录吗？',
      okText: '确认',
      cancelText: '取消',
      onOk: async () => {
        try {
          await logout();
          message.success('已成功退出登录');
          navigate('/login');
        } catch (error) {
          console.error('Logout failed:', error);
          message.error('退出登录失败，请重试');
        }
      },
    });
  };

  const items: MenuProps['items'] = [
    {
      key: 'profile',
      icon: <UserOutlined />,
      label: '个人资料',
      onClick: () => {
        // Navigate to profile page when implemented
        message.info('个人资料页面开发中...');
      },
    },
    {
      key: 'settings',
      icon: <SettingOutlined />,
      label: '系统设置',
      onClick: () => {
        // Navigate to settings page when implemented
        message.info('系统设置页面开发中...');
      },
    },
    {
      type: 'divider',
    },
    {
      key: 'logout',
      icon: <LogoutOutlined />,
      label: '退出登录',
      onClick: handleLogout,
    },
  ];

  if (!user) {
    return (
      <Button 
        type="primary" 
        loading={isLoading}
        onClick={() => navigate('/login')}
      >
        登录
      </Button>
    );
  }

  return (
    <Dropdown 
      menu={{ items }} 
      placement="bottomRight" 
      arrow
      trigger={['click']}
    >
      <Space 
        style={{ 
          cursor: 'pointer', 
          padding: '8px 12px',
          borderRadius: '6px',
          transition: 'background-color 0.2s',
        }}
        className="user-profile-trigger"
      >
        <Avatar 
          src={user.avatar} 
          icon={!user.avatar && <UserOutlined />}
          size="small"
          style={{
            backgroundColor: user.avatar ? undefined : '#1890ff',
          }}
        />
        <div style={{ 
          display: 'flex', 
          flexDirection: 'column', 
          alignItems: 'flex-start',
          minWidth: '80px',
        }}>
          <Text 
            strong 
            style={{ 
              fontSize: '14px', 
              lineHeight: 1.2,
              maxWidth: '120px',
              overflow: 'hidden',
              textOverflow: 'ellipsis',
              whiteSpace: 'nowrap',
            }}
            title={user.fullName}
          >
            {user.fullName}
          </Text>
          <Text 
            type="secondary" 
            style={{ 
              fontSize: '12px', 
              lineHeight: 1.2,
              maxWidth: '120px',
              overflow: 'hidden',
              textOverflow: 'ellipsis',
              whiteSpace: 'nowrap',
            }}
            title={roleDisplayMap[user.role] || user.role}
          >
            {roleDisplayMap[user.role] || user.role}
          </Text>
        </div>
      </Space>
    </Dropdown>
  );
};