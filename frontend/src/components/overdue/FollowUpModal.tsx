import React, { useState, useEffect } from 'react';
import {
  Modal,
  Form,
  Input,
  Select,
  DatePicker,
  Button,
  Space,
  Typography,
  Card,
  Row,
  Col,
  Tag,
  message,
  Alert,
  Divider,
  Tooltip,
} from 'antd';
import {
  PhoneOutlined,
  MailOutlined,
  MessageOutlined,
  UserOutlined,
  InfoCircleOutlined,
  CheckCircleOutlined,
  ExclamationCircleOutlined,
} from '@ant-design/icons';
import dayjs from 'dayjs';
import { OverdueCustomer, FollowUpMethod, FollowUpRequest } from '../../types/overdue';
import { formatCurrency, formatDate } from '../../utils/dateUtils';

const { TextArea } = Input;
const { Option } = Select;
const { Text } = Typography;

interface FollowUpModalProps {
  visible: boolean;
  customer: OverdueCustomer | null;
  onSubmit: (followUp: FollowUpRequest) => Promise<void>;
  onClose: () => void;
  loading?: boolean;
}

const FollowUpModal: React.FC<FollowUpModalProps> = ({
  visible,
  customer,
  onSubmit,
  onClose,
  loading = false,
}) => {
  const [form] = Form.useForm();
  const [submitting, setSubmitting] = useState(false);
  const [isUrgent, setIsUrgent] = useState(false);

  const followUpMethods = [
    { 
      value: FollowUpMethod.PHONE, 
      label: '电话', 
      icon: <PhoneOutlined />,
      description: '直接电话沟通，效果最佳'
    },
    { 
      value: FollowUpMethod.EMAIL, 
      label: '邮件', 
      icon: <MailOutlined />,
      description: '正式书面沟通，留存记录'
    },
    { 
      value: FollowUpMethod.SMS, 
      label: '短信', 
      icon: <MessageOutlined />,
      description: '快速提醒，适合简单通知'
    },
    { 
      value: FollowUpMethod.WECHAT, 
      label: '微信', 
      icon: <MessageOutlined />,
      description: '便捷沟通，客户接受度高'
    },
    { 
      value: FollowUpMethod.VISIT, 
      label: '上门拜访', 
      icon: <UserOutlined />,
      description: '面对面沟通，适合重要客户'
    },
    { 
      value: FollowUpMethod.LETTER, 
      label: '信函', 
      icon: <MailOutlined />,
      description: '正式催收函，法律效力强'
    },
  ];

  const followUpResults = [
    { value: '已承诺还款', label: '已承诺还款', color: 'green' },
    { value: '部分还款', label: '部分还款', color: 'blue' },
    { value: '申请延期', label: '申请延期', color: 'orange' },
    { value: '需要协商', label: '需要协商', color: 'purple' },
    { value: '拒绝还款', label: '拒绝还款', color: 'red' },
    { value: '无法联系', label: '无法联系', color: 'gray' },
    { value: '其他', label: '其他', color: 'default' },
  ];

  // Check if follow-up is urgent (over 24 hours since last follow-up)
  useEffect(() => {
    if (customer) {
      const now = new Date();
      const lastFollowUp = customer.lastFollowUp ? new Date(customer.lastFollowUp) : null;
      
      if (!lastFollowUp) {
        setIsUrgent(true);
      } else {
        const hoursDiff = (now.getTime() - lastFollowUp.getTime()) / (1000 * 60 * 60);
        setIsUrgent(hoursDiff > 24);
      }
    }
  }, [customer]);

  // Reset form when modal opens
  useEffect(() => {
    if (visible && customer) {
      form.resetFields();
    }
  }, [visible, customer, form]);

  const handleSubmit = async () => {
    if (!customer) return;

    try {
      const values = await form.validateFields();
      setSubmitting(true);

      // Enhanced validation
      if (!values.content || values.content.trim().length < 10) {
        message.error('跟进内容至少需要10个字符');
        return;
      }

      if (!values.result) {
        message.error('请选择跟进结果');
        return;
      }

      // Validate next follow-up time based on result
      if (['已承诺还款', '申请延期', '需要协商'].includes(values.result) && !values.nextFollowUp) {
        message.warning('该跟进结果建议设置下次跟进时间');
      }

      const followUpRequest: FollowUpRequest = {
        customerId: customer.customer.id,
        method: values.method,
        content: values.content.trim(),
        customerFeedback: values.customerFeedback?.trim(),
        result: values.result,
        nextFollowUp: values.nextFollowUp ? values.nextFollowUp.toDate() : undefined,
      };

      await onSubmit(followUpRequest);
      message.success('跟进记录提交成功，客户状态已更新');
      form.resetFields();
      onClose();
    } catch (error) {
      console.error('Submit follow-up failed:', error);
      if (error instanceof Error) {
        message.error(`提交失败：${error.message}`);
      } else {
        message.error('提交失败，请重试');
      }
    } finally {
      setSubmitting(false);
    }
  };

  const handleCancel = () => {
    form.resetFields();
    onClose();
  };

  if (!customer) return null;

  return (
    <Modal
      title={
        <Space>
          <span>客户跟进记录</span>
          {isUrgent && (
            <Tooltip title="该客户超过24小时未跟进，请优先处理">
              <Tag color="red" icon={<ExclamationCircleOutlined />}>
                紧急
              </Tag>
            </Tooltip>
          )}
        </Space>
      }
      open={visible}
      onCancel={handleCancel}
      width={900}
      maskClosable={false}
      footer={[
        <Button key="cancel" onClick={handleCancel} disabled={submitting}>
          取消
        </Button>,
        <Button
          key="submit"
          type="primary"
          loading={submitting || loading}
          onClick={handleSubmit}
          icon={<CheckCircleOutlined />}
        >
          提交跟进记录
        </Button>,
      ]}
    >
      {/* Urgent Alert */}
      {isUrgent && (
        <Alert
          message="紧急提醒"
          description={
            customer.lastFollowUp 
              ? `该客户已超过24小时未跟进，上次跟进时间：${formatDate(customer.lastFollowUp)}`
              : '该客户尚未进行首次跟进，请立即处理'
          }
          type="warning"
          showIcon
          style={{ marginBottom: 16 }}
        />
      )}

      {/* Customer Information Card */}
      <Card size="small" style={{ marginBottom: 16 }}>
        <Row gutter={16}>
          <Col span={8}>
            <Space direction="vertical" size="small">
              <Text strong>客户信息</Text>
              <Text>姓名: {customer.customer.name}</Text>
              <Text>电话: {customer.customer.contactInfo?.phone || '未提供'}</Text>
              <Text>邮箱: {customer.customer.contactInfo?.email || '未提供'}</Text>
            </Space>
          </Col>
          <Col span={8}>
            <Space direction="vertical" size="small">
              <Text strong>逾期情况</Text>
              <Text>逾期金额: <span style={{ color: '#ff4d4f', fontWeight: 'bold' }}>
                {formatCurrency(customer.overdueAmount)}
              </span></Text>
              <Text>逾期天数: <Tag color="red">{customer.overdueDays}天</Tag></Text>
              <Text>风险等级: <Tag color="orange">{customer.warningLevel}</Tag></Text>
            </Space>
          </Col>
          <Col span={8}>
            <Space direction="vertical" size="small">
              <Text strong>跟进状态</Text>
              <Text>上次跟进: {customer.lastFollowUp ? formatDate(customer.lastFollowUp) : '未跟进'}</Text>
              <Text>下次跟进: {customer.nextFollowUp ? formatDate(customer.nextFollowUp) : '未安排'}</Text>
              <Text>跟进次数: <Tag color="blue">{customer.followUpRecords.length}次</Tag></Text>
            </Space>
          </Col>
        </Row>
      </Card>

      {/* Follow-up Form */}
      <Form
        form={form}
        layout="vertical"
        initialValues={{
          method: FollowUpMethod.PHONE,
        }}
      >
        <Row gutter={16}>
          <Col span={12}>
            <Form.Item
              name="method"
              label={
                <Space>
                  <span>跟进方式</span>
                  <Tooltip title="选择合适的跟进方式，不同方式有不同的效果">
                    <InfoCircleOutlined style={{ color: '#1890ff' }} />
                  </Tooltip>
                </Space>
              }
              rules={[{ required: true, message: '请选择跟进方式' }]}
            >
              <Select 
                placeholder="选择跟进方式"
              >
                {followUpMethods.map((method) => (
                  <Option key={method.value} value={method.value}>
                    <div>
                      <Space>
                        {method.icon}
                        {method.label}
                      </Space>
                      <div style={{ fontSize: '12px', color: '#666', marginTop: 2 }}>
                        {method.description}
                      </div>
                    </div>
                  </Option>
                ))}
              </Select>
            </Form.Item>
          </Col>
          <Col span={12}>
            <Form.Item
              name="nextFollowUp"
              label={
                <Space>
                  <span>下次跟进时间</span>
                  <Tooltip title="建议根据跟进结果合理安排下次跟进时间">
                    <InfoCircleOutlined style={{ color: '#1890ff' }} />
                  </Tooltip>
                </Space>
              }
            >
              <DatePicker
                showTime
                placeholder="选择下次跟进时间"
                style={{ width: '100%' }}
                disabledDate={(current) => current && current < dayjs().startOf('day')}
                showNow={false}
              />
            </Form.Item>
          </Col>
        </Row>

        <Form.Item
          name="content"
          label={
            <Space>
              <span>跟进内容</span>
              <span style={{ color: '#ff4d4f' }}>*</span>
              <Tooltip title="详细记录本次跟进的具体内容，包括沟通要点、客户态度等">
                <InfoCircleOutlined style={{ color: '#1890ff' }} />
              </Tooltip>
            </Space>
          }
          rules={[
            { required: true, message: '请输入跟进内容' },
            { min: 10, message: '跟进内容至少需要10个字符' },
            { max: 500, message: '跟进内容不能超过500个字符' },
            {
              validator: (_, value) => {
                if (value && value.trim().length < 10) {
                  return Promise.reject(new Error('跟进内容不能只包含空格'));
                }
                return Promise.resolve();
              },
            },
          ]}
        >
          <TextArea
            rows={4}
            placeholder="请详细描述本次跟进的具体内容、沟通要点、客户态度等..."
            maxLength={500}
            showCount
          />
        </Form.Item>

        <Form.Item
          name="customerFeedback"
          label={
            <Space>
              <span>客户反馈</span>
              <Tooltip title="记录客户的具体反馈、态度、承诺等重要信息">
                <InfoCircleOutlined style={{ color: '#1890ff' }} />
              </Tooltip>
            </Space>
          }
          rules={[
            { max: 300, message: '客户反馈不能超过300个字符' },
          ]}
        >
          <TextArea
            rows={3}
            placeholder="记录客户的反馈、态度、承诺、困难等..."
            maxLength={300}
            showCount
          />
        </Form.Item>

        <Form.Item
          name="result"
          label={
            <Space>
              <span>跟进结果</span>
              <span style={{ color: '#ff4d4f' }}>*</span>
              <Tooltip title="选择本次跟进的结果，将影响客户状态更新">
                <InfoCircleOutlined style={{ color: '#1890ff' }} />
              </Tooltip>
            </Space>
          }
          rules={[{ required: true, message: '请选择跟进结果' }]}
        >
          <Select placeholder="选择跟进结果">
            {followUpResults.map((result) => (
              <Option key={result.value} value={result.value}>
                <Tag color={result.color}>{result.label}</Tag>
              </Option>
            ))}
          </Select>
        </Form.Item>
      </Form>

      <Divider />

      {/* Follow-up Guidelines */}
      <Card size="small" style={{ marginBottom: 16, backgroundColor: '#f6ffed' }}>
        <Space direction="vertical" size="small">
          <Text strong style={{ color: '#52c41a' }}>
            <InfoCircleOutlined /> 跟进指南
          </Text>
          <Text style={{ fontSize: '12px' }}>
            • 电话跟进：直接有效，建议优先使用，记录通话时长和关键信息
          </Text>
          <Text style={{ fontSize: '12px' }}>
            • 承诺还款：需设置具体的还款时间和金额，并安排后续跟进
          </Text>
          <Text style={{ fontSize: '12px' }}>
            • 拒绝还款：了解拒绝原因，评估是否需要升级处理或法务介入
          </Text>
          <Text style={{ fontSize: '12px' }}>
            • 无法联系：尝试多种联系方式，记录尝试时间和方式
          </Text>
        </Space>
      </Card>

      {/* Recent Follow-up History */}
      {customer.followUpRecords.length > 0 && (
        <Card 
          size="small" 
          title={
            <Space>
              <span>最近跟进记录</span>
              <Tag color="blue">{customer.followUpRecords.length}条记录</Tag>
            </Space>
          } 
          style={{ marginTop: 16 }}
        >
          <div style={{ maxHeight: 250, overflowY: 'auto' }}>
            {customer.followUpRecords
              .sort((a, b) => new Date(b.createdAt).getTime() - new Date(a.createdAt).getTime())
              .slice(0, 5)
              .map((record, index) => (
                <Card key={record.id} size="small" style={{ marginBottom: 8 }}>
                  <Row>
                    <Col span={24}>
                      <Space style={{ width: '100%', justifyContent: 'space-between' }}>
                        <Space>
                          <Tag color="blue">{record.method}</Tag>
                          <Text style={{ fontSize: '12px', color: '#666' }}>
                            {formatDate(record.createdAt)} - {record.userName}
                          </Text>
                          {index === 0 && (
                            <Tag color="green">最新</Tag>
                          )}
                        </Space>
                        <Tag color={
                          record.result === '已承诺还款' ? 'green' :
                          record.result === '拒绝还款' ? 'red' :
                          record.result === '无法联系' ? 'gray' : 'orange'
                        }>
                          {record.result}
                        </Tag>
                      </Space>
                    </Col>
                  </Row>
                  <div style={{ marginTop: 8 }}>
                    <Text style={{ fontSize: '12px' }}>{record.content}</Text>
                  </div>
                  {record.customerFeedback && (
                    <div style={{ 
                      marginTop: 6, 
                      padding: '6px 10px', 
                      backgroundColor: '#f0f9ff', 
                      borderLeft: '3px solid #1890ff',
                      borderRadius: 4 
                    }}>
                      <Text style={{ fontSize: '12px', color: '#1890ff' }}>
                        💬 客户反馈: {record.customerFeedback}
                      </Text>
                    </div>
                  )}
                  {record.nextFollowUp && (
                    <div style={{ marginTop: 4 }}>
                      <Text style={{ fontSize: '11px', color: '#999' }}>
                        📅 计划下次跟进: {formatDate(record.nextFollowUp)}
                      </Text>
                    </div>
                  )}
                </Card>
              ))}
            {customer.followUpRecords.length > 5 && (
              <div style={{ textAlign: 'center', padding: '8px' }}>
                <Text style={{ fontSize: '12px', color: '#999' }}>
                  还有 {customer.followUpRecords.length - 5} 条历史记录...
                </Text>
              </div>
            )}
          </div>
        </Card>
      )}

      {customer.followUpRecords.length === 0 && (
        <Card size="small" style={{ marginTop: 16, textAlign: 'center' }}>
          <Text style={{ color: '#999' }}>
            该客户暂无跟进记录，这是首次跟进
          </Text>
        </Card>
      )}
    </Modal>
  );
};

export default FollowUpModal;