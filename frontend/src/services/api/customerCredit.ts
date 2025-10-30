// Customer Credit API service implementation

// import { apiClient } from './client'; // Commented out for mock implementation
import { CustomerCreditAPI } from '../../types/api';
import { Customer, CustomerQueryParams, CreditLevel, CustomerType, RiskLevel } from '../../types/customer';
import {
  CreditDetail,
  CreditAdjustment,
  CreditAdjustmentRequest,
  CreditHistory,
  AdjustmentStatus,
} from '../../types/credit';
import { PageResponse, ApiResponse } from '../../types/common';

// Mock data for development
const mockCustomers: Customer[] = [
  {
    id: '1',
    name: '张三科技有限公司',
    customerType: CustomerType.ENTERPRISE,
    creditLevel: CreditLevel.EXCELLENT,
    creditScore: 850,
    paymentTerms: '30天',
    contactInfo: {
      phone: '138****1234',
      email: 'zhangsan@tech.com',
      address: '北京市朝阳区科技园区1号',
      contactPerson: '张三',
    },
    businessInfo: {
      registrationNumber: '91110000123456789X',
      industry: '软件开发',
      establishedDate: new Date('2015-03-15'),
      annualRevenue: 5000000,
      employeeCount: 50,
    },
    riskIndicators: [],
    lastUpdated: new Date('2024-01-15T10:30:00'),
    createdAt: new Date('2020-01-01T00:00:00'),
  },
  {
    id: '2',
    name: '李四贸易公司',
    customerType: CustomerType.ENTERPRISE,
    creditLevel: CreditLevel.GOOD,
    creditScore: 720,
    paymentTerms: '45天',
    contactInfo: {
      phone: '139****5678',
      email: 'lisi@trade.com',
      address: '上海市浦东新区贸易大厦2楼',
      contactPerson: '李四',
    },
    businessInfo: {
      registrationNumber: '91310000987654321Y',
      industry: '进出口贸易',
      establishedDate: new Date('2012-08-20'),
      annualRevenue: 8000000,
      employeeCount: 30,
    },
    riskIndicators: [
      {
        type: '逾期风险',
        level: RiskLevel.LOW,
        description: '近期有一次轻微逾期',
        detectedAt: new Date('2024-01-10T00:00:00'),
      },
    ],
    lastUpdated: new Date('2024-01-14T15:20:00'),
    createdAt: new Date('2019-06-15T00:00:00'),
  },
  {
    id: '3',
    name: '王五个人工作室',
    customerType: CustomerType.INDIVIDUAL,
    creditLevel: CreditLevel.FAIR,
    creditScore: 650,
    paymentTerms: '15天',
    contactInfo: {
      phone: '137****9012',
      email: 'wangwu@studio.com',
      address: '广州市天河区创意园3号楼',
      contactPerson: '王五',
    },
    riskIndicators: [
      {
        type: '收入不稳定',
        level: RiskLevel.MEDIUM,
        description: '收入波动较大',
        detectedAt: new Date('2024-01-12T00:00:00'),
      },
    ],
    lastUpdated: new Date('2024-01-13T09:15:00'),
    createdAt: new Date('2021-03-10T00:00:00'),
  },
  {
    id: '4',
    name: '赵六建筑工程有限公司',
    customerType: CustomerType.ENTERPRISE,
    creditLevel: CreditLevel.POOR,
    creditScore: 480,
    paymentTerms: '60天',
    contactInfo: {
      phone: '136****3456',
      email: 'zhaoliu@construction.com',
      address: '深圳市南山区建筑大厦15楼',
      contactPerson: '赵六',
    },
    businessInfo: {
      registrationNumber: '91440300456789123Z',
      industry: '建筑工程',
      establishedDate: new Date('2010-12-05'),
      annualRevenue: 12000000,
      employeeCount: 120,
    },
    riskIndicators: [
      {
        type: '多次逾期',
        level: RiskLevel.HIGH,
        description: '近6个月内有3次逾期记录',
        detectedAt: new Date('2024-01-08T00:00:00'),
      },
      {
        type: '资金链紧张',
        level: RiskLevel.HIGH,
        description: '现金流状况不佳',
        detectedAt: new Date('2024-01-05T00:00:00'),
      },
    ],
    lastUpdated: new Date('2024-01-12T14:45:00'),
    createdAt: new Date('2018-09-20T00:00:00'),
  },
  {
    id: '5',
    name: '孙七电子商务有限公司',
    customerType: CustomerType.ENTERPRISE,
    creditLevel: CreditLevel.EXCELLENT,
    creditScore: 920,
    paymentTerms: '30天',
    contactInfo: {
      phone: '135****7890',
      email: 'sunqi@ecommerce.com',
      address: '杭州市西湖区电商园区A座',
      contactPerson: '孙七',
    },
    businessInfo: {
      registrationNumber: '91330100789012345A',
      industry: '电子商务',
      establishedDate: new Date('2016-05-10'),
      annualRevenue: 25000000,
      employeeCount: 80,
    },
    riskIndicators: [],
    lastUpdated: new Date('2024-01-16T11:20:00'),
    createdAt: new Date('2020-08-01T00:00:00'),
  },
];

