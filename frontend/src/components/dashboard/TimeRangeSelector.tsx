import React from 'react';
import { Select, DatePicker, Space, Button } from 'antd';
import { CalendarOutlined } from '@ant-design/icons';
import dayjs, { Dayjs } from 'dayjs';
import { TimeRange } from '../../types/common';

const { RangePicker } = DatePicker;
const { Option } = Select;

export interface TimeRangeSelectorProps {
  value: TimeRange;
  onChange: (timeRange: TimeRange) => void;
  presets?: Array<{
    label: string;
    value: string;
    range: () => TimeRange;
  }>;
  allowCustom?: boolean;
  size?: 'small' | 'middle' | 'large';
}

const defaultPresets = [
  {
    label: '今天',
    value: 'today',
    range: () => ({
      start: dayjs().startOf('day').toDate(),
      end: dayjs().endOf('day').toDate(),
    }),
  },
  {
    label: '昨天',
    value: 'yesterday',
    range: () => ({
      start: dayjs().subtract(1, 'day').startOf('day').toDate(),
      end: dayjs().subtract(1, 'day').endOf('day').toDate(),
    }),
  },
  {
    label: '最近7天',
    value: 'last7days',
    range: () => ({
      start: dayjs().subtract(6, 'day').startOf('day').toDate(),
      end: dayjs().endOf('day').toDate(),
    }),
  },
  {
    label: '最近30天',
    value: 'last30days',
    range: () => ({
      start: dayjs().subtract(29, 'day').startOf('day').toDate(),
      end: dayjs().endOf('day').toDate(),
    }),
  },
  {
    label: '本月',
    value: 'thisMonth',
    range: () => ({
      start: dayjs().startOf('month').toDate(),
      end: dayjs().endOf('month').toDate(),
    }),
  },
  {
    label: '上月',
    value: 'lastMonth',
    range: () => ({
      start: dayjs().subtract(1, 'month').startOf('month').toDate(),
      end: dayjs().subtract(1, 'month').endOf('month').toDate(),
    }),
  },
];

const TimeRangeSelector: React.FC<TimeRangeSelectorProps> = ({
  value,
  onChange,
  presets = defaultPresets,
  allowCustom = true,
  size = 'middle',
}) => {
  const [selectedPreset, setSelectedPreset] = React.useState<string>('');
  const [showCustomRange, setShowCustomRange] = React.useState(false);

  // Check if current value matches any preset
  React.useEffect(() => {
    const matchingPreset = presets.find(preset => {
      const presetRange = preset.range();
      return (
        Math.abs(value.start.getTime() - presetRange.start.getTime()) < 1000 &&
        Math.abs(value.end.getTime() - presetRange.end.getTime()) < 1000
      );
    });
    
    if (matchingPreset) {
      setSelectedPreset(matchingPreset.value);
      setShowCustomRange(false);
    } else {
      setSelectedPreset('custom');
      setShowCustomRange(allowCustom);
    }
  }, [value, presets, allowCustom]);

  const handlePresetChange = (presetValue: string) => {
    if (presetValue === 'custom') {
      setShowCustomRange(true);
      setSelectedPreset('custom');
      return;
    }

    const preset = presets.find(p => p.value === presetValue);
    if (preset) {
      const newRange = preset.range();
      onChange(newRange);
      setSelectedPreset(presetValue);
      setShowCustomRange(false);
    }
  };

  const handleCustomRangeChange = (dates: [Dayjs | null, Dayjs | null] | null) => {
    if (dates && dates[0] && dates[1]) {
      const newRange: TimeRange = {
        start: dates[0].startOf('day').toDate(),
        end: dates[1].endOf('day').toDate(),
      };
      onChange(newRange);
    }
  };

  const handleQuickSelect = (preset: typeof defaultPresets[0]) => {
    const newRange = preset.range();
    onChange(newRange);
  };

  return (
    <Space size="middle">
      <Select
        value={selectedPreset}
        onChange={handlePresetChange}
        style={{ width: 120 }}
        size={size}
        placeholder="选择时间"
      >
        {presets.map(preset => (
          <Option key={preset.value} value={preset.value}>
            {preset.label}
          </Option>
        ))}
        {allowCustom && (
          <Option value="custom">自定义</Option>
        )}
      </Select>

      {showCustomRange && (
        <RangePicker
          value={[dayjs(value.start), dayjs(value.end)]}
          onChange={handleCustomRangeChange}
          size={size}
          format="YYYY-MM-DD"
          allowClear={false}
        />
      )}

      {!showCustomRange && (
        <Space size="small">
          {presets.slice(0, 4).map(preset => (
            <Button
              key={preset.value}
              type={selectedPreset === preset.value ? 'primary' : 'default'}
              size="small"
              onClick={() => handleQuickSelect(preset)}
            >
              {preset.label}
            </Button>
          ))}
        </Space>
      )}

      <Button
        icon={<CalendarOutlined />}
        size={size}
        onClick={() => setShowCustomRange(!showCustomRange)}
        type={showCustomRange ? 'primary' : 'default'}
      >
        {showCustomRange ? '快速选择' : '自定义'}
      </Button>
    </Space>
  );
};

export default TimeRangeSelector;