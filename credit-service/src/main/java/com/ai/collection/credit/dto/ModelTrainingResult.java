package com.ai.collection.credit.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * 模型训练结果
 */
@Data
@Builder
public class ModelTrainingResult {
    
    /**
     * 训练数据大小
     */
    private Integer trainingDataSize;
    
    /**
     * 模型准确率
     */
    private Double accuracy;
    
    /**
     * 模型精确率
     */
    private Double precision;
    
    /**
     * 模型召回率
     */
    private Double recall;
    
    /**
     * F1分数
     */
    private Double f1Score;
    
    /**
     * 训练时间
     */
    private LocalDateTime trainingTime;
    
    /**
     * 模型版本
     */
    private String modelVersion;
    
    /**
     * 特征重要性
     */
    private Map<String, Double> featureImportance;
    
    /**
     * 训练耗时（毫秒）
     */
    private Long trainingDurationMs;
    
    /**
     * 训练状态
     */
    private TrainingStatus status;
    
    /**
     * 错误信息
     */
    private String errorMessage;
    
    public enum TrainingStatus {
        SUCCESS, FAILED, IN_PROGRESS
    }
}