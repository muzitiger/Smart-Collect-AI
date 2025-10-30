// Credit management related types

import { Customer, CreditLevel } from './customer';

export interface CreditDetail {
  customer: Customer;
  creditHistory: CreditHistory[];
  calculationDetails: CreditCalculation;
  adjustmentHistory: CreditAdjustment[];
}

export interface CreditHistory {
  id: string;
  customerId: string;
  creditScore: number;
  creditLevel: CreditLevel;
  calculatedAt: Date;
  factors: CreditFactor[];
}

export interface CreditFactor {
  name: string;
  value: number;
  weight: number;
  impact: number;
  description: string;
}

export interface CreditCalculation {
  totalScore: number;
  components: CreditComponent[];
  calculationMethod: string;
  lastCalculated: Date;
  nextCalculation: Date;
}

export interface CreditComponent {
  name: string;
  score: number;
  weight: number;
  details: Record<string, any>;
}

export interface CreditAdjustment {
  id: string;
  customerId: string;
  previousLevel: CreditLevel;
  newLevel: CreditLevel;
  previousScore: number;
  newScore: number;
  reason: string;
  adjustedBy: string;
  adjustedAt: Date;
  approvedBy?: string;
  approvedAt?: Date;
  status: AdjustmentStatus;
}

export enum AdjustmentStatus {
  PENDING = 'PENDING',
  APPROVED = 'APPROVED',
  REJECTED = 'REJECTED',
}

export interface CreditAdjustmentRequest {
  customerId: string;
  newCreditLevel: CreditLevel;
  newCreditScore?: number;
  reason: string;
  effectiveDate?: Date;
}
