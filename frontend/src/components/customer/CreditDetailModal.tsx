import React, { useState, useEffect, useMemo } from 'react';
import {
  Modal,
  Descriptions,
  Tabs,
  Table,
  Tag,
  Space,
  Typography,
  Card,
  Row,
  Col,
  Progress,
  Button,
  message,
  Spin,
} from 'antd';
import {
  EditOutlined,
  HistoryOutlined,
  CalculatorOutlined,
  LineChartOutlined,
} from '@ant-design/icons';
import ReactECharts from 'echarts-for-react';
import type { ColumnsType } from 'antd/es/table';
import { Customer, CreditLevel } from '../../types/customer';
import {
  CreditDetail,
  CreditAdjustment,
  CreditAdjustmentRequest,
  AdjustmentStatus,
} from '../../types/credit';
import { Permission } from '../../types/user';
import { formatDate } from '../../utils/dateUtils';
import { customerCreditService } from '../../services/api/customerCredit';
import { usePermissions } from '../auth/withPermission';
import CreditAdjustmentModal from './CreditAdjustmentModal';

const { Text } = Typography;
const { TabPane } = Tabs;

export interface CreditDetailModalProps {
  customer: Customer | null;
  visible: boolean;
  onClose: () => void;
  onCreditAdjust?: (customerId: string, adjustment: CreditAdjustmentRequest) => void;
}

