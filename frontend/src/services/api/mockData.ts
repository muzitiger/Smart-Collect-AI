// Mock data for development

import { Customer, CreditLevel, CustomerType, RiskLevel } from '../../types/customer';
import { CreditDetail } from '../../types/credit';
import { ServiceStatus, SystemMetrics, ServiceHealth } from '../../types/system';
import { DashboardMetrics } from '../../types/api';
import { OperationLog, OperationType, OperationStatus } from '../../types/operationLog';

// Mock customers data
export const MOCK_CUSTOMERS: Customer[] = [
  {
    id: '1',
    name: '张三',
    customerType: CustomerType.ENTERPRISE,
    creditLevel: CreditLevel.EXCELLENT,
    creditScore: 850,
    paymentTerms: '30天',
    contactInfo: {
      phone: '13800138001',
      email: 'zhangsan@example.com',
      address: '北京市朝阳区',
      contactPerson: '张三',
    },
    businessInfo: {
      registrationNumber: '110000000001',
      industry: '科技',
      establishedDate: new Date('2020-01-01'),
      annualRevenue: 5000000,
      employeeCount: 50,
    },
    riskIndicators: [],
    lastUpdated: new Date('2024-01-10'),
    createdAt: new Date('2023-06-15'),
  },
  {
    id: '2',
    name: '李四',
    customerType: CustomerType.ENTERPRISE,
    creditLevel: CreditLevel.GOOD,
    creditScore: 720,
    paymentTerms: '45天',
    contactInfo: {
      phone: '13800138002',
      email: 'lisi@example.com',
      address: '上海市浦东新区',
      contactPerson: '李四',
    },
    businessInfo: {
      registrationNumber: '310000000002',
      industry: '贸易',
      establishedDate: new Date('2019-05-01'),
      annualRevenue: 3000000,
      employeeCount: 30,
    },
    riskIndicators: [
      {
        type: '逾期风险',
        level: RiskLevel.MEDIUM,
        description: '有轻微逾期记录',
        detectedAt: new Date('2024-01-01'),
      },
    ],
    lastUpdated: new Date('2024-01-08'),
    createdAt: new Date('2023-08-20'),
  },
  {
    id: '3',
    name: '王五',
    customerType: CustomerType.ENTERPRISE,
    creditLevel: CreditLevel.FAIR,
    creditScore: 650,
    paymentTerms: '60天',
    contactInfo: {
      phone: '13800138003',
      email: 'wangwu@example.com',
      address: '深圳市南山区',
      contactPerson: '王五',
    },
    businessInfo: {
      registrationNumber: '440000000003',
      industry: '制造',
      establishedDate: new Date('2018-03-01'),
      annualRevenue: 2000000,
      employeeCount: 80,
    },
    riskIndicators: [
      {
        type: '财务风险',
        level: RiskLevel.HIGH,
        description: '现金流紧张',
        detectedAt: new Date('2023-12-01'),
      },
    ],
    lastUpdated: new Date('2023-12-20'),
    createdAt: new Date('2023-04-10'),
  },
];

// Mock credit details
export const MOCK_CREDIT_DETAILS: Record<string, CreditDetail> = {
  '1': {
    customer: MOCK_CUSTOMERS[0],
    creditHistory: [
      {
        id: 'ch1',
        customerId: '1',
        creditScore: 850,
        creditLevel: CreditLevel.EXCELLENT,
        calculatedAt: new Date('2024-01-15'),
        factors: [
          {
            name: '行业风险',
            value: 85,
            weight: 0.3,
            impact: 25.5,
            description: '科技行业风险较低',
          },
        ],
      },
    ],
    calculationDetails: {
      totalScore: 850,
      components: [
        {
          name: '财务状况',
          score: 90,
          weight: 0.4,
          details: { revenue: 5000000, profit: 500000 },
        },
      ],
      calculationMethod: 'AI模型计算',
      lastCalculated: new Date('2024-01-15'),
      nextCalculation: new Date('2024-02-15'),
    },
    adjustmentHistory: [],
  },
};

