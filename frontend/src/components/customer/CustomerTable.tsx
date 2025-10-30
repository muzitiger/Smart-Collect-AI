import React, { useState } from 'react';
import {
  Table,
  Input,
  Select,
  Space,
  Tag,
  Button,
  Typography,
  Tooltip,
  Badge,
} from 'antd';
import {
  SearchOutlined,
  ArrowUpOutlined,
  ArrowDownOutlined,
  EyeOutlined,
} from '@ant-design/icons';
import type { ColumnsType, TablePaginationConfig } from 'antd/es/table';
import { Customer, CreditLevel, CustomerType, RiskLevel } from '../../types/customer';
import { formatDate } from '../../utils/dateUtils';

const { Text } = Typography;
const { Option } = Select;

export interface CustomerTableProps {
  customers: Customer[];
  loading?: boolean;
  pagination?: TablePaginationConfig;
  onSearch?: (value: string) => void;
  onFilter?: (filters: CustomerFilters) => void;
  onCustomerSelect?: (customer: Customer) => void;
  onPageChange?: (page: number, pageSize: number) => void;
  onSortChange?: (field: string, order: 'asc' | 'desc' | null) => void;
}

export interface CustomerFilters {
  creditLevel?: CreditLevel;
  customerType?: CustomerType;
  riskLevel?: RiskLevel;
}

