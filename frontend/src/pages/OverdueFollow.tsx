import React, { useState } from 'react';
import {
  Typography,
  Card,
  Row,
  Col,
  Statistic,
  Button,
  Space,
  Spin,
  Alert,
} from 'antd';
import {
  ReloadOutlined,
  ExclamationCircleOutlined,
  DollarOutlined,
  ClockCircleOutlined,
  UserOutlined,
} from '@ant-design/icons';
import {
  OverdueTable,
  FollowUpModal,
  FollowUpHistoryModal,
} from '../components/overdue';
import { useOverdueFollow } from '../hooks/useOverdueFollow';
import { OverdueCustomer, FollowUpRequest } from '../types/overdue';
import { formatCurrency } from '../utils/dateUtils';

const { Title } = Typography;

const OverdueFollow: React.FC = () => {
  const {
    customers,
    loading,
    submitting,
    submitFollowUp,
    refresh,
  } = useOverdueFollow();

  const [followUpModalVisible, setFollowUpModalVisible] = useState(false);
  const [historyModalVisible, setHistoryModalVisible] = useState(false);
  const [selectedCustomer, setSelectedCustomer] = useState<OverdueCustomer | null>(null);

  // Handle follow-up action
  const handleFollowUp = (customer: OverdueCustomer) => {
    setSelectedCustomer(customer);
    setFollowUpModalVisible(true);
  };

  // Handle view history action
  const handleViewHistory = (customer: OverdueCustomer) => {
    setSelectedCustomer(customer);
    setHistoryModalVisible(true);
  };

  // Handle follow-up submission
  const handleFollowUpSubmit = async (followUp: FollowUpRequest) => {
    await submitFollowUp(followUp);
    setFollowUpModalVisible(false);
    setSelectedCustomer(null);
  };

  // Close modals
  const handleCloseFollowUpModal = () => {
    setFollowUpModalVisible(false);
    setSelectedCustomer(null);
  };

  const handleCloseHistoryModal = () => {
    setHistoryModalVisible(false);
    setSelectedCustomer(null);
  };

  // Calculate urgent follow-ups (over 24 hours)
  const urgentFollowUps = customers.filter(customer => {
    if (!customer.lastFollowUp) return true;
    const now = new Date();
    const lastFollowUp = new Date(customer.lastFollowUp);
    const hoursDiff = (now.getTime() - lastFollowUp.getTime()) / (1000 * 60 * 60);
    return hoursDiff > 24;
  }).length;

  return (
    <div>
      {/* Page Header */}
      <div style={{ marginBottom: 24 }}>
        <Space style={{ width: '100%', justifyContent: 'space-between' }}>
          <Title level={2} style={{ margin: 0 }}>
            逾期客户跟进
          </Title>
          <Button
            icon={<ReloadOutlined />}
            onClick={refresh}
            loading={loading}
          >
            刷新数据
          </Button>
        </Space>
      </div>

      {/* Statistics Cards */}
      <Row gutter={16} style={{ marginBottom: 24 }}>
        <Col span={6}>
          <Card>
            <Statistic
              title="逾期客户总数"
              value={customers.length}
              prefix={<UserOutlined />}
              valueStyle={{ color: '#1890ff' }}
            />
          </Card>
        </Col>
        <Col span={6}>
          <Card>
            <Statistic
              title="逾期总金额"
              value={customers.reduce((sum, customer) => sum + customer.overdueAmount, 0)}
              prefix={<DollarOutlined />}
              formatter={(value) => formatCurrency(Number(value))}
              valueStyle={{ color: '#ff4d4f' }}
            />
          </Card>
        </Col>
        <Col span={6}>
          <Card>
            <Statistic
              title="紧急跟进"
              value={urgentFollowUps}
              prefix={<ExclamationCircleOutlined />}
              valueStyle={{ color: urgentFollowUps > 0 ? '#ff4d4f' : '#52c41a' }}
            />
          </Card>
        </Col>
        <Col span={6}>
          <Card>
            <Statistic
              title="平均逾期天数"
              value={customers.length > 0 
                ? Math.round(customers.reduce((sum, customer) => sum + customer.overdueDays, 0) / customers.length)
                : 0
              }
              prefix={<ClockCircleOutlined />}
              suffix="天"
              valueStyle={{ color: '#faad14' }}
            />
          </Card>
        </Col>
      </Row>

      {/* Alert for urgent follow-ups */}
      {urgentFollowUps > 0 && (
        <Alert
          message={`紧急提醒：有 ${urgentFollowUps} 个客户超过24小时未跟进，请及时处理！`}
          type="warning"
          showIcon
          style={{ marginBottom: 16 }}
          action={
            <Button size="small" type="primary" danger>
              立即处理
            </Button>
          }
        />
      )}

      {/* Main Content */}
      <Card>
        <Spin spinning={loading}>
          <OverdueTable
            customers={customers}
            loading={loading}
            onFollowUp={handleFollowUp}
            onViewHistory={handleViewHistory}
          />
        </Spin>
      </Card>

      {/* Follow-up Modal */}
      <FollowUpModal
        visible={followUpModalVisible}
        customer={selectedCustomer}
        onSubmit={handleFollowUpSubmit}
        onClose={handleCloseFollowUpModal}
        loading={submitting}
      />

      {/* History Modal */}
      <FollowUpHistoryModal
        visible={historyModalVisible}
        customer={selectedCustomer}
        onClose={handleCloseHistoryModal}
      />
    </div>
  );
};

export default OverdueFollow;