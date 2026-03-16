import axios from 'axios';

const api = axios.create({
  baseURL: '/api/v1',
  headers: {
    'Content-Type': 'application/json',
  },
});

export interface CustomerRequest {
  name: string;
  phone: string;
  address?: string;
}

export interface CustomerDepositRequest {
  amount: number;
}

export interface CustomerResponse {
  id: number;
  name: string;
  phone: string;
  address: string;
  creditBalance: number;
}

export interface OrderItemRequest {
  productName: string;
  quantity: number;
  unitPrice: number;
}

export interface OrderRequest {
  customerId: number;
  createdDate: string;
  items: OrderItemRequest[];
}

export interface OrderItemResponse {
  id: number;
  productName: string;
  quantity: number;
  unitPrice: number;
  amount: number;
}

export interface OrderResponse {
  id: number;
  customerId: number;
  customerName: string;
  createdDate: string;
  status: string;
  totalAmount: number;
  items: OrderItemResponse[];
  createdAt: string;
}

export interface Page<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  size: number;
  number: number;
}

export interface TransactionHistoryResponse {
  id: number;
  customerId: number;
  amount: number;
  transactionType: string;
  balanceAfterTransaction: number;
  performedBy: string;
  createdAt: string;
}

export const customerApi = {
  getAll: () => api.get<CustomerResponse[]>('/customers'),
  create: (data: CustomerRequest) => api.post<CustomerResponse>('/customers', data),
  deposit: (id: number, amount: number) => api.post(`/customers/${id}/deposit`, { amount }),
};

export const orderApi = {
  createOrder: (data: OrderRequest) => api.post<OrderResponse>('/orders', data),
  getOrders: (params?: { customerName?: string, startDate?: string, endDate?: string, status?: string, page?: number, size?: number }) => api.get<Page<OrderResponse>>('/orders', { params }),
  bulkPay: (orderIds: number[], paymentMethod: string) => api.post('/orders/bulk-pay', { orderIds, paymentMethod }),
};

export const transactionApi = {
  getByCustomer: (customerId: number, page = 0, size = 10) =>
    api.get<Page<TransactionHistoryResponse>>(`/transaction-history/customer/${customerId}`, { params: { page, size } }),
};

export default api;
