import { useState, useEffect, useCallback } from 'react';
import { useQuery } from '@tanstack/react-query';
import { dashboardService } from '../services/api/dashboard';
import { DashboardMetrics } from '../types/api';
import { TimeRange } from '../types/common';
import dayjs from 'dayjs';

export interface UseDashboardOptions {
  autoRefresh?: boolean;
  refreshInterval?: number;
  enableRealtime?: boolean;
}

export interface UseDashboardReturn {
  metrics: DashboardMetrics | null;
  loading: boolean;
  error: Error | null;
  timeRange: TimeRange;
  setTimeRange: (range: TimeRange) => void;
  refresh: () => void;
  lastUpdated: Date | null;
}

const defaultTimeRange: TimeRange = {
  start: dayjs().subtract(29, 'day').startOf('day').toDate(),
  end: dayjs().endOf('day').toDate(),
};

export const useDashboard = (options: UseDashboardOptions = {}): UseDashboardReturn => {
  const {
    autoRefresh = true,
    refreshInterval = 30000, // 30 seconds
    enableRealtime = true,
  } = options;

  const [timeRange, setTimeRange] = useState<TimeRange>(defaultTimeRange);
  const [lastUpdated, setLastUpdated] = useState<Date | null>(null);

  // Query for dashboard metrics
  const {
    data: metricsResponse,
    isLoading,
    error,
    refetch,
  } = useQuery({
    queryKey: ['dashboard-metrics', timeRange],
    queryFn: () => dashboardService.getMetrics(timeRange),
    refetchInterval: autoRefresh ? refreshInterval : false,
    refetchIntervalInBackground: true,
    staleTime: 10000, // Consider data stale after 10 seconds
    gcTime: 300000, // Keep in cache for 5 minutes
  });

  // Real-time updates via Server-Sent Events
  useEffect(() => {
    if (!enableRealtime) return;

    let eventSource: EventSource | null = null;

    try {
      eventSource = dashboardService.subscribeToUpdates();
      
      eventSource.onmessage = (event) => {
        try {
          const data = JSON.parse(event.data);
          if (data.type === 'metrics-update') {
            // Trigger a refetch when real-time update is received
            refetch();
            setLastUpdated(new Date());
          }
        } catch (error) {
          console.warn('Failed to parse real-time update:', error);
        }
      };

      eventSource.onerror = (error) => {
        console.warn('Dashboard real-time connection error:', error);
      };
    } catch (error) {
      console.warn('Failed to establish real-time connection:', error);
    }

    return () => {
      if (eventSource) {
        eventSource.close();
      }
    };
  }, [enableRealtime, refetch]);

  // Update last updated time when data changes
  useEffect(() => {
    if (metricsResponse?.data) {
      setLastUpdated(new Date(metricsResponse.data.lastUpdated));
    }
  }, [metricsResponse]);

  const handleTimeRangeChange = useCallback((newRange: TimeRange) => {
    setTimeRange(newRange);
  }, []);

  const refresh = useCallback(() => {
    refetch();
  }, [refetch]);

  return {
    metrics: metricsResponse?.data || null,
    loading: isLoading,
    error: error as Error | null,
    timeRange,
    setTimeRange: handleTimeRangeChange,
    refresh,
    lastUpdated,
  };
};