const CreditDetailModal: React.FC<CreditDetailModalProps> = ({
  customer,
  visible,
  onClose,
  onCreditAdjust,
}) => {
  const [creditDetail, setCreditDetail] = useState<CreditDetail | null>(null);
  const [loading, setLoading] = useState(false);
  const [adjustmentModalVisible, setAdjustmentModalVisible] = useState(false);
  const { hasPermission } = usePermissions();

  useEffect(() => {
    if (visible && customer) {
      fetchCreditDetail(customer.id);
    }
  }, [visible, customer]);

  const fetchCreditDetail = async (customerId: string) => {
    setLoading(true);
    try {
      const response = await customerCreditService.getCreditDetail(customerId);
      if (response.success) {
        setCreditDetail(response.data);
      } else {
        message.error('获取信用详情失败');
      }
    } catch (error) {
      message.error('获取信用详情失败');
      console.error('Error fetching credit detail:', error);
    } finally {
      setLoading(false);
    }
  };

  const getCreditLevelColor = (level: CreditLevel): string => {
    const colors = {
      [CreditLevel.EXCELLENT]: '#52c41a',
      [CreditLevel.GOOD]: '#1890ff',
      [CreditLevel.FAIR]: '#faad14',
      [CreditLevel.POOR]: '#ff4d4f',
      [CreditLevel.VERY_POOR]: '#ff4d4f',
    };
    return colors[level];
  };

  const getCreditLevelText = (level: CreditLevel): string => {
    const texts = {
      [CreditLevel.EXCELLENT]: '优秀',
      [CreditLevel.GOOD]: '良好',
      [CreditLevel.FAIR]: '一般',
      [CreditLevel.POOR]: '较差',
      [CreditLevel.VERY_POOR]: '很差',
    };
    return texts[level];
  };

  const getAdjustmentStatusColor = (status: AdjustmentStatus): string => {
    const colors = {
      [AdjustmentStatus.PENDING]: 'orange',
      [AdjustmentStatus.APPROVED]: 'green',
      [AdjustmentStatus.REJECTED]: 'red',
    };
    return colors[status];
  };

  const getAdjustmentStatusText = (status: AdjustmentStatus): string => {
    const texts = {
      [AdjustmentStatus.PENDING]: '待审批',
      [AdjustmentStatus.APPROVED]: '已批准',
      [AdjustmentStatus.REJECTED]: '已拒绝',
    };
    return texts[status];
  };

  // Credit history chart options
  const creditHistoryChartOptions = useMemo(() => {
    if (!creditDetail?.creditHistory) return {};

    const sortedHistory = [...creditDetail.creditHistory].sort(
      (a, b) => new Date(a.calculatedAt).getTime() - new Date(b.calculatedAt).getTime()
    );

    const dates = sortedHistory.map(item => 
      new Date(item.calculatedAt).toLocaleDateString('zh-CN', { month: 'short', day: 'numeric' })
    );
    const scores = sortedHistory.map(item => item.creditScore);

    return {
      tooltip: {
        trigger: 'axis',
        formatter: (params: any) => {
          const param = params[0];
          return `${param.name}<br/>信用分: ${param.value}`;
        },
      },
      grid: {
        left: '3%',
        right: '4%',
        bottom: '3%',
        containLabel: true,
      },
      xAxis: {
        type: 'category',
        data: dates,
        axisLine: {
          lineStyle: { color: '#d9d9d9' },
        },
        axisLabel: { color: '#666' },
      },
      yAxis: {
        type: 'value',
        min: Math.max(0, Math.min(...scores) - 50),
        max: Math.min(1000, Math.max(...scores) + 50),
        axisLine: {
          lineStyle: { color: '#d9d9d9' },
        },
        axisLabel: { color: '#666' },
        splitLine: {
          lineStyle: { color: '#f0f0f0' },
        },
      },
      series: [
        {
          name: '信用分',
          type: 'line',
          data: scores,
          smooth: true,
          lineStyle: {
            color: '#1890ff',
            width: 3,
          },
          itemStyle: {
            color: '#1890ff',
          },
          areaStyle: {
            color: {
              type: 'linear',
              x: 0,
              y: 0,
              x2: 0,
              y2: 1,
              colorStops: [
                { offset: 0, color: 'rgba(24, 144, 255, 0.3)' },
                { offset: 1, color: 'rgba(24, 144, 255, 0.1)' },
              ],
            },
          },
        },
      ],
    };
  }, [creditDetail?.creditHistory]);

  // Credit adjustment history table columns
  const adjustmentColumns: ColumnsType<CreditAdjustment> = [
    {
      title: '调整时间',
      dataIndex: 'adjustedAt',
      key: 'adjustedAt',
      render: (date: Date) => formatDate(date),
    },
    {
      title: '调整前',
      key: 'previous',
      render: (_, record) => (
        <Space>
          <Tag color={getCreditLevelColor(record.previousLevel)}>
            {getCreditLevelText(record.previousLevel)}
          </Tag>
          <Text>{record.previousScore}</Text>
        </Space>
      ),
    },
    {
      title: '调整后',
      key: 'new',
      render: (_, record) => (
        <Space>
          <Tag color={getCreditLevelColor(record.newLevel)}>
            {getCreditLevelText(record.newLevel)}
          </Tag>
          <Text>{record.newScore}</Text>
        </Space>
      ),
    },
    {
      title: '调整原因',
      dataIndex: 'reason',
      key: 'reason',
      ellipsis: true,
    },
    {
      title: '操作人',
      dataIndex: 'adjustedBy',
      key: 'adjustedBy',
    },
    {
      title: '状态',
      dataIndex: 'status',
      key: 'status',
      render: (status: AdjustmentStatus) => (
        <Tag color={getAdjustmentStatusColor(status)}>
          {getAdjustmentStatusText(status)}
        </Tag>
      ),
    },
  ];

  const handleCreditAdjustment = async (customerId: string, adjustment: CreditAdjustmentRequest) => {
    try {
      await onCreditAdjust?.(customerId, adjustment);
      // Refresh credit detail after successful adjustment
      fetchCreditDetail(customerId);
    } catch (error) {
      throw error; // Re-throw to let the modal handle the error
    }
  };

  if (!customer) return null;

  return (
    <>
      <Modal
        title={
          <Space>
            <LineChartOutlined />
            <span>{customer.name} - 信用详情</span>
          </Space>
        }
        open={visible}
        onCancel={onClose}
        width={1200}
        footer={[
          <Button 
            key="adjust" 
            type="primary" 
            icon={<EditOutlined />} 
            disabled={!hasPermission(Permission.ADJUST_CREDIT)}
            onClick={() => setAdjustmentModalVisible(true)}
          >
            调整信用等级
          </Button>,
          <Button key="close" onClick={onClose}>
            关闭
          </Button>,
        ]}
      >
        <Spin spinning={loading}>
          <Tabs defaultActiveKey="overview">
            <TabPane tab={<span><CalculatorOutlined />概览</span>} key="overview">
              <Row gutter={[16, 16]}>
                <Col span={12}>
                  <Card title="基本信息" size="small">
                    <Descriptions column={1} size="small">
                      <Descriptions.Item label="客户名称">{customer.name}</Descriptions.Item>
                      <Descriptions.Item label="当前信用等级">
                        <Tag color={getCreditLevelColor(customer.creditLevel)}>
                          {getCreditLevelText(customer.creditLevel)}
                        </Tag>
                      </Descriptions.Item>
                      <Descriptions.Item label="当前信用分">{customer.creditScore}</Descriptions.Item>
                      <Descriptions.Item label="付款条件">{customer.paymentTerms}</Descriptions.Item>
                      <Descriptions.Item label="最后更新">{formatDate(customer.lastUpdated)}</Descriptions.Item>
                    </Descriptions>
                  </Card>
                </Col>
                <Col span={12}>
                  <Card title="信用计算详情" size="small">
                    {creditDetail?.calculationDetails && (
                      <Space direction="vertical" style={{ width: '100%' }}>
                        <div>
                          <Text strong>总分: {creditDetail.calculationDetails.totalScore}</Text>
                        </div>
                        {creditDetail.calculationDetails.components.map((component, index) => (
                          <div key={index}>
                            <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: 4 }}>
                              <Text>{component.name}</Text>
                              <Text>{component.score} (权重: {(component.weight * 100).toFixed(0)}%)</Text>
                            </div>
                            <Progress 
                              percent={(component.score / 1000) * 100} 
                              size="small" 
                              showInfo={false}
                            />
                          </div>
                        ))}
                        <Text type="secondary" style={{ fontSize: '12px' }}>
                          计算方法: {creditDetail.calculationDetails.calculationMethod}
                        </Text>
                        <Text type="secondary" style={{ fontSize: '12px' }}>
                          下次计算: {formatDate(creditDetail.calculationDetails.nextCalculation)}
                        </Text>
                      </Space>
                    )}
                  </Card>
                </Col>
              </Row>
            </TabPane>

            <TabPane tab={<span><HistoryOutlined />历史趋势</span>} key="history">
              <Card title="信用分历史趋势" style={{ marginBottom: 16 }}>
                <ReactECharts
                  option={creditHistoryChartOptions}
                  style={{ height: '300px' }}
                  opts={{ renderer: 'canvas' }}
                />
              </Card>
              
              <Card title="历史记录详情" size="small">
                <Table
                  columns={[
                    {
                      title: '计算时间',
                      dataIndex: 'calculatedAt',
                      key: 'calculatedAt',
                      render: (date: Date) => formatDate(date),
                    },
                    {
                      title: '信用分',
                      dataIndex: 'creditScore',
                      key: 'creditScore',
                    },
                    {
                      title: '信用等级',
                      dataIndex: 'creditLevel',
                      key: 'creditLevel',
                      render: (level: CreditLevel) => (
                        <Tag color={getCreditLevelColor(level)}>
                          {getCreditLevelText(level)}
                        </Tag>
                      ),
                    },
                    {
                      title: '主要影响因素',
                      dataIndex: 'factors',
                      key: 'factors',
                      render: (factors: any[]) => (
                        <Space wrap>
                          {factors?.slice(0, 3).map((factor, index) => (
                            <Tag key={index} color={factor.impact > 0 ? 'green' : 'red'}>
                              {factor.name}: {factor.impact > 0 ? '+' : ''}{factor.impact}
                            </Tag>
                          ))}
                        </Space>
                      ),
                    },
                  ]}
                  dataSource={creditDetail?.creditHistory || []}
                  size="small"
                  pagination={{ pageSize: 10 }}
                  rowKey="id"
                />
              </Card>
            </TabPane>

            <TabPane tab="调整记录" key="adjustments">
              <Table
                columns={adjustmentColumns}
                dataSource={creditDetail?.adjustmentHistory || []}
                pagination={{ pageSize: 10 }}
                rowKey="id"
              />
            </TabPane>
          </Tabs>
        </Spin>
      </Modal>

      {/* Enhanced Credit Adjustment Modal */}
      <CreditAdjustmentModal
        customer={customer}
        visible={adjustmentModalVisible}
        onClose={() => setAdjustmentModalVisible(false)}
        onSubmit={handleCreditAdjustment}
      />
    </>
  );
};

export default CreditDetailModal;