const mockCreditHistory: Record<string, CreditHistory[]> = {
  '1': [
    {
      id: 'h1',
      customerId: '1',
      creditScore: 800,
      creditLevel: CreditLevel.EXCELLENT,
      calculatedAt: new Date('2023-12-01T00:00:00'),
      factors: [
        { name: '付款记录', value: 95, weight: 0.35, impact: 10, description: '按时付款率95%' },
        { name: '财务状况', value: 88, weight: 0.25, impact: 8, description: '财务状况良好' },
        { name: '业务稳定性', value: 92, weight: 0.20, impact: 5, description: '业务增长稳定' },
      ],
    },
    {
      id: 'h2',
      customerId: '1',
      creditScore: 830,
      creditLevel: CreditLevel.EXCELLENT,
      calculatedAt: new Date('2024-01-01T00:00:00'),
      factors: [
        { name: '付款记录', value: 98, weight: 0.35, impact: 15, description: '付款记录优秀' },
        { name: '财务状况', value: 90, weight: 0.25, impact: 10, description: '财务状况改善' },
        { name: '业务稳定性', value: 94, weight: 0.20, impact: 8, description: '业务持续增长' },
      ],
    },
    {
      id: 'h3',
      customerId: '1',
      creditScore: 850,
      creditLevel: CreditLevel.EXCELLENT,
      calculatedAt: new Date('2024-01-15T00:00:00'),
      factors: [
        { name: '付款记录', value: 100, weight: 0.35, impact: 20, description: '完美付款记录' },
        { name: '财务状况', value: 92, weight: 0.25, impact: 12, description: '财务状况优秀' },
        { name: '业务稳定性', value: 96, weight: 0.20, impact: 10, description: '业务表现卓越' },
      ],
    },
  ],
  '2': [
    {
      id: 'h4',
      customerId: '2',
      creditScore: 700,
      creditLevel: CreditLevel.GOOD,
      calculatedAt: new Date('2023-12-01T00:00:00'),
      factors: [
        { name: '付款记录', value: 85, weight: 0.35, impact: 0, description: '付款记录良好' },
        { name: '财务状况', value: 78, weight: 0.25, impact: -5, description: '财务状况一般' },
      ],
    },
    {
      id: 'h5',
      customerId: '2',
      creditScore: 720,
      creditLevel: CreditLevel.GOOD,
      calculatedAt: new Date('2024-01-14T00:00:00'),
      factors: [
        { name: '付款记录', value: 88, weight: 0.35, impact: 5, description: '付款记录改善' },
        { name: '财务状况', value: 80, weight: 0.25, impact: 3, description: '财务状况稳定' },
      ],
    },
  ],
};

