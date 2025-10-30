package com.ai.collection.collection.dto;

import com.ai.collection.common.enums.CollectionStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 每日跟进清单响应DTO
 */
public class DailyFollowUpListResponse {

    private LocalDate followUpDate;
    private String salesRepId;
    private String salesRepName;
    private Integer totalTasks;
    private Integer pendingTasks;
    private Integer overdueTasks;
    private BigDecimal totalOverdueAmount;
    private List<FollowUpTaskItem> tasks;
    private LocalDateTime generatedAt;

    // 默认构造函数
    public DailyFollowUpListResponse() {}

    // 构造函数
    public DailyFollowUpListResponse(LocalDate followUpDate, String salesRepId, String salesRepName) {
        this.followUpDate = followUpDate;
        this.salesRepId = salesRepId;
        this.salesRepName = salesRepName;
        this.generatedAt = LocalDateTime.now();
        this.totalTasks = 0;
        this.pendingTasks = 0;
        this.overdueTasks = 0;
        this.totalOverdueAmount = BigDecimal.ZERO;
    }

    /**
     * 跟进任务项
     */
    public static class FollowUpTaskItem {
        private Long taskId;
        private Long customerId;
        private String customerCode;
        private String customerName;
        private String customerPhone;
        private String customerEmail;
        private String orderNumber;
        private BigDecimal overdueAmount;
        private Integer overdueDays;
        private LocalDate dueDate;
        private CollectionStatus status;
        private LocalDateTime lastFollowUpTime;
        private String lastFollowUpResult;
        private Boolean isUrgent;
        private Integer priority;
        private String notes;

        // 默认构造函数
        public FollowUpTaskItem() {}

        // 构造函数
        public FollowUpTaskItem(Long taskId, Long customerId, String customerCode, 
                               String customerName, String orderNumber, 
                               BigDecimal overdueAmount, Integer overdueDays) {
            this.taskId = taskId;
            this.customerId = customerId;
            this.customerCode = customerCode;
            this.customerName = customerName;
            this.orderNumber = orderNumber;
            this.overdueAmount = overdueAmount;
            this.overdueDays = overdueDays;
            this.isUrgent = overdueDays > 10 || overdueAmount.compareTo(new BigDecimal("10000")) > 0;
        }

        // Getters and Setters
        public Long getTaskId() {
            return taskId;
        }

        public void setTaskId(Long taskId) {
            this.taskId = taskId;
        }

        public Long getCustomerId() {
            return customerId;
        }

        public void setCustomerId(Long customerId) {
            this.customerId = customerId;
        }

        public String getCustomerCode() {
            return customerCode;
        }

        public void setCustomerCode(String customerCode) {
            this.customerCode = customerCode;
        }

        public String getCustomerName() {
            return customerName;
        }

        public void setCustomerName(String customerName) {
            this.customerName = customerName;
        }

        public String getCustomerPhone() {
            return customerPhone;
        }

        public void setCustomerPhone(String customerPhone) {
            this.customerPhone = customerPhone;
        }

        public String getCustomerEmail() {
            return customerEmail;
        }

        public void setCustomerEmail(String customerEmail) {
            this.customerEmail = customerEmail;
        }

        public String getOrderNumber() {
            return orderNumber;
        }

        public void setOrderNumber(String orderNumber) {
            this.orderNumber = orderNumber;
        }

        public BigDecimal getOverdueAmount() {
            return overdueAmount;
        }

        public void setOverdueAmount(BigDecimal overdueAmount) {
            this.overdueAmount = overdueAmount;
        }

        public Integer getOverdueDays() {
            return overdueDays;
        }

        public void setOverdueDays(Integer overdueDays) {
            this.overdueDays = overdueDays;
        }

        public LocalDate getDueDate() {
            return dueDate;
        }

        public void setDueDate(LocalDate dueDate) {
            this.dueDate = dueDate;
        }

        public CollectionStatus getStatus() {
            return status;
        }

        public void setStatus(CollectionStatus status) {
            this.status = status;
        }

        public LocalDateTime getLastFollowUpTime() {
            return lastFollowUpTime;
        }

        public void setLastFollowUpTime(LocalDateTime lastFollowUpTime) {
            this.lastFollowUpTime = lastFollowUpTime;
        }

        public String getLastFollowUpResult() {
            return lastFollowUpResult;
        }

        public void setLastFollowUpResult(String lastFollowUpResult) {
            this.lastFollowUpResult = lastFollowUpResult;
        }

        public Boolean getIsUrgent() {
            return isUrgent;
        }

        public void setIsUrgent(Boolean isUrgent) {
            this.isUrgent = isUrgent;
        }

        public Integer getPriority() {
            return priority;
        }

        public void setPriority(Integer priority) {
            this.priority = priority;
        }

        public String getNotes() {
            return notes;
        }

        public void setNotes(String notes) {
            this.notes = notes;
        }
    }

    // Getters and Setters
    public LocalDate getFollowUpDate() {
        return followUpDate;
    }

    public void setFollowUpDate(LocalDate followUpDate) {
        this.followUpDate = followUpDate;
    }

    public String getSalesRepId() {
        return salesRepId;
    }

    public void setSalesRepId(String salesRepId) {
        this.salesRepId = salesRepId;
    }

    public String getSalesRepName() {
        return salesRepName;
    }

    public void setSalesRepName(String salesRepName) {
        this.salesRepName = salesRepName;
    }

    public Integer getTotalTasks() {
        return totalTasks;
    }

    public void setTotalTasks(Integer totalTasks) {
        this.totalTasks = totalTasks;
    }

    public Integer getPendingTasks() {
        return pendingTasks;
    }

    public void setPendingTasks(Integer pendingTasks) {
        this.pendingTasks = pendingTasks;
    }

    public Integer getOverdueTasks() {
        return overdueTasks;
    }

    public void setOverdueTasks(Integer overdueTasks) {
        this.overdueTasks = overdueTasks;
    }

    public BigDecimal getTotalOverdueAmount() {
        return totalOverdueAmount;
    }

    public void setTotalOverdueAmount(BigDecimal totalOverdueAmount) {
        this.totalOverdueAmount = totalOverdueAmount;
    }

    public List<FollowUpTaskItem> getTasks() {
        return tasks;
    }

    public void setTasks(List<FollowUpTaskItem> tasks) {
        this.tasks = tasks;
    }

    public LocalDateTime getGeneratedAt() {
        return generatedAt;
    }

    public void setGeneratedAt(LocalDateTime generatedAt) {
        this.generatedAt = generatedAt;
    }
}