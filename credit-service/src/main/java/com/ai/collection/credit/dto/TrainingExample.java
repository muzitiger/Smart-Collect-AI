package com.ai.collection.credit.dto;

import com.ai.collection.credit.service.RiskModelTrainingService.RiskLabel;
import lombok.Builder;
import lombok.Data;

import java.util.Map;

/**
 * 模型训练样本
 */
@Data
@Builder
public class TrainingExample {
    
    /**
     * 客户ID
     */
    private Long customerId;
    
    /**
     * 特征向量
     */
    private Map<String, Double> features;
    
    /**
     * 风险标签
     */
    private RiskLabel label;
    
    /**
     * 样本权重
     */
    private Double weight;
    
    /**
     * 样本创建时间
     */
    private java.time.LocalDateTime createdAt;
}