// Customer related types

export enum CreditLevel {
  EXCELLENT = 'EXCELLENT',
  GOOD = 'GOOD',
  FAIR = 'FAIR',
  POOR = 'POOR',
  VERY_POOR = 'VERY_POOR',
}

export enum CustomerType {
  INDIVIDUAL = 'INDIVIDUAL',
  ENTERPRISE = 'ENTERPRISE',
  GOVERNMENT = 'GOVERNMENT',
}

export enum RiskLevel {
  LOW = 'LOW',
  MEDIUM = 'MEDIUM',
  HIGH = 'HIGH',
  CRITICAL = 'CRITICAL',
}

export interface Customer {
  id: string;
  name: string;
  customerType: CustomerType;
  creditLevel: CreditLevel;
  creditScore: number;
  paymentTerms: string;
  contactInfo: ContactInfo;
  businessInfo?: BusinessInfo;
  riskIndicators: RiskIndicator[];
  lastUpdated: Date;
  createdAt: Date;
}

export interface ContactInfo {
  phone: string;
  email: string;
  address: string;
  contactPerson?: string;
}

export interface BusinessInfo {
  registrationNumber: string;
  industry: string;
  establishedDate: Date;
  annualRevenue?: number;
  employeeCount?: number;
}

export interface RiskIndicator {
  type: string;
  level: RiskLevel;
  description: string;
  detectedAt: Date;
}

export interface CustomerQueryParams {
  search?: string;
  creditLevel?: CreditLevel;
  customerType?: CustomerType;
  riskLevel?: RiskLevel;
  page: number;
  pageSize: number;
  sortBy?: string;
  sortOrder?: 'asc' | 'desc';
}
