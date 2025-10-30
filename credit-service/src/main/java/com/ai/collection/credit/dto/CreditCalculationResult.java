package com.ai.collection.credit.dto;

import com.ai.collection.common.entity.CreditScoreCalculation;
import com.ai.collection.common.enums.CreditLevel;

import java.time.LocalDateTime;

/**
 * 信用分计算结果DTO
 */
public class CreditCalculationResult {
    
    private Long customerId;
    private Integer creditScore;
    private CreditLevel creditLevel;
    private CreditScoreCalculation calculationDetails;
    private LocalDateTime calculatedAt;
    private String message;

    // 默认构造函数
    public CreditCalculationResult() {}

    // 构造函数
    public CreditCalculationResult(Long customerId, Integer creditScore, CreditLevel creditLevel,
                                 CreditScoreCalculation calculationDetails, LocalDateTime calculatedAt) {
        this.customerId = customerId;
        this.creditScore = creditScore;
        this.creditLevel = creditLevel;
        this.calculationDetails = calculationDetails;
        this.calculatedAt = calculatedAt;
        this.message = "信用分计算成功";
    }

    // 便利方法：获取信用等级描述
    public String getCreditLevelDescription() {
        return creditLevel != null ? creditLevel.getDescription() : null;
    }

    // 便利方法：获取付款条件天数
    public Integer getPaymentTermDays() {
        return creditLevel != null ? creditLevel.getPaymentTermDays() : null;
    }

    // Getters and Setters
    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public Integer getCreditScore() {
        return creditScore;
    }

    public void setCreditScore(Integer creditScore) {
        this.creditScore = creditScore;
    }

    public CreditLevel getCreditLevel() {
        return creditLevel;
    }

    public void setCreditLevel(CreditLevel creditLevel) {
        this.creditLevel = creditLevel;
    }

    public CreditScoreCalculation getCalculationDetails() {
        return calculationDetails;
    }

    public void setCalculationDetails(CreditScoreCalculation calculationDetails) {
        this.calculationDetails = calculationDetails;
    }

    public LocalDateTime getCalculatedAt() {
        return calculatedAt;
    }

    public void setCalculatedAt(LocalDateTime calculatedAt) {
        this.calculatedAt = calculatedAt;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}