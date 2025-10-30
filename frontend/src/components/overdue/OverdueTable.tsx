import React, { useState } from 'react';
import {
  Table,
  Tag,
  Button,
  Space,
  Typography,
  Tooltip,
  Badge,
  Card,
  Row,
  Col,
  Alert,
} from 'antd';
import {
  PhoneOutlined,
  MailOutlined,
  MessageOutlined,
  ExclamationCircleOutlined,
  ClockCircleOutlined,
  UserOutlined,
} from '@ant-design/icons';
import type { ColumnsType } from 'antd/es/table';
import { OverdueCustomer, WarningLevel, FollowUpMethod } from '../../types/overdue';
import { formatCurrency, formatDate } from '../../utils/dateUtils';

const { Text, Title } = Typography;

interface OverdueTableProps {
  customers: OverdueCustomer[];
  loading: boolean;
  onFollowUp: (customer: OverdueCustomer) => void;
  onViewHistory: (customer: OverdueCustomer) => void;
}

const OverdueTable: React.FC<OverdueTableProps> = ({
  customers,
  loading,
  onFollowUp,
  onViewHistory,
}) => {
  const [expandedRowKeys, setExpandedRowKeys] = useState<React.Key[]>([]);

  // Check if customer needs urgent follow-up (over 24 hours)
  const isUrgentFollowUp = (customer: OverdueCustomer): boolean => {
    if (!customer.lastFollowUp) return true;
    const now = new Date();
    const lastFollowUp = new Date(customer.lastFollowUp);
    const hoursDiff = (now.getTime() - lastFollowUp.getTime()) / (1000 * 60 * 60);
    return hoursDiff > 24;
  };

  const getWarningLevelColor = (level: WarningLevel): string => {
    switch (level) {
      case WarningLevel.LOW:
        return 'green';
      case WarningLevel.MEDIUM:
        return 'orange';
      case WarningLevel.HIGH:
        return 'red';
      case WarningLevel.CRITICAL:
        return 'purple';
      default:
        return 'default';
    }
  };

  const getFollowUpMethodIcon = (method: FollowUpMethod) => {
    switch (method) {
      case FollowUpMethod.PHONE:
        return <PhoneOutlined />;
      case FollowUpMethod.EMAIL:
        return <MailOutlined />;
      case FollowUpMethod.SMS:
      case FollowUpMethod.WECHAT:
        return <MessageOutlined />;
      default:
        return <UserOutlined />;
    }
  };

  const columns: ColumnsType<OverdueCustomer> = [
    {
      title: '客户信息',
      key: 'customer',
      width: 200,
      render: (_, record) => {
        const isUrgent = isUrgentFollowUp(record);
        return (
          <Space direction="vertical" size="small">
            <Space>
              {isUrgent && (
                <Tooltip title="超过24小时未跟进">
                  <ExclamationCircleOutlined style={{ color: '#ff4d4f' }} />
                </Tooltip>
              )}
              <Text strong>{record.customer.name}</Text>
            </Space>
            <Text type="secondary" style={{ fontSize: '12px' }}>
              ID: {record.customer.id}
            </Text>
            <Text type="secondary" style={{ fontSize: '12px' }}>
              {record.customer.contactInfo?.phone}
            </Text>
          </Space>
        );
      },
    },
    {
      title: '逾期信息',
      key: 'overdue',
      width: 150,
      render: (_, record) => (
        <Space direction="vertical" size="small">
          <Text strong style={{ color: '#ff4d4f' }}>
            {formatCurrency(record.overdueAmount)}
          </Text>
          <Badge
            count={`${record.overdueDays}天`}
            style={{
              backgroundColor: record.overdueDays > 30 ? '#ff4d4f' : '#faad14',
            }}
          />
        </Space>
      ),
    },
    {
      title: '风险等级',
      dataIndex: 'warningLevel',
      key: 'warningLevel',
      width: 100,
      render: (level: WarningLevel) => (
        <Tag color={getWarningLevelColor(level)}>
          {level}
        </Tag>
      ),
    },
    {
      title: '最后跟进',
      key: 'lastFollowUp',
      width: 150,
      render: (_, record) => {
        const isUrgent = isUrgentFollowUp(record);
        return (
          <Space direction="vertical" size="small">
            {record.lastFollowUp ? (
              <Text style={{ color: isUrgent ? '#ff4d4f' : undefined }}>
                {formatDate(record.lastFollowUp)}
              </Text>
            ) : (
              <Text type="secondary">未跟进</Text>
            )}
            {record.nextFollowUp && (
              <Space>
                <ClockCircleOutlined />
                <Text style={{ fontSize: '12px' }}>
                  下次: {formatDate(record.nextFollowUp)}
                </Text>
              </Space>
            )}
          </Space>
        );
      },
    },
    {
      title: '负责人',
      dataIndex: 'assignedTo',
      key: 'assignedTo',
      width: 100,
      render: (assignedTo) => (
        <Text>{assignedTo || '未分配'}</Text>
      ),
    },
    {
      title: '操作',
      key: 'actions',
      width: 150,
      render: (_, record) => (
        <Space>
          <Button
            type="primary"
            size="small"
            onClick={() => onFollowUp(record)}
          >
            跟进
          </Button>
          <Button
            size="small"
            onClick={() => onViewHistory(record)}
          >
            历史
          </Button>
        </Space>
      ),
    },
  ];

  const expandedRowRender = (record: OverdueCustomer) => {
    const recentRecords = record.followUpRecords
      .sort((a, b) => new Date(b.createdAt).getTime() - new Date(a.createdAt).getTime())
      .slice(0, 3);

    return (
      <Card size="small" style={{ margin: '8px 0' }}>
        <Row gutter={16}>
          <Col span={12}>
            <Title level={5}>客户详情</Title>
            <Space direction="vertical" size="small">
              <Text>信用等级: <Tag>{record.customer.creditLevel}</Tag></Text>
              <Text>信用分: {record.customer.creditScore}</Text>
              <Text>客户类型: {record.customer.customerType}</Text>
            </Space>
          </Col>
          <Col span={12}>
            <Title level={5}>最近跟进记录</Title>
            {recentRecords.length > 0 ? (
              <Space direction="vertical" size="small" style={{ width: '100%' }}>
                {recentRecords.map((record) => (
                  <Card key={record.id} size="small" style={{ width: '100%' }}>
                    <Space>
                      {getFollowUpMethodIcon(record.method)}
                      <Text style={{ fontSize: '12px' }}>
                        {formatDate(record.createdAt)} - {record.userName}
                      </Text>
                    </Space>
                    <div style={{ marginTop: '4px' }}>
                      <Text style={{ fontSize: '12px' }}>{record.content}</Text>
                    </div>
                  </Card>
                ))}
              </Space>
            ) : (
              <Text type="secondary">暂无跟进记录</Text>
            )}
          </Col>
        </Row>
      </Card>
    );
  };

  // Sort customers by overdue days (descending) and urgent follow-ups first
  const sortedCustomers = [...customers].sort((a, b) => {
    const aUrgent = isUrgentFollowUp(a);
    const bUrgent = isUrgentFollowUp(b);
    
    if (aUrgent && !bUrgent) return -1;
    if (!aUrgent && bUrgent) return 1;
    
    return b.overdueDays - a.overdueDays;
  });

  const urgentCount = customers.filter(isUrgentFollowUp).length;

  return (
    <div>
      {urgentCount > 0 && (
        <Alert
          message={`有 ${urgentCount} 个客户超过24小时未跟进，请及时处理`}
          type="warning"
          showIcon
          style={{ marginBottom: 16 }}
        />
      )}
      
      <Table
        columns={columns}
        dataSource={sortedCustomers}
        loading={loading}
        rowKey={(record) => record.customer.id}
        expandable={{
          expandedRowRender,
          expandedRowKeys,
          onExpandedRowsChange: (keys) => setExpandedRowKeys(keys as React.Key[]),
          rowExpandable: () => true,
        }}
        pagination={{
          pageSize: 20,
          showSizeChanger: true,
          showQuickJumper: true,
          showTotal: (total, range) =>
            `第 ${range[0]}-${range[1]} 条，共 ${total} 条`,
        }}
        rowClassName={(record) =>
          isUrgentFollowUp(record) ? 'urgent-follow-up-row' : ''
        }
      />
    </div>
  );
};

export default OverdueTable;