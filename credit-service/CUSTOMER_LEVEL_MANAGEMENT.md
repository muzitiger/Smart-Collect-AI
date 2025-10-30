# 客户分类和等级管理服务

## 概述

客户分类和等级管理服务 (`CustomerLevelManagementService`) 是信用服务的核心组件，负责实现客户信用等级的自动化管理，包括初始等级分配、等级调整、信用修复和变更通知。

## 主要功能

### 1. 初始客户等级划分规则（A-E级）

根据客户类型自动分配初始信用等级：

- **战略客户 (STRATEGIC_PARTNER)**: B级 (75分，月结90天)
- **长期合作客户 (LONG_TERM_PARTNER)**: C级 (60分，月结60天)  
- **普通客户 (REGULAR_CUSTOMER)**: D级 (45分，月结30天)
- **新客户 (NEW_CUSTOMER)**: E级 (30分，款到发货)
- **风险预警客户 (RISK_WARNING_CUSTOMER)**: E级 (30分，款到发货)

### 2. 信用分与等级映射关系处理

信用等级根据信用分自动确定：

- **A级**: 90-100分，月结120天
- **B级**: 75-89分，月结90天
- **C级**: 60-74分，月结60天
- **D级**: 45-59分，月结30天
- **E级**: 30-44分，款到发货

### 3. 信用分修复规则逻辑

支持三种修复类型，每年最多修复2次：

#### 付款行为改善 (PAYMENT_IMPROVEMENT)
- **奖励分数**: +10分
- **条件**: 最近6个月付款行为显著改善

#### 业务规模增长 (BUSINESS_GROWTH)  
- **奖励分数**: +15分
- **条件**: 年采购金额超过100万元

#### 外部担保增信 (EXTERNAL_GUARANTEE)
- **奖励分数**: +20分
- **条件**: 提供有效的担保文件

### 4. 客户等级变更通知机制

当客户等级发生变化时，系统会自动发送通知：

- **销售团队**: 企业微信群组通知
- **财务部门**: 邮件通知
- **客户**: 等级提升时发送短信通知

## API 接口

### 分配初始等级
```http
POST /api/credit/level/assign-initial/{customerId}
```

### 根据信用分更新等级
```http
PUT /api/credit/level/update-by-score/{customerId}?newScore=80&updatedBy=USER
```

### 执行信用修复
```http
POST /api/credit/repair
Content-Type: application/json

{
  "customerId": 1,
  "repairType": "BUSINESS_GROWTH",
  "repairReason": "业务规模显著增长",
  "operatorId": "ADMIN",
  "supportingDocuments": ["document1.pdf"]
}
```

### 批量更新客户等级
```http
POST /api/credit/level/batch-update
```

### 获取客户等级信息
```http
GET /api/credit/level/{customerId}
```

## 业务规则

### 等级调整规则
1. 信用分变化时自动调整等级
2. 白名单客户跳过自动调整
3. 非活跃客户不参与等级管理

### 修复限制规则
1. 每年最多修复2次
2. 修复后分数不能超过100分
3. 非活跃客户不能申请修复
4. 需要满足特定修复条件

### 通知规则
1. 只有等级真正变化时才发送通知
2. 等级提升通知客户
3. 等级下调重点通知销售和财务

## 数据模型

### 信用历史记录 (CreditHistory)
记录所有信用变更的完整轨迹，包括：
- 变更前后的分数和等级
- 变更类型和原因
- 操作人员和时间
- 计算详情

### 信用分记录 (CreditScore)
存储信用分计算结果，包括：
- 当前信用分和等级
- 计算详情和时间
- 是否为当前有效记录

## 事件机制

系统使用Spring事件机制处理等级变更通知：

1. **事件发布**: `CustomerLevelManagementService` 发布 `CreditLevelChangeNotification` 事件
2. **事件处理**: `CreditLevelChangeNotificationService` 异步处理通知发送
3. **通知渠道**: 企业微信、邮件、短信等多渠道通知

## 测试覆盖

### 单元测试
- 初始等级分配测试
- 等级升降级测试  
- 信用修复功能测试
- 业务规则验证测试
- 异常情况处理测试

### 集成测试
- 完整业务流程测试
- 批量更新功能测试
- 数据一致性验证测试
- 修复频率限制测试

## 监控和日志

系统提供完整的操作日志和监控：

- **操作日志**: 记录所有等级变更操作
- **业务监控**: 监控等级分布和变更趋势
- **异常告警**: 异常情况自动告警
- **性能监控**: 批量操作性能监控

## 使用示例

```java
// 为新客户分配初始等级
Customer newCustomer = new Customer("CUST001", "新客户", CustomerType.NEW_CUSTOMER);
CreditLevel level = customerLevelManagementService.assignInitialCreditLevel(newCustomer);

// 根据信用分更新等级
boolean updated = customerLevelManagementService.updateCustomerLevelByScore(
    customerId, 80, "SYSTEM");

// 执行信用修复
CreditRepairRequest request = new CreditRepairRequest(
    customerId, RepairType.BUSINESS_GROWTH, "业务增长", "ADMIN");
CreditRepairResult result = customerLevelManagementService.repairCreditScore(request);

// 批量更新所有客户等级
customerLevelManagementService.batchUpdateCustomerLevels();
```