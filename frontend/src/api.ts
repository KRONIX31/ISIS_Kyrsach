import type {
  AnalyticsSummary,
  AnalysisType,
  Customer,
  CustomerAnalysisResult,
  CustomerFilter,
  CustomerPayload,
  ImportResult,
  SegmentCriterion,
  SegmentResult
} from './types';

const API_BASE = import.meta.env.VITE_API_BASE_URL ?? '/api';
let authorizationHeader = localStorage.getItem('customerAnalyticsAuth') ?? '';

export function setApiCredentials(username: string, password: string) {
  authorizationHeader = `Basic ${btoa(`${username}:${password}`)}`;
  localStorage.setItem('customerAnalyticsAuth', authorizationHeader);
}

export function clearApiCredentials() {
  authorizationHeader = '';
  localStorage.removeItem('customerAnalyticsAuth');
}

export function hasApiCredentials() {
  return Boolean(authorizationHeader);
}

function queryParams(filter: CustomerFilter): URLSearchParams {
  const params = new URLSearchParams();
  Object.entries(filter).forEach(([key, value]) => {
    if (value !== undefined && value !== null && value !== '') {
      params.append(key, String(value));
    }
  });
  return params;
}

async function request<T>(path: string, init?: RequestInit): Promise<T> {
  const headers = new Headers(init?.body instanceof FormData ? undefined : { 'Content-Type': 'application/json' });
  if (authorizationHeader) {
    headers.set('Authorization', authorizationHeader);
  }

  const response = await fetch(`${API_BASE}${path}`, {
    headers,
    ...init
  });
  if (!response.ok) {
    if (response.status === 401) {
      throw new Error('401 Unauthorized');
    }
    const error = await response.json().catch(() => ({ message: 'Ошибка запроса' }));
    throw new Error(error.message ?? 'Ошибка запроса');
  }
  if (response.status === 204) {
    return undefined as T;
  }
  return response.json();
}

export const api = {
  customers(filter: CustomerFilter): Promise<Customer[]> {
    const params = queryParams(filter).toString();
    return request(`/customers${params ? `?${params}` : ''}`);
  },
  createCustomer(payload: CustomerPayload): Promise<Customer> {
    return request('/customers', { method: 'POST', body: JSON.stringify(payload) });
  },
  updateCustomer(id: number, payload: CustomerPayload): Promise<Customer> {
    return request(`/customers/${id}`, { method: 'PUT', body: JSON.stringify(payload) });
  },
  deleteCustomer(id: number): Promise<void> {
    return request(`/customers/${id}`, { method: 'DELETE' });
  },
  clearCustomers(): Promise<void> {
    return request('/customers', { method: 'DELETE' });
  },
  importCustomers(file: File): Promise<ImportResult> {
    const form = new FormData();
    form.append('file', file);
    return request('/customers/import', { method: 'POST', body: form });
  },
  summary(filter: CustomerFilter): Promise<AnalyticsSummary> {
    const params = queryParams(filter).toString();
    return request(`/analytics/summary${params ? `?${params}` : ''}`);
  },
  segments(filter: CustomerFilter, criterion: SegmentCriterion): Promise<SegmentResult> {
    const params = queryParams(filter);
    params.append('criterion', criterion);
    return request(`/segments?${params.toString()}`);
  },
  customerAnalysis(filter: CustomerFilter, type: AnalysisType): Promise<CustomerAnalysisResult> {
    const params = queryParams(filter);
    params.append('type', type);
    return request(`/customer-analysis?${params.toString()}`);
  }
};
