import React, { useMemo } from 'react';
import { Card, Typography, Spin } from 'antd';
import ReactECharts from 'echarts-for-react';
import { TrendData } from '../../types/api';

const { Title } = Typography;

export interface ChartWidgetProps {
  title: string;
  data: TrendData[];
  loading?: boolean;
  height?: number;
  chartType?: 'line' | 'bar' | 'area';
  color?: string;
  showGrid?: boolean;
  showTooltip?: boolean;
  yAxisFormatter?: (value: number) => string;
}

const ChartWidget: React.FC<ChartWidgetProps> = ({
  title,
  data,
  loading = false,
  height = 300,
  chartType = 'line',
  color = '#1890ff',
  showGrid = true,
  showTooltip = true,
  yAxisFormatter,
}) => {
  const chartOptions = useMemo(() => {
    const formatValue = (value: number) => {
      if (yAxisFormatter) {
        return yAxisFormatter(value);
      }
      
      if (value >= 1000000) {
        return `${(value / 1000000).toFixed(1)}M`;
      }
      if (value >= 1000) {
        return `${(value / 1000).toFixed(1)}K`;
      }
      return value.toString();
    };

    const xAxisData = data.map(item => {
      const date = new Date(item.date);
      return `${date.getMonth() + 1}/${date.getDate()}`;
    });

    const seriesData = data.map(item => item.value);

    const baseSeriesConfig = {
      data: seriesData,
      type: chartType,
      smooth: chartType === 'line',
      itemStyle: {
        color: color,
      },
      lineStyle: chartType === 'line' ? {
        color: color,
        width: 2,
      } : undefined,
      areaStyle: chartType === 'area' ? {
        color: {
          type: 'linear',
          x: 0,
          y: 0,
          x2: 0,
          y2: 1,
          colorStops: [
            { offset: 0, color: color },
            { offset: 1, color: 'rgba(24, 144, 255, 0.1)' },
          ],
        },
      } : undefined,
    };

    return {
      tooltip: showTooltip ? {
        trigger: 'axis',
        formatter: (params: any) => {
          const param = params[0];
          return `${param.name}<br/>${param.seriesName}: ${formatValue(param.value)}`;
        },
      } : undefined,
      grid: showGrid ? {
        left: '3%',
        right: '4%',
        bottom: '3%',
        containLabel: true,
      } : undefined,
      xAxis: {
        type: 'category',
        data: xAxisData,
        axisLine: {
          lineStyle: {
            color: '#d9d9d9',
          },
        },
        axisLabel: {
          color: '#666',
        },
      },
      yAxis: {
        type: 'value',
        axisLine: {
          lineStyle: {
            color: '#d9d9d9',
          },
        },
        axisLabel: {
          color: '#666',
          formatter: formatValue,
        },
        splitLine: {
          lineStyle: {
            color: '#f0f0f0',
          },
        },
      },
      series: [
        {
          name: title,
          ...baseSeriesConfig,
        },
      ],
    };
  }, [data, chartType, color, showGrid, showTooltip, title, yAxisFormatter]);

  if (loading) {
    return (
      <Card>
        <Title level={4}>{title}</Title>
        <div style={{ height, display: 'flex', alignItems: 'center', justifyContent: 'center' }}>
          <Spin size="large" />
        </div>
      </Card>
    );
  }

  return (
    <Card>
      <Title level={4} style={{ marginBottom: 16 }}>
        {title}
      </Title>
      <ReactECharts
        option={chartOptions}
        style={{ height: `${height}px` }}
        opts={{ renderer: 'canvas' }}
      />
    </Card>
  );
};

export default ChartWidget;