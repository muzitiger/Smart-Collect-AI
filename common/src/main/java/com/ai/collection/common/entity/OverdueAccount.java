package com.ai.collection.common.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 逾期账户实体类
 */
@Entity
@Table(name = "overdue_accounts", indexes = {
    @Index(name = "idx_customer_id", columnList = "customer_id"),
    @Index(name = "idx_order_number", columnList = "order_number"),
    @Index(name = "idx_overdue_days", columnList = "overdue_days"),
    @Index(name = "idx_due_date", columnList = "due_date")
})
public class OverdueAccount {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotNull(message = "客户不能为空")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;
    
    @NotNull(message = "订单号不能为空")
    @Column(name = "order_number", nullable = false, length = 50)
    private String orderNumber;
    
    @NotNull(message = "订单金额不能为空")
    @Column(name = "order_amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal orderAmount;
    
    @Column(name = "paid_amount", precision = 15, scale = 2)
    private BigDecimal paidAmount = BigDecimal.ZERO;
    
    @NotNull(message = "逾期金额不能为空")
    @Column(name = "overdue_amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal overdueAmount;
    
    @NotNull(message = "到期日不能为空")
    @Column(name = "due_date", nullable = false)
    private LocalDate dueDate;
    
    @NotNull(message = "逾期天数不能为空")
    @Column(name = "overdue_days", nullable = false)
    private Integer overdueDays;
    
    // 质保金相关字段
    @Column(name = "quality_deposit_amount", precision = 15, scale = 2)
    private BigDecimal qualityDepositAmount = BigDecimal.ZERO;
    
    @Column(name = "quality_deposit_due_date")
    private LocalDate qualityDepositDueDate;
    
    // 计算字段：有效逾期金额（扣除质保金后的金额）
    @Column(name = "effective_overdue_amount", precision = 15, scale = 2)
    private BigDecimal effectiveOverdueAmount;
    
    @Column(name = "is_active")
    private Boolean isActive = true;
    
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
    
    @Column(name = "created_by", length = 50)
    private String createdBy;
    
    @Column(name = "updated_by", length = 50)
    private String updatedBy;

    // 默认构造函数
    public OverdueAccount() {}

    // 构造函数
    public OverdueAccount(Customer customer, String orderNumber, BigDecimal orderAmount, 
                         BigDecimal overdueAmount, LocalDate dueDate, Integer overdueDays) {
        this.customer = customer;
        this.orderNumber = orderNumber;
        this.orderAmount = orderAmount;
        this.overdueAmount = overdueAmount;
        this.dueDate = dueDate;
        this.overdueDays = overdueDays;
        this.isActive = true;
        calculateEffectiveOverdueAmount();
    }

    /**
     * 计算有效逾期金额（考虑质保金）
     */
    public void calculateEffectiveOverdueAmount() {
        BigDecimal qualityAmount = qualityDepositAmount != null ? qualityDepositAmount : BigDecimal.ZERO;
        
        // 如果质保金未到期，则从逾期金额中扣除质保金
        if (qualityDepositDueDate != null && LocalDate.now().isBefore(qualityDepositDueDate)) {
            this.effectiveOverdueAmount = overdueAmount.subtract(qualityAmount);
            if (this.effectiveOverdueAmount.compareTo(BigDecimal.ZERO) < 0) {
                this.effectiveOverdueAmount = BigDecimal.ZERO;
            }
        } else {
            this.effectiveOverdueAmount = overdueAmount;
        }
    }

    /**
     * 更新逾期天数
     */
    public void updateOverdueDays() {
        if (dueDate != null) {
            LocalDate now = LocalDate.now();
            if (now.isAfter(dueDate)) {
                this.overdueDays = (int) java.time.temporal.ChronoUnit.DAYS.between(dueDate, now);
            } else {
                this.overdueDays = 0;
            }
        }
    }

    /**
     * 检查是否需要催收（根据金额阈值和逾期天数）
     */
    public boolean needsCollection() {
        if (!isActive || effectiveOverdueAmount == null) {
            return false;
        }
        
        // 根据逾期天数和金额阈值判断
        if (overdueDays >= 1 && overdueDays <= 15) {
            return effectiveOverdueAmount.compareTo(new BigDecimal("1000")) >= 0;
        } else if (overdueDays >= 16 && overdueDays <= 30) {
            return effectiveOverdueAmount.compareTo(new BigDecimal("5000")) >= 0;
        } else if (overdueDays >= 31 && overdueDays <= 60) {
            return effectiveOverdueAmount.compareTo(new BigDecimal("10000")) >= 0;
        } else if (overdueDays > 60) {
            return effectiveOverdueAmount.compareTo(new BigDecimal("50000")) >= 0;
        }
        
        return false;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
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
        calculateEffectiveOverdueAmount();
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
        updateOverdueDays();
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
        calculateEffectiveOverdueAmount();
    }

    public LocalDate getQualityDepositDueDate() {
        return qualityDepositDueDate;
    }

    public void setQualityDepositDueDate(LocalDate qualityDepositDueDate) {
        this.qualityDepositDueDate = qualityDepositDueDate;
        calculateEffectiveOverdueAmount();
    }

    public BigDecimal getEffectiveOverdueAmount() {
        return effectiveOverdueAmount;
    }

    public void setEffectiveOverdueAmount(BigDecimal effectiveOverdueAmount) {
        this.effectiveOverdueAmount = effectiveOverdueAmount;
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

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public String getUpdatedBy() {
        return updatedBy;
    }

    public void setUpdatedBy(String updatedBy) {
        this.updatedBy = updatedBy;
    }
}