package com.ai.collection.common.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 质保金实体类
 */
@Entity
@Table(name = "quality_deposits", indexes = {
    @Index(name = "idx_customer_id", columnList = "customer_id"),
    @Index(name = "idx_due_date", columnList = "due_date"),
    @Index(name = "idx_is_active", columnList = "is_active")
})
public class QualityDeposit {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;
    
    @NotNull(message = "质保金金额不能为空")
    @Positive(message = "质保金金额必须大于0")
    @Column(name = "deposit_amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal depositAmount;
    
    @Column(name = "contract_number", length = 100)
    private String contractNumber;
    
    @Column(name = "project_name", length = 200)
    private String projectName;
    
    @NotNull(message = "质保金到期日不能为空")
    @Column(name = "due_date", nullable = false)
    private LocalDate dueDate;
    
    @Column(name = "deposit_date")
    private LocalDate depositDate;
    
    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;
    
    @Column(name = "release_date")
    private LocalDate releaseDate;
    
    @Column(name = "release_amount", precision = 15, scale = 2)
    private BigDecimal releaseAmount;
    
    @Column(name = "remarks", length = 500)
    private String remarks;
    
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
    public QualityDeposit() {}

    // 构造函数
    public QualityDeposit(Customer customer, BigDecimal depositAmount, LocalDate dueDate, 
                         String contractNumber, String projectName) {
        this.customer = customer;
        this.depositAmount = depositAmount;
        this.dueDate = dueDate;
        this.contractNumber = contractNumber;
        this.projectName = projectName;
        this.depositDate = LocalDate.now();
        this.isActive = true;
    }

    /**
     * 检查质保金是否有效（未到期且未释放）
     */
    public boolean isActive() {
        return isActive && (releaseDate == null) && LocalDate.now().isBefore(dueDate);
    }

    /**
     * 检查质保金是否已到期
     */
    public boolean isExpired() {
        return LocalDate.now().isAfter(dueDate);
    }

    /**
     * 释放质保金
     */
    public void release(BigDecimal releaseAmount) {
        this.releaseAmount = releaseAmount;
        this.releaseDate = LocalDate.now();
        this.isActive = false;
    }

    /**
     * 获取有效的质保金金额（未到期的金额）
     */
    public BigDecimal getEffectiveAmount() {
        if (!isActive()) {
            return BigDecimal.ZERO;
        }
        return depositAmount;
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

    public BigDecimal getDepositAmount() {
        return depositAmount;
    }

    public void setDepositAmount(BigDecimal depositAmount) {
        this.depositAmount = depositAmount;
    }

    public String getContractNumber() {
        return contractNumber;
    }

    public void setContractNumber(String contractNumber) {
        this.contractNumber = contractNumber;
    }

    public String getProjectName() {
        return projectName;
    }

    public void setProjectName(String projectName) {
        this.projectName = projectName;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public LocalDate getDepositDate() {
        return depositDate;
    }

    public void setDepositDate(LocalDate depositDate) {
        this.depositDate = depositDate;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public LocalDate getReleaseDate() {
        return releaseDate;
    }

    public void setReleaseDate(LocalDate releaseDate) {
        this.releaseDate = releaseDate;
    }

    public BigDecimal getReleaseAmount() {
        return releaseAmount;
    }

    public void setReleaseAmount(BigDecimal releaseAmount) {
        this.releaseAmount = releaseAmount;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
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