// Mock overdue customers - simplified structure for compatibility
export const MOCK_OVERDUE_CUSTOMERS = [
  {
    id: '2',
    name: '李四',
    phone: '13800138002',
    company: '上海贸易公司',
    overdueAmount: 15000,
    overdueDays: 15,
    lastContactDate: new Date('2024-01-10'),
    nextFollowUpDate: new Date('2024-01-16'),
    priority: 'MEDIUM',
    status: 'PENDING',
    assignedCollector: 'collector',
    riskLevel: 'MEDIUM',
    totalReceivables: 80000,
    creditLevel: 'B',
  },
  {
    id: '3',
    name: '王五',
    phone: '13800138003',
    company: '深圳制造企业',
    overdueAmount: 25000,
    overdueDays: 30,
    lastContactDate: new Date('2024-01-05'),
    nextFollowUpDate: new Date('2024-01-17'),
    priority: 'HIGH',
    status: 'IN_PROGRESS',
    assignedCollector: 'collector',
    riskLevel: 'HIGH',
    totalReceivables: 45000,
    creditLevel: 'C',
  },
  {
    id: '5',
    name: '孙七',
    phone: '13800138005',
    company: '成都创新科技',
    overdueAmount: 20000,
    overdueDays: 45,
    lastContactDate: new Date('2023-12-28'),
    nextFollowUpDate: new Date('2024-01-18'),
    priority: 'URGENT',
    status: 'ESCALATED',
    assignedCollector: 'collector',
    riskLevel: 'VERY_HIGH',
    totalReceivables: 30000,
    creditLevel: 'D',
  },
];

// Mock follow-up records - simplified structure
export const MOCK_FOLLOWUP_RECORDS: Record<string, any[]> = {
  '2': [
    {
      id: 'f1',
      customerId: '2',
      contactDate: new Date('2024-01-10'),
      contactMethod: 'PHONE',
      contactPerson: '李四',
      summary: '客户表示资金紧张，承诺本月底前支付50%欠款',
      result: 'PROMISE_TO_PAY',
      nextFollowUpDate: new Date('2024-01-16'),
      amount: 15000,
      createdBy: 'collector',
      createdAt: new Date('2024-01-10'),
    },
    {
      id: 'f2',
      customerId: '2',
      contactDate: new Date('2024-01-05'),
      contactMethod: 'EMAIL',
      contactPerson: '李四',
      summary: '发送催款邮件，客户已读但未回复',
      result: 'NO_RESPONSE',
      nextFollowUpDate: new Date('2024-01-10'),
      amount: 15000,
      createdBy: 'collector',
      createdAt: new Date('2024-01-05'),
    },
  ],
  '3': [
    {
      id: 'f3',
      customerId: '3',
      contactDate: new Date('2024-01-05'),
      contactMethod: 'VISIT',
      contactPerson: '王五',
      summary: '实地拜访，客户经营困难，制定分期还款计划',
      result: 'PAYMENT_PLAN',
      nextFollowUpDate: new Date('2024-01-17'),
      amount: 25000,
      createdBy: 'collector',
      createdAt: new Date('2024-01-05'),
    },
  ],
};

