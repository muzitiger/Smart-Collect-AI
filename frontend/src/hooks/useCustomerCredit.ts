import { useState, useEffect, useCallback } from 'react';
import { message } from 'antd';
import { Customer, CustomerQueryParams } from '../types/customer';
import { CreditAdjustmentRequest } from '../types/credit';
import { PageResponse } from '../types/common';
import { customerCreditService } from '../services/api/customerCredit';
import { CustomerFilters } from '../components/customer/CustomerTable';

export interface UseCustomerCreditOptions {
  initialPageSize?: number;
  autoLoad?: boolean;
}

export interface UseCustomerCreditReturn {
  customers: Customer[];
  loading: boolean;
  pagination: {
    current: number;
    pageSize: number;
    total: number;
    showSizeChanger: boolean;
    showQuickJumper: boolean;
    showTotal: (total: number, range: [number, number]) => string;
  };
  searchValue: string;
  filters: CustomerFilters;
  sortField: string | null;
  sortOrder: 'asc' | 'desc' | null;
  
  // Actions
  loadCustomers: () => Promise<void>;
  handleSearch: (value: string) => void;
  handleFilter: (filters: CustomerFilters) => void;
  handlePageChange: (page: number, pageSize: number) => void;
  handleSortChange: (field: string, order: 'asc' | 'desc' | null) => void;
  handleCreditAdjust: (customerId: string, adjustment: CreditAdjustmentRequest) => Promise<void>;
  refreshCustomer: (customerId: string) => Promise<void>;
}

export const useCustomerCredit = (
  options: UseCustomerCreditOptions = {}
): UseCustomerCreditReturn => {
  const { initialPageSize = 10, autoLoad = true } = options;

  const [customers, setCustomers] = useState<Customer[]>([]);
  const [loading, setLoading] = useState(false);
  const [pagination, setPagination] = useState({
    current: 1,
    pageSize: initialPageSize,
    total: 0,
    showSizeChanger: true,
    showQuickJumper: true,
    showTotal: (total: number, range: [number, number]) => 
      `第 ${range[0]}-${range[1]} 条，共 ${total} 条`,
  });
  
  const [searchValue, setSearchValue] = useState('');
  const [filters, setFilters] = useState<CustomerFilters>({});
  const [sortField, setSortField] = useState<string | null>(null);
  const [sortOrder, setSortOrder] = useState<'asc' | 'desc' | null>(null);

  const buildQueryParams = useCallback((): CustomerQueryParams => {
    return {
      search: searchValue || undefined,
      creditLevel: filters.creditLevel,
      customerType: filters.customerType,
      riskLevel: filters.riskLevel,
      page: pagination.current,
      pageSize: pagination.pageSize,
      sortBy: sortField || undefined,
      sortOrder: sortOrder || undefined,
    };
  }, [searchValue, filters, pagination.current, pagination.pageSize, sortField, sortOrder]);

  const loadCustomers = useCallback(async () => {
    setLoading(true);
    try {
      const params = buildQueryParams();
      const response = await customerCreditService.getCustomers(params);
      
      if (response.success) {
        const pageData = response.data as PageResponse<Customer>;
        setCustomers(pageData.content);
        setPagination(prev => ({
          ...prev,
          total: pageData.totalElements,
          current: pageData.number + 1, // API uses 0-based page numbers
        }));
      } else {
        message.error('获取客户列表失败');
      }
    } catch (error) {
      message.error('获取客户列表失败');
      console.error('Error loading customers:', error);
    } finally {
      setLoading(false);
    }
  }, [buildQueryParams]);

  const handleSearch = useCallback((value: string) => {
    setSearchValue(value);
    setPagination(prev => ({ ...prev, current: 1 })); // Reset to first page
  }, []);

  const handleFilter = useCallback((newFilters: CustomerFilters) => {
    setFilters(newFilters);
    setPagination(prev => ({ ...prev, current: 1 })); // Reset to first page
  }, []);

  const handlePageChange = useCallback((page: number, pageSize: number) => {
    setPagination(prev => ({
      ...prev,
      current: page,
      pageSize,
    }));
  }, []);

  const handleSortChange = useCallback((field: string, order: 'asc' | 'desc' | null) => {
    setSortField(field);
    setSortOrder(order);
  }, []);

  const handleCreditAdjust = useCallback(async (
    customerId: string, 
    adjustment: CreditAdjustmentRequest
  ) => {
    try {
      const response = await customerCreditService.adjustCreditLevel(customerId, adjustment);
      if (response.success) {
        message.success('信用调整申请已提交，等待审批');
        // Refresh the customer data
        await loadCustomers();
      } else {
        throw new Error(response.message || '调整失败');
      }
    } catch (error) {
      message.error('信用调整失败，请重试');
      throw error;
    }
  }, [loadCustomers]);

  const refreshCustomer = useCallback(async (customerId: string) => {
    try {
      const response = await customerCreditService.getCustomerById(customerId);
      if (response.success) {
        setCustomers(prev => 
          prev.map(customer => 
            customer.id === customerId ? response.data : customer
          )
        );
      }
    } catch (error) {
      console.error('Error refreshing customer:', error);
    }
  }, []);

  // Load customers when dependencies change
  useEffect(() => {
    if (autoLoad) {
      loadCustomers();
    }
  }, [loadCustomers, autoLoad]);

  return {
    customers,
    loading,
    pagination,
    searchValue,
    filters,
    sortField,
    sortOrder,
    
    loadCustomers,
    handleSearch,
    handleFilter,
    handlePageChange,
    handleSortChange,
    handleCreditAdjust,
    refreshCustomer,
  };
};