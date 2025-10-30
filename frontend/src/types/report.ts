// Report and analytics related types

import { TimeRange } from './common';

export enum ReportType {
  COLLECTION_EFFECTIVENESS = 'COLLECTION_EFFECTIVENESS',
  CUSTOMER_RISK_ANALYSIS = 'CUSTOMER_RISK_ANALYSIS',
  BUSINESS_TREND_ANALYSIS = 'BUSINESS_TREND_ANALYSIS',
  PERFORMANCE_DASHBOARD = 'PERFORMANCE_DASHBOARD',
  CUSTOM = 'CUSTOM',
}

export enum ExportFormat {
  EXCEL = 'EXCEL',
  PDF = 'PDF',
  PNG = 'PNG',
  CSV = 'CSV',
}

export enum ReportStatus {
  PENDING = 'PENDING',
  GENERATING = 'GENERATING',
  COMPLETED = 'COMPLETED',
  FAILED = 'FAILED',
}

export interface ReportTemplate {
  id: string;
  name: string;
  type: ReportType;
  description: string;
  parameters: ReportParameter[];
  defaultConfig: ReportConfig;
  isActive: boolean;
  createdBy: string;
  createdAt: Date;
  updatedAt: Date;
}

export interface ReportParameter {
  name: string;
  type: 'string' | 'number' | 'date' | 'boolean' | 'select';
  label: string;
  required: boolean;
  defaultValue?: any;
  options?: { label: string; value: any }[];
  validation?: {
    min?: number;
    max?: number;
    pattern?: string;
  };
}

export interface ReportConfig {
  templateId: string;
  name: string;
  timeRange: TimeRange;
  filters: ReportFilter[];
  dimensions: string[];
  metrics: string[];
  chartType?: ChartType;
  parameters: Record<string, any>;
}

export interface ReportFilter {
  field: string;
  operator: FilterOperator;
  value: any;
  label: string;
}

export enum FilterOperator {
  EQUALS = 'equals',
  NOT_EQUALS = 'not_equals',
  GREATER_THAN = 'greater_than',
  LESS_THAN = 'less_than',
  CONTAINS = 'contains',
  IN = 'in',
  BETWEEN = 'between',
}

export enum ChartType {
  LINE = 'line',
  BAR = 'bar',
  PIE = 'pie',
  AREA = 'area',
  SCATTER = 'scatter',
  TABLE = 'table',
}

export interface ReportData {
  id: string;
  config: ReportConfig;
  data: any[];
  charts: ChartData[];
  summary: ReportSummary;
  generatedAt: Date;
  generatedBy: string;
}

export interface ChartData {
  type: ChartType;
  title: string;
  data: any[];
  options: Record<string, any>;
}

export interface ReportSummary {
  totalRecords: number;
  keyMetrics: KeyMetric[];
  insights: string[];
}

export interface KeyMetric {
  name: string;
  value: number;
  unit: string;
  trend?: number;
  comparison?: string;
}

export interface ReportSchedule {
  id: string;
  reportConfigId: string;
  name: string;
  cronExpression: string;
  recipients: string[];
  format: ExportFormat;
  isActive: boolean;
  lastRun?: Date;
  nextRun: Date;
  createdBy: string;
  createdAt: Date;
}
