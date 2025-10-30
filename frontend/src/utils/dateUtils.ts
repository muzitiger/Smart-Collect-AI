import dayjs from 'dayjs';
import 'dayjs/locale/zh-cn';
import relativeTime from 'dayjs/plugin/relativeTime';

dayjs.locale('zh-cn');
dayjs.extend(relativeTime);

export const formatDate = (date: Date | string | number): string => {
  return dayjs(date).format('YYYY-MM-DD HH:mm');
};

export const formatDateShort = (date: Date | string | number): string => {
  return dayjs(date).format('MM-DD');
};

export const formatRelativeTime = (date: Date | string | number): string => {
  return dayjs(date).fromNow();
};

export const formatDateRange = (startDate: Date | string | number, endDate: Date | string | number): string => {
  const start = dayjs(startDate);
  const end = dayjs(endDate);
  
  if (start.year() === end.year()) {
    return `${start.format('MM-DD')} - ${end.format('MM-DD')}`;
  }
  
  return `${start.format('YYYY-MM-DD')} - ${end.format('YYYY-MM-DD')}`;
};

export const isToday = (date: Date | string | number): boolean => {
  return dayjs(date).isSame(dayjs(), 'day');
};

export const isYesterday = (date: Date | string | number): boolean => {
  return dayjs(date).isSame(dayjs().subtract(1, 'day'), 'day');
};

export const getDaysAgo = (date: Date | string | number): number => {
  return dayjs().diff(dayjs(date), 'day');
};

export const formatCurrency = (amount: number): string => {
  return new Intl.NumberFormat('zh-CN', {
    style: 'currency',
    currency: 'CNY',
    minimumFractionDigits: 2,
    maximumFractionDigits: 2,
  }).format(amount);
};