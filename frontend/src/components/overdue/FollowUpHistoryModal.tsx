import React from 'react';
import {
  Modal,
  Timeline,
  Card,
  Space,
  Typography,
  Tag,
  Empty,
  Row,
  Col,
} from 'antd';
import {
  PhoneOutlined,
  MailOutlined,
  MessageOutlined,
  UserOutlined,
  ClockCircleOutlined,
} from '@ant-design/icons';
import { OverdueCustomer, FollowUpMethod, FollowUpRecord } from '../../types/overdue';
import { formatDate, formatCurrency } from '../../utils/dateUtils';

const { Text } = Typography;

interface FollowUpHistoryModalProps {
  visible: boolean;
  customer: OverdueCustomer | null;
  onClose: () => void;
}

const FollowUpHistoryModal: React.FC<FollowUpHistoryModalProps> = ({
  visible,
  customer,
  onClose,
}) => {
  const getFollowUpMethodIcon = (method: FollowUpMethod) => {
    switch (method) {
      case FollowUpMethod.PHONE:
        return <PhoneOutlined style={{ color: '#1890ff' }} />;
      case FollowUpMethod.EMAIL:
        return <MailOutlined style={{ color: '#52c41a' }} />;
      case FollowUpMethod.SMS:
        return <MessageOutlined style={{ color: '#faad14' }} />;
      case FollowUpMethod.WECHAT:
        return <MessageOutlined style={{ color: '#52c41a' }} />;
      case FollowUpMethod.VISIT:
        return <UserOutlined style={{ color: '#722ed1' }} />;
      case FollowUpMethod.LETTER:
        return <MailOutlined style={{ color: '#eb2f96' }} />;
      default:
        return <ClockCircleOutlined />;
    }
  };

  const getResultColor = (result: string): string => {
    if (result.includes('承诺') || result.includes('还款')) return 'green';
    if (result.includes('拒绝') || result.includes('无法联系')) return 'red';
    if (result.includes('协商') || result.includes('延期')) return 'orange';
    return 'blue';
  };

  const getMethodLabel = (method: FollowUpMethod): string => {
    const labels = {
      [FollowUpMethod.PHONE]: '电话',
      [FollowUpMethod.EMAIL]: '邮件',
      [FollowUpMethod.SMS]: '短信',
      [FollowUpMethod.WECHAT]: '微信',
      [FollowUpMethod.VISIT]: '上门拜访',
      [FollowUpMethod.LETTER]: '信函',
    };
    return labels[method] || method;
  };

  if (!customer) return null;

  const sortedRecords = [...customer.followUpRecords].sort(
    (a, b) => new Date(b.createdAt).getTime() - new Date(a.createdAt).getTime()
  );

  return (
    <Modal
      title={`${customer.customer.name} - 跟进历史记录`}
      open={visible}
      onCancel={onClose}
      width={900}
      footer={null}
    >
      {/* Customer Summary */}
      <Card size="small" style={{ marginBottom: 16 }}>
        <Row gutter={16}>
          <Col span={8}>
            <Space direction="vertical" size="small">
              <Text strong>客户信息</Text>
              <Text>姓名: {customer.customer.name}</Text>
              <Text>ID: {customer.customer.id}</Text>
              <Text>电话: {customer.customer.contactInfo?.phone}</Text>
            </Space>
          </Col>
          <Col span={8}>
            <Space direction="vertical" size="small">
              <Text strong>逾期情况</Text>
              <Text>逾期金额: <span style={{ color: '#ff4d4f', fontWeight: 'bold' }}>
                {formatCurrency(customer.overdueAmount)}
              </span></Text>
              <Text>逾期天数: <Tag color="red">{customer.overdueDays}天</Tag></Text>
            </Space>
          </Col>
          <Col span={8}>
            <Space direction="vertical" size="small">
              <Text strong>跟进统计</Text>
              <Text>总跟进次数: {customer.followUpRecords.length}</Text>
              <Text>负责人: {customer.assignedTo || '未分配'}</Text>
              <Text>风险等级: <Tag color="orange">{customer.warningLevel}</Tag></Text>
            </Space>
          </Col>
        </Row>
      </Card>

      {/* Follow-up Timeline */}
      <div style={{ maxHeight: 600, overflowY: 'auto' }}>
        {sortedRecords.length > 0 ? (
          <Timeline mode="left">
            {sortedRecords.map((record: FollowUpRecord) => (
              <Timeline.Item
                key={record.id}
                dot={getFollowUpMethodIcon(record.method)}
                label={
                  <Space direction="vertical" size="small">
                    <Text strong style={{ fontSize: '12px' }}>
                      {formatDate(record.createdAt)}
                    </Text>
                    <Text style={{ fontSize: '11px', color: '#666' }}>
                      {record.userName}
                    </Text>
                  </Space>
                }
              >
                <Card size="small" style={{ marginBottom: 8 }}>
                  <Space direction="vertical" size="small" style={{ width: '100%' }}>
                    {/* Header */}
                    <Row justify="space-between" align="middle">
                      <Col>
                        <Space>
                          <Tag color="blue">{getMethodLabel(record.method)}</Tag>
                          <Tag color={getResultColor(record.result)}>
                            {record.result}
                          </Tag>
                        </Space>
                      </Col>
                      <Col>
                        {record.nextFollowUp && (
                          <Space>
                            <ClockCircleOutlined style={{ color: '#faad14' }} />
                            <Text style={{ fontSize: '12px', color: '#666' }}>
                              下次: {formatDate(record.nextFollowUp)}
                            </Text>
                          </Space>
                        )}
                      </Col>
                    </Row>

                    {/* Content */}
                    <div>
                      <Text strong style={{ fontSize: '13px' }}>跟进内容:</Text>
                      <div style={{ 
                        marginTop: 4, 
                        padding: '8px 12px', 
                        backgroundColor: '#f8f9fa', 
                        borderRadius: 4,
                        border: '1px solid #e9ecef'
                      }}>
                        <Text style={{ fontSize: '13px' }}>{record.content}</Text>
                      </div>
                    </div>

                    {/* Customer Feedback */}
                    {record.customerFeedback && (
                      <div>
                        <Text strong style={{ fontSize: '13px' }}>客户反馈:</Text>
                        <div style={{ 
                          marginTop: 4, 
                          padding: '8px 12px', 
                          backgroundColor: '#fff7e6', 
                          borderRadius: 4,
                          border: '1px solid #ffd591'
                        }}>
                          <Text style={{ fontSize: '13px', fontStyle: 'italic' }}>
                            {record.customerFeedback}
                          </Text>
                        </div>
                      </div>
                    )}

                    {/* Status and Update Time */}
                    <Row justify="space-between" align="middle">
                      <Col>
                        <Tag color="default" style={{ fontSize: '11px' }}>
                          {record.status}
                        </Tag>
                      </Col>
                      <Col>
                        <Text style={{ fontSize: '11px', color: '#999' }}>
                          更新时间: {formatDate(record.updatedAt)}
                        </Text>
                      </Col>
                    </Row>
                  </Space>
                </Card>
              </Timeline.Item>
            ))}
          </Timeline>
        ) : (
          <Empty
            description="暂无跟进记录"
            image={Empty.PRESENTED_IMAGE_SIMPLE}
          />
        )}
      </div>
    </Modal>
  );
};

export default FollowUpHistoryModal;