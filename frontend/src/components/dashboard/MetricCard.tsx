import React from 'react';
import { Card, Statistic, Typography, Space } from 'antd';
import { ArrowUpOutlined, ArrowDownOutlined } from '@ant-design/icons';

const { Text } = Typography;

export interface MetricCardProps {
  title: string;
  value: number;
  trend?: number;
  unit?: string;
  prefix?: React.ReactNode;
  suffix?: React.ReactNode;
  loading?: boolean;
  onClick?: () => void;
  formatter?: (value: number) => string;
}

const MetricCard: React.FC<MetricCardProps> = ({
  title,
  value,
  trend,
  unit,
  prefix,
  suffix,
  loading = false,
  onClick,
  formatter,
}) => {


  const getTrendColor = (trendValue?: number) => {
    if (!trendValue) return undefined;
    return trendValue > 0 ? '#52c41a' : '#ff4d4f';
  };

  const getTrendIcon = (trendValue?: number) => {
    if (!trendValue) return null;
    return trendValue > 0 ? <ArrowUpOutlined /> : <ArrowDownOutlined />;
  };

  return (
    <Card
      hoverable={!!onClick}
      loading={loading}
      onClick={onClick}
      style={{ cursor: onClick ? 'pointer' : 'default' }}
      bodyStyle={{ padding: '20px' }}
    >
      <Statistic
        title={title}
        value={formatter ? formatter(value) : value}
        precision={formatter ? undefined : 0}
        prefix={prefix}
        suffix={
          <Space>
            {suffix || unit}
            {trend !== undefined && (
              <Text
                style={{
                  color: getTrendColor(trend),
                  fontSize: '14px',
                  fontWeight: 'normal',
                }}
              >
                {getTrendIcon(trend)} {Math.abs(trend).toFixed(1)}%
              </Text>
            )}
          </Space>
        }
        valueStyle={{
          fontSize: '28px',
          fontWeight: 'bold',
        }}
      />
    </Card>
  );
};

export default MetricCard;