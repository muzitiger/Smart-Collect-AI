package com.ai.collection.collection.dto;

import com.ai.collection.common.enums.CollectionStage;
import com.ai.collection.common.enums.CollectionStatus;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 催收任务响应DTO
 */
@Schema(description = "催收任务信息")
public class CollectionTaskResponse {

    @Schema(description = "催收任务ID")
    private Long id;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "客户编码")
    private String customerCode;

    @Schema(description = "客户名称")
    private String customerName;

    @Schema(description = "逾期账户ID")
    private Long overdueAccountId;

    @Schema(description = "订单号")
    private String orderNumber;

    @Schema(description = "逾期金额")
    private BigDecimal overdueAmount;

    @Schema(description = "逾期天数")
    private Integer overdueDays;

    @Schema(description = "催收阶段")
    private CollectionStage stage;

    @Schema(description = "催收状态")
    private CollectionStatus status;

    @Schema(description = "下次行动时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime nextActionDate;

    @Schema(description = "分配人")
    private String assignedTo;

    @Schema(description = "优先级")
    private Integer priority;

    @Schema(description = "任务描述")
    private String description;

    @Schema(description = "备注")
    private String notes;

    @Schema(description = "暂停原因")
    private String pauseReason;

    @Schema(description = "暂停至")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime pauseUntil;

    @Schema(description = "是否活跃")
    private Boolean isActive;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;

    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;

    // 默认构造函数
    public CollectionTaskResponse() {}

    // 全参构造函数
    public CollectionTaskResponse(Long id, Long customerId, String customerCode, String customerName,
                                 Long overdueAccountId, String orderNumber, BigDecimal overdueAmount,
                                 Integer overdueDays, CollectionStage stage, CollectionStatus status,
                                 LocalDateTime nextActionDate, String assignedTo, Integer priority,
                                 String description, String notes, String pauseReason,
                                 LocalDateTime pauseUntil, Boolean isActive,
                                 LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.customerId = customerId;
        this.customerCode = customerCode;
        this.customerName = customerName;
        this.overdueAccountId = overdueAccountId;
        this.orderNumber = orderNumber;
        this.overdueAmount = overdueAmount;
        this.overdueDays = overdueDays;
        this.stage = stage;
        this.status = status;
        this.nextActionDate = nextActionDate;
        this.assignedTo = assignedTo;
        this.priority = priority;
        this.description = description;
        this.notes = notes;
        this.pauseReason = pauseReason;
        this.pauseUntil = pauseUntil;
        this.isActive = isActive;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public Long getOverdueAccountId() {
        return overdueAccountId;
    }

    public void setOverdueAccountId(Long overdueAccountId) {
        this.overdueAccountId = overdueAccountId;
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

    public CollectionStage getStage() {
        return stage;
    }

    public void setStage(CollectionStage stage) {
        this.stage = stage;
    }

    public CollectionStatus getStatus() {
        return status;
    }

    public void setStatus(CollectionStatus status) {
        this.status = status;
    }

    public LocalDateTime getNextActionDate() {
        return nextActionDate;
    }

    public void setNextActionDate(LocalDateTime nextActionDate) {
        this.nextActionDate = nextActionDate;
    }

    public String getAssignedTo() {
        return assignedTo;
    }

    public void setAssignedTo(String assignedTo) {
        this.assignedTo = assignedTo;
    }

    public Integer getPriority() {
        return priority;
    }

    public void setPriority(Integer priority) {
        this.priority = priority;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public String getPauseReason() {
        return pauseReason;
    }

    public void setPauseReason(String pauseReason) {
        this.pauseReason = pauseReason;
    }

    public LocalDateTime getPauseUntil() {
        return pauseUntil;
    }

    public void setPauseUntil(LocalDateTime pauseUntil) {
        this.pauseUntil = pauseUntil;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}