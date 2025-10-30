package com.ai.collection.customer.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 质保金响应DTO
 */
public class QualityDepositResponse {
    
    private Long id;
    private Long customerId;
    private String customerName;
    private String customerCode;
    private BigDecimal depositAmount;
    private String contractNumber;
    private String projectName;
    private LocalDate dueDate;
    private LocalDate depositDate;
    private Boolean isActive;
    private LocalDate releaseDate;
    private BigDecimal releaseAmount;
    private String remarks;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String createdBy;
    private String updatedBy;
    
    // 计算字段
    private Integer daysUntilExpiry;
    private Boolean isExpired;
    private Boolean isExpiringSoon;
    private BigDecimal effectiveAmount;
    private String status;

    // 默认构造函数
    public QualityDepositResponse() {}

    // 构造函数
    public QualityDepositResponse(Long id, Long customerId, String customerName, String customerCode,
                                BigDecimal depositAmount, String contractNumber, String projectName,
                                LocalDate dueDate, LocalDate depositDate, Boolean isActive) {
        this.id = id;
        this.customerId = customerId;
        this.customerName = customerName;
        this.customerCode = customerCode;
        this.depositAmount = depositAmount;
        this.contractNumber = contractNumber;
        this.projectName = projectName;
        this.dueDate = dueDate;
        this.depositDate = depositDate;
        this.isActive = isActive;
        
        // 计算派生字段
        calculateDerivedFields();
    }

    /**
     * 计算派生字段
     */
    private void calculateDerivedFields() {
        LocalDate now = LocalDate.now();
        
        if (dueDate != null) {
            this.daysUntilExpiry = (int) now.until(dueDate).getDays();
            this.isExpired = now.isAfter(dueDate);
            this.isExpiringSoon = !isExpired && daysUntilExpiry <= 30 && daysUntilExpiry >= 0;
        }
        
        // 计算有效金额
        if (isActive && !isExpired && releaseDate == null) {
            this.effectiveAmount = depositAmount;
        } else {
            this.effectiveAmount = BigDecimal.ZERO;
        }
        
        // 计算状态
        if (releaseDate != null) {
            this.status = "已释放";
        } else if (isExpired) {
            this.status = "已到期";
        } else if (isExpiringSoon) {
            this.status = "即将到期";
        } else if (isActive) {
            this.status = "有效";
        } else {
            this.status = "无效";
        }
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

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getCustomerCode() {
        return customerCode;
    }

    public void setCustomerCode(String customerCode) {
        this.customerCode = customerCode;
    }

    public BigDecimal getDepositAmount() {
        return depositAmount;
    }

    public void setDepositAmount(BigDecimal depositAmount) {
        this.depositAmount = depositAmount;
        calculateDerivedFields();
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
        calculateDerivedFields();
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
        calculateDerivedFields();
    }

    public LocalDate getReleaseDate() {
        return releaseDate;
    }

    public void setReleaseDate(LocalDate releaseDate) {
        this.releaseDate = releaseDate;
        calculateDerivedFields();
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

    public Integer getDaysUntilExpiry() {
        return daysUntilExpiry;
    }

    public void setDaysUntilExpiry(Integer daysUntilExpiry) {
        this.daysUntilExpiry = daysUntilExpiry;
    }

    public Boolean getIsExpired() {
        return isExpired;
    }

    public void setIsExpired(Boolean isExpired) {
        this.isExpired = isExpired;
    }

    public Boolean getIsExpiringSoon() {
        return isExpiringSoon;
    }

    public void setIsExpiringSoon(Boolean isExpiringSoon) {
        this.isExpiringSoon = isExpiringSoon;
    }

    public BigDecimal getEffectiveAmount() {
        return effectiveAmount;
    }

    public void setEffectiveAmount(BigDecimal effectiveAmount) {
        this.effectiveAmount = effectiveAmount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}