export class CustomerCreditService implements CustomerCreditAPI {
  async getCustomers(
    params: CustomerQueryParams
  ): Promise<ApiResponse<PageResponse<Customer>>> {
    // Mock implementation for development
    return new Promise((resolve) => {
      setTimeout(() => {
        let filteredCustomers = [...mockCustomers];

        // Apply search filter
        if (params.search) {
          const searchLower = params.search.toLowerCase();
          filteredCustomers = filteredCustomers.filter(customer =>
            customer.name.toLowerCase().includes(searchLower) ||
            customer.contactInfo.phone.includes(searchLower) ||
            customer.contactInfo.email.toLowerCase().includes(searchLower)
          );
        }

        // Apply filters
        if (params.creditLevel) {
          filteredCustomers = filteredCustomers.filter(c => c.creditLevel === params.creditLevel);
        }
        if (params.customerType) {
          filteredCustomers = filteredCustomers.filter(c => c.customerType === params.customerType);
        }
        if (params.riskLevel) {
          filteredCustomers = filteredCustomers.filter(c => {
            const hasRiskLevel = c.riskIndicators.some(indicator => indicator.level === params.riskLevel);
            return params.riskLevel === RiskLevel.LOW ? c.riskIndicators.length === 0 : hasRiskLevel;
          });
        }

        // Apply sorting
        if (params.sortBy && params.sortOrder) {
          filteredCustomers.sort((a, b) => {
            let aValue: any = a[params.sortBy as keyof Customer];
            let bValue: any = b[params.sortBy as keyof Customer];

            if (params.sortBy === 'lastUpdated' || params.sortBy === 'createdAt') {
              aValue = new Date(aValue).getTime();
              bValue = new Date(bValue).getTime();
            }

            if (typeof aValue === 'string') {
              aValue = aValue.toLowerCase();
              bValue = bValue.toLowerCase();
            }

            if (params.sortOrder === 'asc') {
              return aValue > bValue ? 1 : -1;
            } else {
              return aValue < bValue ? 1 : -1;
            }
          });
        }

        // Apply pagination
        const page = params.page - 1; // Convert to 0-based
        const pageSize = params.pageSize;
        const start = page * pageSize;
        const end = start + pageSize;
        const paginatedCustomers = filteredCustomers.slice(start, end);

        const pageResponse: PageResponse<Customer> = {
          content: paginatedCustomers,
          totalElements: filteredCustomers.length,
          totalPages: Math.ceil(filteredCustomers.length / pageSize),
          number: page,
          size: pageSize,
          first: page === 0,
          last: page >= Math.ceil(filteredCustomers.length / pageSize) - 1,
        };

        resolve({
          success: true,
          data: pageResponse,
          message: 'Success',
        });
      }, 500); // Simulate network delay
    });
  }

  async getCustomerById(customerId: string): Promise<ApiResponse<Customer>> {
    return new Promise((resolve) => {
      setTimeout(() => {
        const customer = mockCustomers.find(c => c.id === customerId);
        if (customer) {
          resolve({
            success: true,
            data: customer,
            message: 'Success',
          });
        } else {
          resolve({
            success: false,
            data: null as any,
            message: 'Customer not found',
          });
        }
      }, 300);
    });
  }