const CustomerTable: React.FC<CustomerTableProps> = ({
  customers,
  loading = false,
  pagination,
  onSearch,
  onFilter,
  onCustomerSelect,
  onPageChange,
  onSortChange,
}) => {
  const [searchValue, setSearchValue] = useState('');
  const [filters, setFilters] = useState<CustomerFilters>({});

  const handleSearch = (value: string) => {
    setSearchValue(value);
    onSearch?.(value);
  };

  const handleFilterChange = (key: keyof CustomerFilters, value: any) => {
    const newFilters = { ...filters, [key]: value };
    setFilters(newFilters);
    onFilter?.(newFilters);
  };

  const getCreditLevelColor = (level: CreditLevel): string => {
    const colors = {
      [CreditLevel.EXCELLENT]: 'green',
      [CreditLevel.GOOD]: 'blue',
      [CreditLevel.FAIR]: 'orange',
      [CreditLevel.POOR]: 'red',
      [CreditLevel.VERY_POOR]: 'red',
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

  const getCustomerTypeText = (type: CustomerType): string => {
    const texts = {
      [CustomerType.INDIVIDUAL]: '个人',
      [CustomerType.ENTERPRISE]: '企业',
      [CustomerType.GOVERNMENT]: '政府',
    };
    return texts[type];
  };

  const getRiskLevelColor = (level: RiskLevel): string => {
    const colors = {
      [RiskLevel.LOW]: 'green',
      [RiskLevel.MEDIUM]: 'orange',
      [RiskLevel.HIGH]: 'red',
      [RiskLevel.CRITICAL]: 'red',
    };
    return colors[level];
  };

  const getRiskLevelText = (level: RiskLevel): string => {
    const texts = {
      [RiskLevel.LOW]: '低风险',
      [RiskLevel.MEDIUM]: '中风险',
      [RiskLevel.HIGH]: '高风险',
      [RiskLevel.CRITICAL]: '极高风险',
    };
    return texts[level];
  };

  // Mock function to simulate credit score trend (in real app, this would come from API)
  const getCreditScoreTrend = (customer: Customer): number => {
    // Simulate trend based on customer ID hash
    const hash = customer.id.split('').reduce((a, b) => a + b.charCodeAt(0), 0);
    return ((hash % 21) - 10) / 10; // Random trend between -1.0 and 1.0
  };

  const renderCreditScoreWithTrend = (score: number, customer: Customer) => {
    const trend = getCreditScoreTrend(customer);
    const trendColor = trend > 0 ? '#52c41a' : trend < 0 ? '#ff4d4f' : '#666';
    const TrendIcon = trend > 0 ? ArrowUpOutlined : ArrowDownOutlined;

    return (
      <Space>
        <Text strong style={{ fontSize: '16px' }}>
          {score}
        </Text>
        {trend !== 0 && (
          <Tooltip title={`较上月${trend > 0 ? '上升' : '下降'} ${Math.abs(trend * 10).toFixed(1)} 分`}>
            <Text style={{ color: trendColor, fontSize: '12px' }}>
              <TrendIcon style={{ marginRight: 2 }} />
              {Math.abs(trend * 10).toFixed(1)}
            </Text>
          </Tooltip>
        )}
      </Space>
    );
  };

  const columns: ColumnsType<Customer> = [
    {
      title: '客户名称',
      dataIndex: 'name',
      key: 'name',
      sorter: true,
      render: (name: string, record: Customer) => (
        <Space>
          <Text strong>{name}</Text>
          <Tag color="blue">{getCustomerTypeText(record.customerType)}</Tag>
        </Space>
      ),
    },
    {
      title: '信用等级',
      dataIndex: 'creditLevel',
      key: 'creditLevel',
      sorter: true,
      render: (level: CreditLevel) => (
        <Tag color={getCreditLevelColor(level)}>
          {getCreditLevelText(level)}
        </Tag>
      ),
    },
    {
      title: '信用分',
      dataIndex: 'creditScore',
      key: 'creditScore',
      sorter: true,
      render: (score: number, record: Customer) => 
        renderCreditScoreWithTrend(score, record),
    },
    {
      title: '付款条件',
      dataIndex: 'paymentTerms',
      key: 'paymentTerms',
      render: (terms: string) => <Text>{terms}</Text>,
    },
    {
      title: '风险指标',
      dataIndex: 'riskIndicators',
      key: 'riskIndicators',
      render: (indicators: any[]) => {
        if (!indicators || indicators.length === 0) {
          return <Tag color="green">无风险</Tag>;
        }
        
        const highestRisk = indicators.reduce((prev, current) => 
          prev.level > current.level ? prev : current
        );
        
        return (
          <Badge count={indicators.length}>
            <Tag color={getRiskLevelColor(highestRisk.level)}>
              {getRiskLevelText(highestRisk.level)}
            </Tag>
          </Badge>
        );
      },
    },
    {
      title: '最后更新',
      dataIndex: 'lastUpdated',
      key: 'lastUpdated',
      sorter: true,
      render: (date: Date) => (
        <Text type="secondary">{formatDate(date)}</Text>
      ),
    },
    {
      title: '操作',
      key: 'actions',
      render: (_, record: Customer) => (
        <Button
          type="link"
          icon={<EyeOutlined />}
          onClick={() => onCustomerSelect?.(record)}
        >
          查看详情
        </Button>
      ),
    },
  ];

  const handleTableChange = (
    paginationConfig: TablePaginationConfig,
    _filters: any,
    sorter: any
  ) => {
    // Handle pagination
    if (paginationConfig.current !== pagination?.current || 
        paginationConfig.pageSize !== pagination?.pageSize) {
      onPageChange?.(
        paginationConfig.current || 1,
        paginationConfig.pageSize || 10
      );
    }

    // Handle sorting
    if (sorter && sorter.field) {
      const order = sorter.order === 'ascend' ? 'asc' : 
                   sorter.order === 'descend' ? 'desc' : null;
      onSortChange?.(sorter.field, order);
    }
  };

  return (
    <div>
      {/* Search and Filter Controls */}
      <Space style={{ marginBottom: 16 }} wrap>
        <Input.Search
          placeholder="搜索客户名称、联系方式..."
          allowClear
          style={{ width: 300 }}
          onSearch={handleSearch}
          onChange={(e) => setSearchValue(e.target.value)}
          value={searchValue}
          prefix={<SearchOutlined />}
        />
        
        <Select
          placeholder="信用等级"
          allowClear
          style={{ width: 120 }}
          onChange={(value) => handleFilterChange('creditLevel', value)}
        >
          <Option value={CreditLevel.EXCELLENT}>优秀</Option>
          <Option value={CreditLevel.GOOD}>良好</Option>
          <Option value={CreditLevel.FAIR}>一般</Option>
          <Option value={CreditLevel.POOR}>较差</Option>
          <Option value={CreditLevel.VERY_POOR}>很差</Option>
        </Select>

        <Select
          placeholder="客户类型"
          allowClear
          style={{ width: 120 }}
          onChange={(value) => handleFilterChange('customerType', value)}
        >
          <Option value={CustomerType.INDIVIDUAL}>个人</Option>
          <Option value={CustomerType.ENTERPRISE}>企业</Option>
          <Option value={CustomerType.GOVERNMENT}>政府</Option>
        </Select>

        <Select
          placeholder="风险等级"
          allowClear
          style={{ width: 120 }}
          onChange={(value) => handleFilterChange('riskLevel', value)}
        >
          <Option value={RiskLevel.LOW}>低风险</Option>
          <Option value={RiskLevel.MEDIUM}>中风险</Option>
          <Option value={RiskLevel.HIGH}>高风险</Option>
          <Option value={RiskLevel.CRITICAL}>极高风险</Option>
        </Select>
      </Space>

      {/* Customer Table */}
      <Table
        columns={columns}
        dataSource={customers}
        loading={loading}
        pagination={pagination}
        onChange={handleTableChange}
        rowKey="id"
        scroll={{ x: 1200 }}
        expandable={{
          expandedRowRender: (record) => (
            <div style={{ padding: '16px 0' }}>
              <Space direction="vertical" size="small">
                <Text><strong>联系信息:</strong> {record.contactInfo.phone} | {record.contactInfo.email}</Text>
                <Text><strong>地址:</strong> {record.contactInfo.address}</Text>
                {record.businessInfo && (
                  <>
                    <Text><strong>注册号:</strong> {record.businessInfo.registrationNumber}</Text>
                    <Text><strong>行业:</strong> {record.businessInfo.industry}</Text>
                    {record.businessInfo.annualRevenue && (
                      <Text><strong>年收入:</strong> ¥{record.businessInfo.annualRevenue.toLocaleString()}</Text>
                    )}
                  </>
                )}
                {record.riskIndicators.length > 0 && (
                  <div>
                    <Text strong>风险指标详情:</Text>
                    <div style={{ marginTop: 8 }}>
                      {record.riskIndicators.map((indicator, index) => (
                        <Tag key={index} color={getRiskLevelColor(indicator.level)} style={{ marginBottom: 4 }}>
                          {indicator.description}
                        </Tag>
                      ))}
                    </div>
                  </div>
                )}
              </Space>
            </div>
          ),
          rowExpandable: () => true,
        }}
      />
    </div>
  );
};

export default CustomerTable;