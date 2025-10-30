import React, { useState } from 'react';
import { Typography, Card, Space, Button, Statistic, Row, Col } from 'antd';
import {
  UserOutlined,
  TrophyOutlined,
  WarningOutlined,
  ReloadOutlined,
} from '@ant-design/icons';
import { Customer } from '../types/customer';
import { CustomerTable, CreditDetailModal } from '../components/customer';
import { useCustomerCredit } from '../hooks/useCustomerCredit';

const { Title } = Typography;

const CustomerCredit: React.FC = () => {
  const [selectedCustomer, setSelectedCustomer] = useState<Customer | null>(null);
  const [detailModalVisible, setDetailModalVisible] = useState(false);

  const {
    customers,
    loading,
    pagination,
    loadCustomers,
    handleSearch,
    handleFilter,
    handlePageChange,
    handleSortChange,
    handleCreditAdjust,
  } = useCustomerCredit();

  const handleCustomerSelect = (customer: Customer) => {
    setSelectedCustomer(customer);
    setDetailModalVisible(true);
  };

  const handleDetailModalClose = () => {
    setDetailModalVisible(false);
    setSelectedCustomer(null);
  };

  // Calculate statistics from current customers data
  const statistics = React.useMemo(() => {
    const total = customers.length;
    const excellentCount = customers.filter(c => c.creditLevel === 'EXCELLENT').length;
    const riskCount = customers.filter(c => c.riskIndicators.length > 0).length;
    const avgScore = customers.length > 0 
      ? Math.round(customers.reduce((sum, c) => sum + c.creditScore, 0) / customers.length)
      : 0;

    return {
      total,
      excellentCount,
      riskCount,
      avgScore,
    };
  }, [customers]);

  return (
    <div style={{ padding: '24px' }}>
      {/* Page Header */}
      <div style={{ marginBottom: '24px' }}>
        <Space align="center" style={{ width: '100%', justifyContent: 'space-between' }}>
          <Title level={2} style={{ margin: 0 }}>
            客户信用管理
          </Title>
          <Button 
            type="primary" 
            icon={<ReloadOutlined />} 
            onClick={loadCustomers}
            loading={loading}
          >
            刷新数据
          </Button>
        </Space>
      </div>

      {/* Statistics Cards */}
      <Row gutter={[16, 16]} style={{ marginBottom: '24px' }}>
        <Col xs={24} sm={12} md={6}>
          <Card>
            <Statistic
              title="客户总数"
              value={statistics.total}
              prefix={<UserOutlined />}
              valueStyle={{ color: '#1890ff' }}
            />
          </Card>
        </Col>
        <Col xs={24} sm={12} md={6}>
          <Card>
            <Statistic
              title="优秀信用客户"
              value={statistics.excellentCount}
              prefix={<TrophyOutlined />}
              valueStyle={{ color: '#52c41a' }}
              suffix={`/ ${statistics.total}`}
            />
          </Card>
        </Col>
        <Col xs={24} sm={12} md={6}>
          <Card>
            <Statistic
              title="风险客户"
              value={statistics.riskCount}
              prefix={<WarningOutlined />}
              valueStyle={{ color: '#ff4d4f' }}
              suffix={`/ ${statistics.total}`}
            />
          </Card>
        </Col>
        <Col xs={24} sm={12} md={6}>
          <Card>
            <Statistic
              title="平均信用分"
              value={statistics.avgScore}
              valueStyle={{ color: '#722ed1' }}
              suffix="分"
            />
          </Card>
        </Col>
      </Row>

      {/* Customer Table */}
      <Card>
        <CustomerTable
          customers={customers}
          loading={loading}
          pagination={pagination}
          onSearch={handleSearch}
          onFilter={handleFilter}
          onCustomerSelect={handleCustomerSelect}
          onPageChange={handlePageChange}
          onSortChange={handleSortChange}
        />
      </Card>

      {/* Credit Detail Modal */}
      <CreditDetailModal
        customer={selectedCustomer}
        visible={detailModalVisible}
        onClose={handleDetailModalClose}
        onCreditAdjust={handleCreditAdjust}
      />
    </div>
  );
};

export default CustomerCredit;