import React, { useState, useEffect } from 'react';
import {
  Modal,
  Form,
  Select,
  Input,
  DatePicker,
  Button,
  Space,
  Alert,
  Descriptions,
  Tag,
  Table,
  Card,
  Row,
  Col,
  message,
  Spin,
} from 'antd';
import {
  EditOutlined,
  HistoryOutlined,
  ExclamationCircleOutlined,
  CheckCircleOutlined,
  CloseCircleOutlined,
} from '@ant-design/icons';
import type { ColumnsType } from 'antd/es/table';
import { Customer, CreditLevel } from '../../types/customer';
import {
  CreditAdjustmentRequest,
} from '../../types/credit';
import {
  OperationLog,
  OperationType,
  OperationLogQueryParams,
} from '../../types/operationLog';
import { Permission } from '../../types/user';
import { usePermissions } from '../auth/withPermission';
import { useAuthStore } from '../../store/authStore';
import { operationLogService } from '../../services/api/operationLog';
import { formatDate } from '../../utils/dateUtils';

const { TextArea } = Input;
const { Option } = Select;

export interface CreditAdjustmentModalProps {
  customer: Customer | null;
  visible: boolean;
  onClose: () => void;
  onSubmit: (customerId: string, adjustment: CreditAdjustmentRequest) => Promise<void>;
}

