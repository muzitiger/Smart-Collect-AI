import { useState, useEffect } from 'react';
import { message } from 'antd';
import { overdueFollowService } from '../services/api/overdueFollow';
import {
  OverdueCustomer,
  FollowUpRequest,
  OverdueStatistics,
  WarningLevel,
} from '../types/overdue';
import { useAuthStore } from '../store/authStore';

export const useOverdueFollow = () => {
  const [customers, setCustomers] = useState<OverdueCustomer[]>([]);
  const [statistics, setStatistics] = useState<OverdueStatistics | null>(null);
  const [loading, setLoading] = useState(false);
  const [submitting, setSubmitting] = useState(false);
  
  const { user } = useAuthStore();

  // Load overdue customers
  const loadOverdueCustomers = async (userId?: string) => {
    try {
      setLoading(true);
      const response = await overdueFollowService.getOverdueCustomers(userId);
      
      if (response.success && response.data) {
        setCustomers(response.data);
      } else {
        message.error(response.message || '获取逾期客户列表失败');
      }
    } catch (error) {
      console.error('Load overdue customers failed:', error);
      message.error('获取逾期客户列表失败');
    } finally {
      setLoading(false);
    }
  };

  // Load statistics
  const loadStatistics = async () => {
    try {
      const timeRange = {
        start: new Date(Date.now() - 30 * 24 * 60 * 60 * 1000), // Last 30 days
        end: new Date(),
      };
      
      const response = await overdueFollowService.getOverdueStatistics(timeRange);
      
      if (response.success && response.data) {
        setStatistics(response.data);
      }
    } catch (error) {
      console.error('Load statistics failed:', error);
    }
  };

  // Submit follow-up record
  const submitFollowUp = async (followUp: FollowUpRequest): Promise<void> => {
    try {
      setSubmitting(true);
      const response = await overdueFollowService.submitFollowUp(followUp);
      
      if (response.success) {
        message.success('跟进记录提交成功，客户状态已更新');
        
        // Update the customer in the list with enhanced status updates
        setCustomers(prev => prev.map(customer => {
          if (customer.customer.id === followUp.customerId) {
            // Determine new warning level based on follow-up result
            let newWarningLevel = customer.warningLevel;
            if (followUp.result === '已承诺还款') {
              newWarningLevel = customer.warningLevel === WarningLevel.CRITICAL ? WarningLevel.HIGH : 
                               customer.warningLevel === WarningLevel.HIGH ? WarningLevel.MEDIUM : WarningLevel.LOW;
            } else if (followUp.result === '拒绝还款') {
              newWarningLevel = WarningLevel.CRITICAL;
            }

            // Update priority based on result
            let newPriority = customer.priority;
            if (followUp.result === '已承诺还款') {
              newPriority = Math.max(1, customer.priority - 1);
            } else if (followUp.result === '拒绝还款' || followUp.result === '无法联系') {
              newPriority = Math.min(5, customer.priority + 1);
            }

            return {
              ...customer,
              lastFollowUp: new Date(),
              nextFollowUp: followUp.nextFollowUp,
              warningLevel: newWarningLevel,
              priority: newPriority,
              isUrgent: false, // Reset urgent status after follow-up
              followUpRecords: [
                {
                  id: `temp-${Date.now()}`,
                  customerId: followUp.customerId,
                  userId: user?.id || '',
                  userName: user?.username || '',
                  method: followUp.method,
                  content: followUp.content,
                  customerFeedback: followUp.customerFeedback,
                  result: followUp.result,
                  nextFollowUp: followUp.nextFollowUp,
                  status: 'COMPLETED' as any,
                  createdAt: new Date(),
                  updatedAt: new Date(),
                },
                ...customer.followUpRecords,
              ],
            };
          }
          return customer;
        }));

        // Show additional success message based on result
        if (followUp.result === '已承诺还款') {
          message.info('客户已承诺还款，风险等级已降低', 3);
        } else if (followUp.result === '拒绝还款') {
          message.warning('客户拒绝还款，已标记为高风险，建议升级处理', 5);
        } else if (followUp.nextFollowUp) {
          message.info(`已安排下次跟进时间：${followUp.nextFollowUp.toLocaleString()}`, 3);
        }
      } else {
        throw new Error(response.message || '提交失败');
      }
    } catch (error) {
      console.error('Submit follow-up failed:', error);
      message.error('提交跟进记录失败');
      throw error;
    } finally {
      setSubmitting(false);
    }
  };

  // Get follow-up history for a specific customer
  const getFollowUpHistory = async (customerId: string) => {
    try {
      const response = await overdueFollowService.getFollowUpHistory(customerId);
      
      if (response.success && response.data) {
        return response.data;
      } else {
        message.error('获取跟进历史失败');
        return [];
      }
    } catch (error) {
      console.error('Get follow-up history failed:', error);
      message.error('获取跟进历史失败');
      return [];
    }
  };

  // Assign customer to user
  const assignCustomer = async (customerId: string, userId: string) => {
    try {
      const response = await overdueFollowService.assignCustomerToUser(customerId, userId);
      
      if (response.success) {
        message.success('客户分配成功');
        
        // Update the customer in the list
        setCustomers(prev => prev.map(customer => {
          if (customer.customer.id === customerId) {
            return {
              ...customer,
              assignedTo: userId,
            };
          }
          return customer;
        }));
      } else {
        message.error(response.message || '客户分配失败');
      }
    } catch (error) {
      console.error('Assign customer failed:', error);
      message.error('客户分配失败');
    }
  };

  // Initialize data on mount
  useEffect(() => {
    if (user) {
      // Load customers assigned to current user
      loadOverdueCustomers(user.id);
      loadStatistics();
    }
  }, [user]);

  return {
    customers,
    statistics,
    loading,
    submitting,
    loadOverdueCustomers,
    loadStatistics,
    submitFollowUp,
    getFollowUpHistory,
    assignCustomer,
    refresh: () => {
      if (user) {
        loadOverdueCustomers(user.id);
        loadStatistics();
      }
    },
  };
};