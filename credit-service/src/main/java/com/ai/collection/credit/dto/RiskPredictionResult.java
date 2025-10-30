package com.ai.collection.credit.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 风险预测结果
 */
@Data
@Builder
public class RiskPredictionResult {
    
    /**
     * 客户ID
     */
    private Long customerId;
    
    /**
     * 客户名称
     */
    private String customerName;
    
    /**
     * 风险分数 (0-1之间，越高风险越大)
     */
    private Double riskScore;
    
    /**
     * 风险等级
     */
    private RiskLevel riskLevel;
    
    /**
     * 预测置信度 (0-1之间，越高越可信)
     */
    private Double confidence;
    
    /**
     * 相似客户数量
     */
    private Integer similarCustomerCount;
    
    /**
     * 预测时间
     */
    private LocalDateTime predictionTime;
    
    /**
     * 风险因子列表
     */
    private List<String> riskFactors;
    
    /**
     * 风险管理建议
     */
    private List<String> recommendations;
    
    /**
     * 预测模型版本
     */
    private String modelVersion;
    
    /**
     * 额外信息
     */
    private String additionalInfo;
}