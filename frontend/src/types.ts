export type Gender = 'MALE' | 'FEMALE' | 'OTHER';

export interface Customer {
  id: number;
  age: number;
  gender: Gender;
  region: string;
  registrationDate: string;
  ordersCount: number;
  averageCheck: number;
  createdAt: string;
  updatedAt: string;
}

export interface CustomerPayload {
  age: number;
  gender: Gender;
  region: string;
  registrationDate: string;
  ordersCount: number;
  averageCheck: number;
}

export interface CustomerFilter {
  gender?: Gender | '';
  region?: string;
  minAge?: number | null;
  maxAge?: number | null;
  registrationFrom?: string;
  registrationTo?: string;
  minOrders?: number | null;
  maxOrders?: number | null;
  minAverageCheck?: number | null;
  maxAverageCheck?: number | null;
}

export interface FrequencyItem {
  label: string;
  count: number;
  percent: number;
}

export interface NumberStats {
  metric: string;
  count: number;
  min: number;
  max: number;
  average: number;
  median: number;
  mode: number;
}

export interface AnalyticsSummary {
  totalCustomers: number;
  totalOrders: number;
  averageOrdersPerCustomer: number;
  averageCheck: number;
  numericStats: Record<string, NumberStats>;
  genderDistribution: FrequencyItem[];
  regionDistribution: FrequencyItem[];
  ageGroupDistribution: FrequencyItem[];
  ordersGroupDistribution: FrequencyItem[];
  registrationMonthDistribution: FrequencyItem[];
}

export type SegmentCriterion =
  | 'GENDER'
  | 'AGE_GROUP'
  | 'REGION'
  | 'REGISTRATION_PERIOD'
  | 'ORDERS_COUNT'
  | 'AVERAGE_CHECK';

export interface SegmentItem {
  label: string;
  customersCount: number;
  percent: number;
  averageAge: number;
  averageOrders: number;
  averageCheck: number;
}

export interface SegmentResult {
  criterion: SegmentCriterion;
  totalCustomers: number;
  segments: SegmentItem[];
}

export interface ImportResult {
  imported: number;
  failed: number;
  errors: string[];
}