  async getCreditDetail(
    customerId: string
  ): Promise<ApiResponse<CreditDetail>> {
    return new Promise((resolve) => {
      setTimeout(() => {
        const customer = mockCustomers.find(c => c.id === customerId);
        if (!customer) {
          resolve({
            success: false,
            data: null as any,
            message: 'Customer not found',
          });
          return;
        }

        const creditHistory = mockCreditHistory[customerId] || [];
        const mockCreditDetail: CreditDetail = {
          customer,
          creditHistory,
          calculationDetails: {
            totalScore: customer.creditScore,
            components: [
              {
                name: '付款记录',
                score: Math.round(customer.creditScore * 0.35),
                weight: 0.35,
                details: { onTimePaymentRate: 0.95 },
              },
              {
                name: '财务状况',
                score: Math.round(customer.creditScore * 0.25),
                weight: 0.25,
                details: { debtToIncomeRatio: 0.3 },
              },
              {
                name: '业务稳定性',
                score: Math.round(customer.creditScore * 0.20),
                weight: 0.20,
                details: { businessAge: 5 },
              },
              {
                name: '信用历史',
                score: Math.round(customer.creditScore * 0.20),
                weight: 0.20,
                details: { creditHistoryLength: 3 },
              },
            ],
            calculationMethod: 'AI智能评分模型 v2.1',
            lastCalculated: customer.lastUpdated,
            nextCalculation: new Date(Date.now() + 30 * 24 * 60 * 60 * 1000), // 30 days from now
          },
          adjustmentHistory: [
            {
              id: 'adj1',
              customerId,
              previousLevel: CreditLevel.GOOD,
              newLevel: customer.creditLevel,
              previousScore: customer.creditScore - 50,
              newScore: customer.creditScore,
              reason: '业务表现优秀，信用记录良好',
              adjustedBy: '系统管理员',
              adjustedAt: new Date('2024-01-10T00:00:00'),
              approvedBy: '财务经理',
              approvedAt: new Date('2024-01-11T00:00:00'),
              status: AdjustmentStatus.APPROVED,
            },
          ],
        };

        resolve({
          success: true,
          data: mockCreditDetail,
          message: 'Success',
        });
      }, 800);
    });
  }

  async adjustCreditLevel(
    _customerId: string,
    _adjustment: CreditAdjustmentRequest
  ): Promise<ApiResponse<void>> {
    return new Promise((resolve) => {
      setTimeout(() => {
        // Mock successful adjustment
        resolve({
          success: true,
          data: undefined,
          message: 'Credit adjustment submitted successfully',
        });
      }, 1000);
    });
  }

  async getCreditHistory(
    customerId: string
  ): Promise<ApiResponse<CreditHistory[]>> {
    return new Promise((resolve) => {
      setTimeout(() => {
        const history = mockCreditHistory[customerId] || [];
        resolve({
          success: true,
          data: history,
          message: 'Success',
        });
      }, 300);
    });
  }

  async getAdjustmentHistory(
    customerId: string
  ): Promise<ApiResponse<CreditAdjustment[]>> {
    return new Promise((resolve) => {
      setTimeout(() => {
        // Mock adjustment history
        const adjustments: CreditAdjustment[] = [
          {
            id: 'adj1',
            customerId,
            previousLevel: CreditLevel.GOOD,
            newLevel: CreditLevel.EXCELLENT,
            previousScore: 750,
            newScore: 850,
            reason: '业务表现优秀，信用记录良好',
            adjustedBy: '系统管理员',
            adjustedAt: new Date('2024-01-10T00:00:00'),
            approvedBy: '财务经理',
            approvedAt: new Date('2024-01-11T00:00:00'),
            status: AdjustmentStatus.APPROVED,
          },
        ];

        resolve({
          success: true,
          data: adjustments,
          message: 'Success',
        });
      }, 300);
    });
  }

  async approveCreditAdjustment(
    _adjustmentId: string
  ): Promise<ApiResponse<void>> {
    return new Promise((resolve) => {
      setTimeout(() => {
        resolve({
          success: true,
          data: undefined,
          message: 'Adjustment approved successfully',
        });
      }, 500);
    });
  }

  async rejectCreditAdjustment(
    _adjustmentId: string,
    _reason: string
  ): Promise<ApiResponse<void>> {
    return new Promise((resolve) => {
      setTimeout(() => {
        resolve({
          success: true,
          data: undefined,
          message: 'Adjustment rejected successfully',
        });
      }, 500);
    });
  }
}

// Export singleton instance
export const customerCreditService = new CustomerCreditService();
