package com.ai.collection.common.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.time.LocalDateTime;

/**
 * 信用分计算详情值对象
 */
@Embeddable
public class CreditScoreCalculation {
    
    @Column(name = "internal_transaction_score")
    private Integer internalTransactionScore; // 内部交易数据得分 (55% 权重)
    
    @Column(name = "external_reputation_score")
    private Integer externalReputationScore;  // 外部舆情数据得分 (25% 权重)
    
    @Column(name = "financial_data_score")
    private Integer financialDataScore;       // 财务数据得分 (20% 权重)
    
    @Column(name = "total_score")
    private Integer totalScore;
    
    @Column(name = "calculated_at")
    private LocalDateTime calculatedAt;
    
    @Column(name = "calculation_details", length = 1000)
    private String calculationDetails;

    // 默认构造函数
    public CreditScoreCalculation() {}

    public CreditScoreCalculation(Integer internalTransactionScore, 
                                Integer externalReputationScore, 
                                Integer financialDataScore, 
                                String calculationDetails) {
        this.internalTransactionScore = internalTransactionScore;
        this.externalReputationScore = externalReputationScore;
        this.financialDataScore = financialDataScore;
        this.calculationDetails = calculationDetails;
        this.calculatedAt = LocalDateTime.now();
        this.totalScore = calculateTotalScore();
    }

    /**
     * 计算总分 (内部交易55% + 外部舆情25% + 财务数据20%)
     */
    private Integer calculateTotalScore() {
        if (internalTransactionScore == null) return null;
        
        double total = internalTransactionScore * 0.55;
        
        if (externalReputationScore != null) {
            total += externalReputationScore * 0.25;
        }
        
        if (financialDataScore != null) {
            total += financialDataScore * 0.20;
        }
        
        return (int) Math.round(total);
    }

    // Getters and Setters
    public Integer getInternalTransactionScore() {
        return internalTransactionScore;
    }

    public void setInternalTransactionScore(Integer internalTransactionScore) {
        this.internalTransactionScore = internalTransactionScore;
        this.totalScore = calculateTotalScore();
    }

    public Integer getExternalReputationScore() {
        return externalReputationScore;
    }

    public void setExternalReputationScore(Integer externalReputationScore) {
        this.externalReputationScore = externalReputationScore;
        this.totalScore = calculateTotalScore();
    }

    public Integer getFinancialDataScore() {
        return financialDataScore;
    }

    public void setFinancialDataScore(Integer financialDataScore) {
        this.financialDataScore = financialDataScore;
        this.totalScore = calculateTotalScore();
    }

    public Integer getTotalScore() {
        return totalScore;
    }

    public LocalDateTime getCalculatedAt() {
        return calculatedAt;
    }

    public void setCalculatedAt(LocalDateTime calculatedAt) {
        this.calculatedAt = calculatedAt;
    }

    public String getCalculationDetails() {
        return calculationDetails;
    }

    public void setCalculationDetails(String calculationDetails) {
        this.calculationDetails = calculationDetails;
    }
}