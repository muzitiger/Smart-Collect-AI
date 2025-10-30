import React from 'react';
import { render, screen, fireEvent, waitFor } from '@testing-library/react';
import { message } from 'antd';
import FollowUpModal from '../FollowUpModal';
import { OverdueCustomer, FollowUpMethod, WarningLevel } from '../../../types/overdue';

// Mock antd message
jest.mock('antd', () => ({
  ...jest.requireActual('antd'),
  message: {
    success: jest.fn(),
    error: jest.fn(),
    warning: jest.fn(),
  },
}));

const mockCustomer: OverdueCustomer = {
  customer: {
    id: '1',
    name: '测试客户',
    contactInfo: {
      phone: '13800138000',
      email: 'test@example.com',
    },
  },
  overdueAmount: 50000,
  overdueDays: 15,
  lastFollowUp: new Date(Date.now() - 25 * 60 * 60 * 1000), // 25 hours ago
  followUpRecords: [
    {
      id: '1',
      customerId: '1',
      userId: 'user1',
      userName: '张三',
      method: FollowUpMethod.PHONE,
      content: '电话联系客户，了解还款情况',
      customerFeedback: '客户表示下周还款',
      result: '已承诺还款',
      status: 'COMPLETED' as any,
      createdAt: new Date(Date.now() - 25 * 60 * 60 * 1000),
      updatedAt: new Date(Date.now() - 25 * 60 * 60 * 1000),
    },
  ],
  warningLevel: WarningLevel.HIGH,
  priority: 3,
  isUrgent: true,
};

describe('FollowUpModal', () => {
  const mockOnSubmit = jest.fn();
  const mockOnClose = jest.fn();

  beforeEach(() => {
    jest.clearAllMocks();
  });

  it('should render customer information correctly', () => {
    render(
      <FollowUpModal
        visible={true}
        customer={mockCustomer}
        onSubmit={mockOnSubmit}
        onClose={mockOnClose}
      />
    );

    expect(screen.getByText('测试客户')).toBeInTheDocument();
    expect(screen.getByText('13800138000')).toBeInTheDocument();
    expect(screen.getByText('test@example.com')).toBeInTheDocument();
    expect(screen.getByText('¥50,000.00')).toBeInTheDocument();
    expect(screen.getByText('15天')).toBeInTheDocument();
  });

  it('should show urgent alert for overdue follow-up', () => {
    render(
      <FollowUpModal
        visible={true}
        customer={mockCustomer}
        onSubmit={mockOnSubmit}
        onClose={mockOnClose}
      />
    );

    expect(screen.getByText('紧急提醒')).toBeInTheDocument();
    expect(screen.getByText(/该客户已超过24小时未跟进/)).toBeInTheDocument();
  });

  it('should validate required fields', async () => {
    render(
      <FollowUpModal
        visible={true}
        customer={mockCustomer}
        onSubmit={mockOnSubmit}
        onClose={mockOnClose}
      />
    );

    const submitButton = screen.getByText('提交跟进记录');
    fireEvent.click(submitButton);

    await waitFor(() => {
      expect(screen.getByText('请输入跟进内容')).toBeInTheDocument();
      expect(screen.getByText('请选择跟进结果')).toBeInTheDocument();
    });
  });

  it('should validate minimum content length', async () => {
    render(
      <FollowUpModal
        visible={true}
        customer={mockCustomer}
        onSubmit={mockOnSubmit}
        onClose={mockOnClose}
      />
    );

    const contentInput = screen.getByPlaceholderText(/请详细描述本次跟进的具体内容/);
    fireEvent.change(contentInput, { target: { value: '短内容' } });

    const submitButton = screen.getByText('提交跟进记录');
    fireEvent.click(submitButton);

    await waitFor(() => {
      expect(screen.getByText('跟进内容至少需要10个字符')).toBeInTheDocument();
    });
  });

  it('should submit follow-up successfully', async () => {
    mockOnSubmit.mockResolvedValue(undefined);

    render(
      <FollowUpModal
        visible={true}
        customer={mockCustomer}
        onSubmit={mockOnSubmit}
        onClose={mockOnClose}
      />
    );

    // Fill in the form
    const contentInput = screen.getByPlaceholderText(/请详细描述本次跟进的具体内容/);
    fireEvent.change(contentInput, { target: { value: '电话联系客户，客户表示本周内还款' } });

    const resultSelect = screen.getByPlaceholderText('选择跟进结果');
    fireEvent.mouseDown(resultSelect);
    
    await waitFor(() => {
      const option = screen.getByText('已承诺还款');
      fireEvent.click(option);
    });

    const submitButton = screen.getByText('提交跟进记录');
    fireEvent.click(submitButton);

    await waitFor(() => {
      expect(mockOnSubmit).toHaveBeenCalledWith({
        customerId: '1',
        method: FollowUpMethod.PHONE,
        content: '电话联系客户，客户表示本周内还款',
        customerFeedback: undefined,
        result: '已承诺还款',
        nextFollowUp: undefined,
      });
    });
  });

  it('should display follow-up history', () => {
    render(
      <FollowUpModal
        visible={true}
        customer={mockCustomer}
        onSubmit={mockOnSubmit}
        onClose={mockOnClose}
      />
    );

    expect(screen.getByText('最近跟进记录')).toBeInTheDocument();
    expect(screen.getByText('电话联系客户，了解还款情况')).toBeInTheDocument();
    expect(screen.getByText('客户表示下周还款')).toBeInTheDocument();
    expect(screen.getByText('张三')).toBeInTheDocument();
  });

  it('should show guidelines section', () => {
    render(
      <FollowUpModal
        visible={true}
        customer={mockCustomer}
        onSubmit={mockOnSubmit}
        onClose={mockOnClose}
      />
    );

    expect(screen.getByText('跟进指南')).toBeInTheDocument();
    expect(screen.getByText(/电话跟进：直接有效/)).toBeInTheDocument();
  });
});