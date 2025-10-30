package com.ai.collection.collection.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 逾期账户响应DTO
 */
@Schema(description = "逾期账户信息")
public class OverdueAccountResponse {

    @Schema(description = "逾期账户ID")
    private Long id;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "客户编码")
    private String customerCode;

    @Schema(description = "客户名称")
    private String customerName;

    @Schema(description = "订单号")
    private String orderNumber;

    @Schema(description = "订单金额")
    private BigDecimal orderAmount;

    @Schema(description = "已付金额")
    private BigDecimal paidAmount;

    @Schema(description = "逾期金额")
    private BigDecimal overdueAmount;

    @Schema(description = "有效逾期金额（扣除质保金后）")
    private BigDecimal effectiveOverdueAmount;

    @Schema(description = "到期日")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate dueDate;

    @Schema(description = "逾期天数")
    private Integer overdueDays;

    @Schema(description = "质保金金额")
    private BigDecimal qualityDepositAmount;

    @Schema(description = "质保金到期日")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate qualityDepositDueDate;

    @Schema(description = "是否活跃")
    private Boolean isActive;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;

    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;

    // 默认构造函数
    public OverdueAccountResponse() {}

    // 全参构造函数
    public OverdueAccountResponse(Long id, Long customerId, String customerCode, String customerName,
                                 String orderNumber, BigDecimal orderAmount, BigDecimal paidAmount,
                                 BigDecimal overdueAmount, BigDecimal effectiveOverdueAmount,
                                 LocalDate dueDate, Integer overdueDays, BigDecimal qualityDepositAmount,
                                 LocalDate qualityDepositDueDate, Boolean isActive,
                                 LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.customerId = customerId;
        this.customerCode = customerCode;
        this.customerName = customerName;
        this.orderNumber = orderNumber;
        this.orderAmount = orderAmount;
        this.paidAmount = paidAmount;
        this.overdueAmount = overdueAmount;
        this.effectiveOverdueAmount = effectiveOverdueAmount;
        this.dueDate = dueDate;
        this.overdueDays = overdueDays;
        this.qualityDepositAmount = qualityDepositAmount;
        this.qualityDepositDueDate = qualityDepositDueDate;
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

    public String getOrderNumber() {
        return orderNumber;
    }

    public void setOrderNumber(String orderNumber) {
        this.orderNumber = orderNumber;
    }

    public BigDecimal getOrderAmount() {
        return orderAmount;
    }

    public void setOrderAmount(BigDecimal orderAmount) {
        this.orderAmount = orderAmount;
    }

    public BigDecimal getPaidAmount() {
        return paidAmount;
    }

    public void setPaidAmount(BigDecimal paidAmount) {
        this.paidAmount = paidAmount;
    }

    public BigDecimal getOverdueAmount() {
        return overdueAmount;
    }

    public void setOverdueAmount(BigDecimal overdueAmount) {
        this.overdueAmount = overdueAmount;
    }

    public BigDecimal getEffectiveOverdueAmount() {
        return effectiveOverdueAmount;
    }

    public void setEffectiveOverdueAmount(BigDecimal effectiveOverdueAmount) {
        this.effectiveOverdueAmount = effectiveOverdueAmount;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public Integer getOverdueDays() {
        return overdueDays;
    }

    public void setOverdueDays(Integer overdueDays) {
        this.overdueDays = overdueDays;
    }

    public BigDecimal getQualityDepositAmount() {
        return qualityDepositAmount;
    }

    public void setQualityDepositAmount(BigDecimal qualityDepositAmount) {
        this.qualityDepositAmount = qualityDepositAmount;
    }

    public LocalDate getQualityDepositDueDate() {
        return qualityDepositDueDate;
    }

    public void setQualityDepositDueDate(LocalDate qualityDepositDueDate) {
        this.qualityDepositDueDate = qualityDepositDueDate;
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