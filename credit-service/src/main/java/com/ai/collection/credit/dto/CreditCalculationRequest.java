package com.ai.collection.credit.dto;

import jakarta.validation.constraints.NotNull;

/**
 * 信用分计算请求DTO
 */
public class CreditCalculationRequest {
    
    @NotNull(message = "客户ID不能为空")
    private Long customerId;
    
    private String calculatedBy;
    
    private String remarks;

    // 默认构造函数
    public CreditCalculationRequest() {}

    // 构造函数
    public CreditCalculationRequest(Long customerId, String calculatedBy) {
        this.customerId = customerId;
        this.calculatedBy = calculatedBy;
    }

    // Getters and Setters
    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public String getCalculatedBy() {
        return calculatedBy;
    }

    public void setCalculatedBy(String calculatedBy) {
        this.calculatedBy = calculatedBy;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }
}