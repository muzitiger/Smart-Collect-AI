// System monitoring related types

export enum ServiceHealth {
  HEALTHY = 'HEALTHY',
  DEGRADED = 'DEGRADED',
  UNHEALTHY = 'UNHEALTHY',
  UNKNOWN = 'UNKNOWN',
}

export enum AlertLevel {
  INFO = 'INFO',
  WARNING = 'WARNING',
  ERROR = 'ERROR',
  CRITICAL = 'CRITICAL',
}

export interface ServiceStatus {
  name: string;
  displayName: string;
  status: ServiceHealth;
  responseTime: number;
  errorRate: number;
  uptime: number;
  lastCheck: Date;
  version: string;
  endpoint: string;
  dependencies: string[];
}

export interface SystemMetrics {
  cpu: number;
  memory: number;
  disk: number;
  network: NetworkMetrics;
  database: DatabaseMetrics;
  timestamp: Date;
}

export interface NetworkMetrics {
  inbound: number;
  outbound: number;
  latency: number;
  packetsLost: number;
}

export interface DatabaseMetrics {
  connections: number;
  maxConnections: number;
  queryTime: number;
  slowQueries: number;
  lockWaits: number;
}

export interface LogEntry {
  id: string;
  serviceName: string;
  level: AlertLevel;
  message: string;
  timestamp: Date;
  metadata?: Record<string, any>;
  stackTrace?: string;
}

export interface SystemAlert {
  id: string;
  serviceName: string;
  alertType: string;
  level: AlertLevel;
  message: string;
  description: string;
  triggeredAt: Date;
  resolvedAt?: Date;
  isResolved: boolean;
  metadata?: Record<string, any>;
}

export interface HealthCheckResult {
  service: string;
  status: ServiceHealth;
  checks: HealthCheck[];
  timestamp: Date;
}

export interface HealthCheck {
  name: string;
  status: ServiceHealth;
  message?: string;
  duration: number;
}
