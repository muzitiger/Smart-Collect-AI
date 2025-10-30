package com.ai.collection.customer.dto;

import com.ai.collection.common.enums.WhitelistType;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;

/**
 * 白名单响应DTO
 */
public class WhitelistResponse {
    
    private Long id;
    private Long customerId;
    private String customerName;
    private String customerCode;
    private Boolean isActive;
    private LocalDate startDate;
    private LocalDate endDate;
    private Set<WhitelistType> exemptionTypes;
    private String reason;
    private String approvalDocument;
    private String approvedBy;
    private LocalDate approvalDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Integer daysUntilExpiry;
    private Boolean isExpiringSoon;

    // 默认构造函数
    public WhitelistResponse() {}

    // 构造函数
    public WhitelistResponse(Long id, Long customerId, String customerName, String customerCode,
                           Boolean isActive, LocalDate startDate, LocalDate endDate,
                           Set<WhitelistType> exemptionTypes, String reason, String approvedBy,
                           LocalDate approvalDate) {
        this.id = id;
        this.customerId = customerId;
        this.customerName = customerName;
        this.customerCode = customerCode;
        this.isActive = isActive;
        this.startDate = startDate;
        this.endDate = endDate;
        this.exemptionTypes = exemptionTypes;
        this.reason = reason;
        this.approvedBy = approvedBy;
        this.approvalDate = approvalDate;
        
        // 计算到期天数
        if (endDate != null) {
            this.daysUntilExpiry = (int) LocalDate.now().until(endDate).getDays();
            this.isExpiringSoon = this.daysUntilExpiry <= 7 && this.daysUntilExpiry >= 0;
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

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public Set<WhitelistType> getExemptionTypes() {
        return exemptionTypes;
    }

    public void setExemptionTypes(Set<WhitelistType> exemptionTypes) {
        this.exemptionTypes = exemptionTypes;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getApprovalDocument() {
        return approvalDocument;
    }

    public void setApprovalDocument(String approvalDocument) {
        this.approvalDocument = approvalDocument;
    }

    public String getApprovedBy() {
        return approvedBy;
    }

    public void setApprovedBy(String approvedBy) {
        this.approvedBy = approvedBy;
    }

    public LocalDate getApprovalDate() {
        return approvalDate;
    }

    public void setApprovalDate(LocalDate approvalDate) {
        this.approvalDate = approvalDate;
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

    public Integer getDaysUntilExpiry() {
        return daysUntilExpiry;
    }

    public void setDaysUntilExpiry(Integer daysUntilExpiry) {
        this.daysUntilExpiry = daysUntilExpiry;
    }

    public Boolean getIsExpiringSoon() {
        return isExpiringSoon;
    }

    public void setIsExpiringSoon(Boolean isExpiringSoon) {
        this.isExpiringSoon = isExpiringSoon;
    }
}