// Mock dashboard metrics
export const MOCK_DASHBOARD_METRICS: DashboardMetrics = {
  totalReceivables: 425000,
  overdueAmount: 60000,
  collectionSuccessRate: 0.78,
  riskCustomerCount: 3,
  trends: {
    receivablesTrend: [
      { date: new Date('2024-01-01'), value: 400000 },
      { date: new Date('2024-01-02'), value: 410000 },
      { date: new Date('2024-01-03'), value: 405000 },
      { date: new Date('2024-01-04'), value: 420000 },
      { date: new Date('2024-01-05'), value: 425000 },
    ],
    collectionTrend: [
      { date: new Date('2024-01-01'), value: 0.75 },
      { date: new Date('2024-01-02'), value: 0.76 },
      { date: new Date('2024-01-03'), value: 0.77 },
      { date: new Date('2024-01-04'), value: 0.78 },
      { date: new Date('2024-01-05'), value: 0.78 },
    ],
    riskTrend: [
      { date: new Date('2024-01-01'), value: 4 },
      { date: new Date('2024-01-02'), value: 3 },
      { date: new Date('2024-01-03'), value: 3 },
      { date: new Date('2024-01-04'), value: 3 },
      { date: new Date('2024-01-05'), value: 3 },
    ],
  },
  lastUpdated: new Date(),
};

// Mock system status
export const MOCK_SERVICE_STATUS: ServiceStatus[] = [
  {
    name: 'auth-service',
    displayName: '认证服务',
    status: ServiceHealth.HEALTHY,
    responseTime: 45,
    errorRate: 0.1,
    uptime: 99.9,
    lastCheck: new Date(),
    version: '1.0.0',
    endpoint: '/health',
    dependencies: ['database', 'redis'],
  },
  {
    name: 'customer-service',
    displayName: '客户服务',
    status: ServiceHealth.HEALTHY,
    responseTime: 120,
    errorRate: 0.2,
    uptime: 99.8,
    lastCheck: new Date(),
    version: '1.0.0',
    endpoint: '/health',
    dependencies: ['database', 'message-queue'],
  },
  {
    name: 'collection-service',
    displayName: '催收服务',
    status: ServiceHealth.DEGRADED,
    responseTime: 200,
    errorRate: 1.5,
    uptime: 98.5,
    lastCheck: new Date(),
    version: '1.0.0',
    endpoint: '/health',
    dependencies: ['database', 'notification-service'],
  },
];

// Mock system metrics
export const MOCK_SYSTEM_METRICS: SystemMetrics = {
  cpu: 45.2,
  memory: 40.0,
  disk: 24.1,
  network: {
    inbound: 1024,
    outbound: 2048,
    latency: 15,
    packetsLost: 0,
  },
  database: {
    connections: 45,
    maxConnections: 100,
    queryTime: 12.5,
    slowQueries: 2,
    lockWaits: 0,
  },
  timestamp: new Date(),
};

// Mock operation logs
export const MOCK_OPERATION_LOGS: OperationLog[] = [
  {
    id: '1',
    userId: '1',
    userName: 'admin',
    operation: OperationType.VIEW,
    targetType: 'AUTH',
    targetId: 'login',
    targetName: '系统登录',
    description: '用户登录系统',
    details: { action: 'login' },
    ipAddress: '192.168.1.100',
    userAgent: 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36',
    timestamp: new Date('2024-01-15T10:30:00Z'),
    status: OperationStatus.SUCCESS,
  },
  {
    id: '2',
    userId: '2',
    userName: 'finance',
    operation: OperationType.CREDIT_ADJUST,
    targetType: 'CUSTOMER_CREDIT',
    targetId: '1',
    targetName: '张三',
    description: '调整客户信用等级',
    details: { from: 'GOOD', to: 'EXCELLENT' },
    ipAddress: '192.168.1.101',
    userAgent: 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36',
    timestamp: new Date('2024-01-15T09:15:00Z'),
    status: OperationStatus.SUCCESS,
  },
  {
    id: '3',
    userId: '3',
    userName: 'sales',
    operation: OperationType.FOLLOW_UP,
    targetType: 'FOLLOWUP_RECORD',
    targetId: 'f1',
    targetName: '李四',
    description: '创建客户跟进记录',
    details: { method: 'PHONE' },
    ipAddress: '192.168.1.102',
    userAgent: 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36',
    timestamp: new Date('2024-01-15T08:45:00Z'),
    status: OperationStatus.SUCCESS,
  },
];

// All exports are already declared above with 'export const'