package com.ai.collection.credit.dto;

import lombok.Builder;
import lombok.Data;

/**
 * 模型训练指标
 */
@Data
@Builder
public class TrainingMetrics {
    
    /**
     * 准确率
     */
    private Double accuracy;
    
    /**
     * 精确率
     */
    private Double precision;
    
    /**
     * 召回率
     */
    private Double recall;
    
    /**
     * F1分数
     */
    private Double f1Score;
    
    /**
     * AUC值
     */
    private Double auc;
    
    /**
     * 损失值
     */
    private Double loss;
}