import React from 'react';
import { 
  Row, 
  Col, 
  Typography, 
  Space, 
  Button, 
  Spin, 
  Alert,
  Card,
  Statistic
} from 'antd';
import { 
  ReloadOutlined, 
  DollarOutlined, 
  ExclamationCircleOutlined,
  TrophyOutlined,
  UserOutlined
} from '@ant-design/icons';
import { MetricCard, ChartWidget, TimeRangeSelector } from '../components/dashboard';
import { useDashboard } from '../hooks/useDashboard';
import { useNavigate } from 'react-router-dom';
import dayjs from 'dayjs';

const { Title, Text } = Typography;

const Dashboard: React.FC = () => {
  const navigate = useNavigate();
  const { 
    metrics, 
    loading, 
    error, 
    timeRange, 
    setTimeRange, 
    refresh, 
    lastUpdated 
  } = useDashboard({
    autoRefresh: true,
    refreshInterval: 30000,
    enableRealtime: true,
  });

  const handleMetricClick = (path: string) => {
    navigate(path);
  };

  const formatCurrency = (value: number) => {
    return new Intl.NumberFormat('zh-CN', {
      style: 'currency',
      currency: 'CNY',
      minimumFractionDigits: 0,
      maximumFractionDigits: 0,
    }).format(value);
  };

  const formatPercentage = (value: number) => {
    return `${value.toFixed(1)}%`;
  };

  if (error) {
    return (
      <div style={{ padding: '24px' }}>
        <Alert
          message="数据加载失败"
          description={error.message}
          type="error"
          showIcon
          action={
            <Button size="small" onClick={refresh}>
              重试
            </Button>
          }
        />
      </div>
    );
  }

  return (
    <div style={{ padding: '24px' }}>
      {/* Header */}
      <Row justify="space-between" align="middle" style={{ marginBottom: '24px' }}>
        <Col>
          <Title level={2} style={{ margin: 0 }}>
            仪表板
          </Title>
          {lastUpdated && (
            <Text type="secondary">
              最后更新: {dayjs(lastUpdated).format('YYYY-MM-DD HH:mm:ss')}
            </Text>
          )}
        </Col>
        <Col>
          <Space>
            <TimeRangeSelector
              value={timeRange}
              onChange={setTimeRange}
              size="middle"
            />
            <Button
              icon={<ReloadOutlined />}
              onClick={refresh}
              loading={loading}
            >
              刷新
            </Button>
          </Space>
        </Col>
      </Row>

      {/* Metrics Cards */}
      <Row gutter={[16, 16]} style={{ marginBottom: '24px' }}>
        <Col xs={24} sm={12} lg={6}>
          <MetricCard
            title="总应收金额"
            value={metrics?.totalReceivables || 0}
            loading={loading}
            prefix={<DollarOutlined />}
            formatter={formatCurrency}
            onClick={() => handleMetricClick('/customer-credit')}
          />
        </Col>
        <Col xs={24} sm={12} lg={6}>
          <MetricCard
            title="逾期金额"
            value={metrics?.overdueAmount || 0}
            loading={loading}
            prefix={<ExclamationCircleOutlined />}
            formatter={formatCurrency}
            onClick={() => handleMetricClick('/overdue-follow')}
          />
        </Col>
        <Col xs={24} sm={12} lg={6}>
          <MetricCard
            title="催收成功率"
            value={metrics?.collectionSuccessRate || 0}
            loading={loading}
            prefix={<TrophyOutlined />}
            formatter={formatPercentage}
            onClick={() => handleMetricClick('/report-analysis')}
          />
        </Col>
        <Col xs={24} sm={12} lg={6}>
          <MetricCard
            title="风险客户数量"
            value={metrics?.riskCustomerCount || 0}
            loading={loading}
            prefix={<UserOutlined />}
            unit="个"
            onClick={() => handleMetricClick('/customer-credit')}
          />
        </Col>
      </Row>

      {/* Charts */}
      <Row gutter={[16, 16]}>
        <Col xs={24} lg={8}>
          <ChartWidget
            title="应收账款趋势"
            data={metrics?.trends.receivablesTrend || []}
            loading={loading}
            chartType="area"
            color="#1890ff"
            height={300}
            yAxisFormatter={formatCurrency}
          />
        </Col>
        <Col xs={24} lg={8}>
          <ChartWidget
            title="催收效果趋势"
            data={metrics?.trends.collectionTrend || []}
            loading={loading}
            chartType="line"
            color="#52c41a"
            height={300}
            yAxisFormatter={formatPercentage}
          />
        </Col>
        <Col xs={24} lg={8}>
          <ChartWidget
            title="风险客户趋势"
            data={metrics?.trends.riskTrend || []}
            loading={loading}
            chartType="bar"
            color="#faad14"
            height={300}
          />
        </Col>
      </Row>

      {/* Additional Info */}
      {metrics && (
        <Row style={{ marginTop: '24px' }}>
          <Col span={24}>
            <Card>
              <Row gutter={[16, 16]}>
                <Col xs={24} sm={8}>
                  <Statistic
                    title="逾期率"
                    value={((metrics.overdueAmount / metrics.totalReceivables) * 100)}
                    precision={2}
                    suffix="%"
                    valueStyle={{ 
                      color: (metrics.overdueAmount / metrics.totalReceivables) > 0.1 ? '#ff4d4f' : '#52c41a' 
                    }}
                  />
                </Col>
                <Col xs={24} sm={8}>
                  <Statistic
                    title="平均催收周期"
                    value={15}
                    suffix="天"
                    valueStyle={{ color: '#1890ff' }}
                  />
                </Col>
                <Col xs={24} sm={8}>
                  <Statistic
                    title="本月新增风险客户"
                    value={Math.floor(metrics.riskCustomerCount * 0.3)}
                    suffix="个"
                    valueStyle={{ color: '#faad14' }}
                  />
                </Col>
              </Row>
            </Card>
          </Col>
        </Row>
      )}

      {/* Loading Overlay */}
      {loading && !metrics && (
        <div style={{
          position: 'fixed',
          top: 0,
          left: 0,
          right: 0,
          bottom: 0,
          background: 'rgba(255, 255, 255, 0.8)',
          display: 'flex',
          alignItems: 'center',
          justifyContent: 'center',
          zIndex: 1000,
        }}>
          <Spin size="large" />
        </div>
      )}
    </div>
  );
};

export default Dashboard;