const CreditAdjustmentModal: React.FC<CreditAdjustmentModalProps> = ({
  customer,
  visible,
  onClose,
  onSubmit,
}) => {
  const [form] = Form.useForm();
  const [loading, setLoading] = useState(false);
  const [operationLogs, setOperationLogs] = useState<OperationLog[]>([]);
  const [logsLoading, setLogsLoading] = useState(false);
  const { hasPermission } = usePermissions();
  const { user } = useAuthStore();

  // Check if user has permission to adjust credit
  const canAdjustCredit = hasPermission(Permission.ADJUST_CREDIT);

  useEffect(() => {
    if (visible && customer) {
      form.resetFields();
      fetchOperationLogs();
    }
  }, [visible, customer, form]);

  const fetchOperationLogs = async () => {
    if (!customer) return;

    setLogsLoading(true);
    try {
      const params: OperationLogQueryParams = {
        targetType: 'Customer',
        targetId: customer.id,
        operation: OperationType.CREDIT_ADJUST,
        page: 1,
        pageSize: 10,
      };

      const response = await operationLogService.getOperationLogs(params);
      if (response.success) {
        setOperationLogs(response.data.content);
      }
    } catch (error) {
      console.error('Error fetching operation logs:', error);
    } finally {
      setLogsLoading(false);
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

  const getOperationStatusIcon = (status: string) => {
    switch (status) {
      case 'SUCCESS':
        return <CheckCircleOutlined style={{ color: '#52c41a' }} />;
      case 'FAILED':
        return <CloseCircleOutlined style={{ color: '#ff4d4f' }} />;
      case 'PENDING':
        return <ExclamationCircleOutlined style={{ color: '#faad14' }} />;
      default:
        return null;
    }
  };

  const handleSubmit = async (values: any) => {
    if (!customer || !canAdjustCredit) {
      message.error('您没有权限执行此操作');
      return;
    }

    setLoading(true);
    try {
      const adjustmentRequest: CreditAdjustmentRequest = {
        customerId: customer.id,
        newCreditLevel: values.creditLevel,
        newCreditScore: values.creditScore ? parseInt(values.creditScore) : undefined,
        reason: values.reason,
        effectiveDate: values.effectiveDate?.toDate(),
      };

      // Submit the credit adjustment
      await onSubmit(customer.id, adjustmentRequest);

      // Create operation log
      await operationLogService.createOperationLog({
        operation: OperationType.CREDIT_ADJUST,
        targetType: 'Customer',
        targetId: customer.id,
        targetName: customer.name,
        description: `申请调整客户信用等级从${getCreditLevelText(customer.creditLevel)}到${getCreditLevelText(values.creditLevel)}`,
        details: {
          previousLevel: customer.creditLevel,
          newLevel: values.creditLevel,
          previousScore: customer.creditScore,
          newScore: values.creditScore ? parseInt(values.creditScore) : undefined,
          reason: values.reason,
          effectiveDate: values.effectiveDate?.toDate(),
          operatorId: user?.id,
          operatorName: user?.fullName,
        },
      });

      message.success('信用调整申请已提交，等待审批');
      form.resetFields();
      onClose();
      
      // Refresh operation logs
      fetchOperationLogs();
    } catch (error) {
      message.error('提交失败，请重试');
      console.error('Credit adjustment error:', error);
    } finally {
      setLoading(false);
    }
  };

  const handleCancel = () => {
    form.resetFields();
    onClose();
  };

  // Operation logs table columns
  const logColumns: ColumnsType<OperationLog> = [
    {
      title: '操作时间',
      dataIndex: 'timestamp',
      key: 'timestamp',
      width: 150,
      render: (date: Date) => formatDate(date),
    },
    {
      title: '操作人',
      dataIndex: 'userName',
      key: 'userName',
      width: 100,
    },
    {
      title: '操作描述',
      dataIndex: 'description',
      key: 'description',
      ellipsis: true,
    },
    {
      title: '状态',
      dataIndex: 'status',
      key: 'status',
      width: 80,
      render: (status: string) => (
        <Space>
          {getOperationStatusIcon(status)}
          <span>
            {status === 'SUCCESS' ? '成功' : 
             status === 'FAILED' ? '失败' : 
             status === 'PENDING' ? '待处理' : status}
          </span>
        </Space>
      ),
    },
    {
      title: '详情',
      key: 'details',
      width: 200,
      render: (_, record) => {
        const details = record.details;
        if (!details) return '-';
        
        return (
          <Space direction="vertical" size="small">
            {details.previousLevel && details.newLevel && (
              <div>
                <Tag color={getCreditLevelColor(details.previousLevel)}>
                  {getCreditLevelText(details.previousLevel)}
                </Tag>
                →
                <Tag color={getCreditLevelColor(details.newLevel)}>
                  {getCreditLevelText(details.newLevel)}
                </Tag>
              </div>
            )}
            {details.reason && (
              <div style={{ fontSize: '12px', color: '#666' }}>
                原因: {details.reason}
              </div>
            )}
          </Space>
        );
      },
    },
  ];

  if (!customer) return null;

  return (
    <Modal
      title={
        <Space>
          <EditOutlined />
          <span>调整信用等级 - {customer.name}</span>
        </Space>
      }
      open={visible}
      onCancel={handleCancel}
      width={800}
      footer={[
        <Button key="cancel" onClick={handleCancel}>
          取消
        </Button>,
        <Button
          key="submit"
          type="primary"
          loading={loading}
          disabled={!canAdjustCredit}
          onClick={() => form.submit()}
        >
          提交申请
        </Button>,
      ]}
    >
      <div style={{ marginBottom: 16 }}>
        {!canAdjustCredit && (
          <Alert
            message="权限不足"
            description="您没有调整客户信用等级的权限，请联系管理员。"
            type="warning"
            showIcon
            style={{ marginBottom: 16 }}
          />
        )}

        <Card title="当前信用信息" size="small" style={{ marginBottom: 16 }}>
          <Row gutter={16}>
            <Col span={12}>
              <Descriptions column={1} size="small">
                <Descriptions.Item label="客户名称">
                  {customer.name}
                </Descriptions.Item>
                <Descriptions.Item label="当前信用等级">
                  <Tag color={getCreditLevelColor(customer.creditLevel)}>
                    {getCreditLevelText(customer.creditLevel)}
                  </Tag>
                </Descriptions.Item>
                <Descriptions.Item label="当前信用分">
                  {customer.creditScore}
                </Descriptions.Item>
              </Descriptions>
            </Col>
            <Col span={12}>
              <Descriptions column={1} size="small">
                <Descriptions.Item label="付款条件">
                  {customer.paymentTerms}
                </Descriptions.Item>
                <Descriptions.Item label="最后更新">
                  {formatDate(customer.lastUpdated)}
                </Descriptions.Item>
                <Descriptions.Item label="风险指标">
                  {customer.riskIndicators.length > 0 ? (
                    <Space wrap>
                      {customer.riskIndicators.slice(0, 2).map((indicator, index) => (
                        <Tag key={index} color="orange">
                          {indicator.type}
                        </Tag>
                      ))}
                      {customer.riskIndicators.length > 2 && (
                        <Tag>+{customer.riskIndicators.length - 2}</Tag>
                      )}
                    </Space>
                  ) : (
                    <Tag color="green">无风险</Tag>
                  )}
                </Descriptions.Item>
              </Descriptions>
            </Col>
          </Row>
        </Card>

        <Form
          form={form}
          layout="vertical"
          onFinish={handleSubmit}
          disabled={!canAdjustCredit}
        >
          <Row gutter={16}>
            <Col span={12}>
              <Form.Item
                name="creditLevel"
                label="新信用等级"
                rules={[
                  { required: true, message: '请选择新的信用等级' },
                  {
                    validator: (_, value) => {
                      if (value === customer.creditLevel) {
                        return Promise.reject(new Error('新等级不能与当前等级相同'));
                      }
                      return Promise.resolve();
                    },
                  },
                ]}
              >
                <Select placeholder="选择信用等级">
                  <Option value={CreditLevel.EXCELLENT}>
                    <Tag color={getCreditLevelColor(CreditLevel.EXCELLENT)}>
                      优秀
                    </Tag>
                  </Option>
                  <Option value={CreditLevel.GOOD}>
                    <Tag color={getCreditLevelColor(CreditLevel.GOOD)}>
                      良好
                    </Tag>
                  </Option>
                  <Option value={CreditLevel.FAIR}>
                    <Tag color={getCreditLevelColor(CreditLevel.FAIR)}>
                      一般
                    </Tag>
                  </Option>
                  <Option value={CreditLevel.POOR}>
                    <Tag color={getCreditLevelColor(CreditLevel.POOR)}>
                      较差
                    </Tag>
                  </Option>
                  <Option value={CreditLevel.VERY_POOR}>
                    <Tag color={getCreditLevelColor(CreditLevel.VERY_POOR)}>
                      很差
                    </Tag>
                  </Option>
                </Select>
              </Form.Item>
            </Col>
            <Col span={12}>
              <Form.Item
                name="creditScore"
                label="新信用分 (可选)"
                rules={[
                  { type: 'string', pattern: /^\d+$/, message: '请输入有效的数字' },
                  {
                    validator: (_, value) => {
                      if (value && (parseInt(value) < 0 || parseInt(value) > 1000)) {
                        return Promise.reject(new Error('信用分必须在0-1000之间'));
                      }
                      return Promise.resolve();
                    },
                  },
                ]}
              >
                <Input
                  type="number"
                  placeholder="输入新的信用分"
                  min={0}
                  max={1000}
                />
              </Form.Item>
            </Col>
          </Row>

          <Form.Item
            name="reason"
            label="调整原因"
            rules={[
              { required: true, message: '请输入调整原因' },
              { min: 10, message: '调整原因至少需要10个字符' },
              { max: 500, message: '调整原因不能超过500个字符' },
            ]}
          >
            <TextArea
              rows={4}
              placeholder="请详细说明调整原因，包括相关的业务背景、风险评估等..."
              showCount
              maxLength={500}
            />
          </Form.Item>

          <Form.Item
            name="effectiveDate"
            label="生效日期 (可选)"
            tooltip="如不指定，将立即生效"
          >
            <DatePicker
              style={{ width: '100%' }}
              placeholder="选择生效日期"
              disabledDate={(current) => current && current.valueOf() < Date.now()}
            />
          </Form.Item>
        </Form>

        <Card
          title={
            <Space>
              <HistoryOutlined />
              <span>操作历史</span>
            </Space>
          }
          size="small"
          style={{ marginTop: 16 }}
        >
          <Spin spinning={logsLoading}>
            <Table
              columns={logColumns}
              dataSource={operationLogs}
              size="small"
              pagination={{
                pageSize: 5,
                showSizeChanger: false,
                showQuickJumper: false,
              }}
              rowKey="id"
              locale={{
                emptyText: '暂无操作记录',
              }}
            />
          </Spin>
        </Card>
      </div>
    </Modal>
  );
};

export default CreditAdjustmentModal;