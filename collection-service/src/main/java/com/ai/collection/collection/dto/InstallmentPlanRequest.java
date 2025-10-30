package com.ai.collection.collection.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

/**
 * 分期方案推荐请求
 */
public class InstallmentPlanRequest {

    @NotNull(message = "客户ID不能为空")
    @Positive(message = "客户ID必须为正数")
    private Long customerId;

    @NotNull(message = "逾期金额不能为空")
    @Positive(message = "逾期金额必须为正数")
    private BigDecimal overdueAmount;

    private Integer overdueDays;
    private String financialSituation; // 财务状况描述
    private String preferredTerms; // 偏好条件
    private String constraints; // 约束条件
    private boolean urgent; // 是否紧急

    public InstallmentPlanRequest() {}

    public InstallmentPlanRequest(Long customerId, BigDecimal overdueAmount) {
        this.customerId = customerId;
        this.overdueAmount = overdueAmount;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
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

    public String getFinancialSituation() {
        return financialSituation;
    }

    public void setFinancialSituation(String financialSituation) {
        this.financialSituation = financialSituation;
    }

    public String getPreferredTerms() {
        return preferredTerms;
    }

    public void setPreferredTerms(String preferredTerms) {
        this.preferredTerms = preferredTerms;
    }

    public String getConstraints() {
        return constraints;
    }

    public void setConstraints(String constraints) {
        this.constraints = constraints;
    }

    public boolean isUrgent() {
        return urgent;
    }

    public void setUrgent(boolean urgent) {
        this.urgent = urgent;
    }
}