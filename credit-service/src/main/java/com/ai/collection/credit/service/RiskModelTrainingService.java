package com.ai.collection.credit.service;

import com.ai.collection.common.entity.Customer;
import com.ai.collection.common.entity.CreditHistory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

/**
 * 风险模型训练服务
 * 负责训练和更新AI风险预测模型
 */
@Service
public class RiskModelTrainingService {
    
    private static final Logger logger = LoggerFactory.getLogger(RiskModelTrainingService.class);
    
    @Autowired
    private CustomerVectorService customerVectorService;
    
    // 模型参数存储
    private Map<String, Double> modelWeights = new HashMap<>();
    private LocalDateTime lastTrainingTime;
    
    /**
     * 训练风险预测模型
     */
    public ModelTrainingResult trainRiskModel(List<Customer> trainingData) {
        logger.info("开始训练风险预测模型: trainingDataSize={}", trainingData.size());
        
        try {
            // 1. 数据预处理
            List<TrainingExample> examples = preprocessTrainingData(trainingData);
            
            // 2. 特征提取
            Map<String, Double> featureWeights = extractFeatureWeights(examples);
            
            // 3. 模型训练
            TrainingMetrics metrics = performModelTraining(examples, featureWeights);
            
            // 4. 更新模型参数
            updateModelWeights(featureWeights);
            
            // 5. 记录训练结果
            lastTrainingTime = LocalDateTime.now();
            
            ModelTrainingResult result = ModelTrainingResult.builder()
                .trainingDataSize(trainingData.size())
                .accuracy(metrics.getAccuracy())
                .precision(metrics.getPrecision())
                .recall(metrics.getRecall())
                .f1Score(metrics.getF1Score())
                .trainingTime(lastTrainingTime)
                .modelVersion(generateModelVersion())
                .featureImportance(featureWeights)
                .build();
            
            logger.info("风险预测模型训练完成: accuracy={}, precision={}, recall={}", 
                metrics.getAccuracy(), metrics.getPrecision(), metrics.getRecall());
            
            return result;
            
        } catch (Exception e) {
            logger.error("风险预测模型训练失败", e);
            throw new RuntimeException("模型训练失败", e);
        }
    }
    
    /**
     * 预处理训练数据
     */
    private List<TrainingExample> preprocessTrainingData(List<Customer> customers) {
        return customers.stream()
            .map(this::createTrainingExample)
            .filter(example -> example.getLabel() != null)
            .toList();
    }
    
    /**
     * 创建训练样本
     */
    private TrainingExample createTrainingExample(Customer customer) {
        // 基于客户历史数据创建训练标签
        RiskLabel label = determineRiskLabel(customer);
        
        // 提取特征
        Map<String, Double> features = extractCustomerFeatures(customer);
        
        return TrainingExample.builder()
            .customerId(customer.getId())
            .features(features)
            .label(label)
            .build();
    }
    
    /**
     * 确定风险标签（基于历史数据）
     */
    private RiskLabel determineRiskLabel(Customer customer) {
        // 基于客户的历史逾期情况、信用分变化等确定风险标签
        // 这里简化处理，实际应该基于更复杂的历史数据分析
        
        if (customer.getCreditScore() != null) {
            if (customer.getCreditScore() < 30) {
                return RiskLabel.HIGH_RISK;
            } else if (customer.getCreditScore() < 50) {
                return RiskLabel.MEDIUM_RISK;
            } else {
                return RiskLabel.LOW_RISK;
            }
        }
        
        return RiskLabel.UNKNOWN;
    }
    
    /**
     * 提取客户特征
     */
    private Map<String, Double> extractCustomerFeatures(Customer customer) {
        Map<String, Double> features = new HashMap<>();
        
        // 信用分特征
        if (customer.getCreditScore() != null) {
            features.put("creditScore", customer.getCreditScore().doubleValue());
            features.put("creditScoreNormalized", customer.getCreditScore() / 100.0);
        }
        
        // 付款周期特征
        if (customer.getPaymentTermDays() != null) {
            features.put("paymentTermDays", customer.getPaymentTermDays().doubleValue());
            features.put("paymentTermRisk", calculatePaymentTermRisk(customer.getPaymentTermDays()));
        }
        
        // 年采购金额特征
        if (customer.getAnnualPurchaseAmount() != null) {
            features.put("annualPurchaseAmount", customer.getAnnualPurchaseAmount().doubleValue());
            features.put("purchaseAmountLevel", categorizePurchaseAmount(customer.getAnnualPurchaseAmount().doubleValue()));
        }
        
        // 客户类型特征
        features.put("customerTypeRisk", calculateCustomerTypeRisk(customer.getCustomerType()));
        
        // 信用等级特征
        features.put("creditLevelRisk", calculateCreditLevelRisk(customer.getCreditLevel()));
        
        // 合作时长特征
        if (customer.getCooperationStartDate() != null) {
            long cooperationDays = java.time.temporal.ChronoUnit.DAYS.between(
                customer.getCooperationStartDate(), java.time.LocalDate.now());
            features.put("cooperationDays", (double) cooperationDays);
            features.put("cooperationStability", calculateCooperationStability(cooperationDays));
        }
        
        // 特殊状态特征
        features.put("isWhitelisted", customer.getWhitelistStatus() != null && 
            customer.getWhitelistStatus().isActive() ? 1.0 : 0.0);
        features.put("hasQualityDeposit", customer.getQualityDeposits() != null && 
            !customer.getQualityDeposits().isEmpty() ? 1.0 : 0.0);
        
        return features;
    }
    
    /**
     * 计算付款周期风险
     */
    private double calculatePaymentTermRisk(Integer paymentTermDays) {
        if (paymentTermDays <= 30) return 0.1;
        if (paymentTermDays <= 60) return 0.3;
        if (paymentTermDays <= 90) return 0.5;
        if (paymentTermDays <= 120) return 0.7;
        return 0.9;
    }
    
    /**
     * 分类采购金额
     */
    private double categorizePurchaseAmount(double amount) {
        if (amount >= 10000000) return 0.1; // 1000万以上，低风险
        if (amount >= 5000000) return 0.2;  // 500万以上
        if (amount >= 1000000) return 0.3;  // 100万以上
        if (amount >= 500000) return 0.5;   // 50万以上
        if (amount >= 100000) return 0.7;   // 10万以上
        return 0.9; // 10万以下，高风险
    }
    
    /**
     * 计算客户类型风险
     */
    private double calculateCustomerTypeRisk(com.ai.collection.common.enums.CustomerType customerType) {
        return switch (customerType) {
            case STRATEGIC_PARTNER -> 0.1;
            case LONG_TERM_PARTNER -> 0.2;
            case REGULAR_CUSTOMER -> 0.4;
            case NEW_CUSTOMER -> 0.7;
            case RISK_WARNING_CUSTOMER -> 0.9;
        };
    }
    
    /**
     * 计算信用等级风险
     */
    private double calculateCreditLevelRisk(com.ai.collection.common.enums.CreditLevel creditLevel) {
        return switch (creditLevel) {
            case A -> 0.1;
            case B -> 0.2;
            case C -> 0.4;
            case D -> 0.7;
            case E -> 0.9;
        };
    }
    
    /**
     * 计算合作稳定性
     */
    private double calculateCooperationStability(long cooperationDays) {
        if (cooperationDays >= 1095) return 0.9; // 3年以上
        if (cooperationDays >= 730) return 0.7;  // 2年以上
        if (cooperationDays >= 365) return 0.5;  // 1年以上
        if (cooperationDays >= 180) return 0.3;  // 半年以上
        return 0.1; // 半年以下
    }
    
    /**
     * 提取特征权重
     */
    private Map<String, Double> extractFeatureWeights(List<TrainingExample> examples) {
        Map<String, Double> weights = new HashMap<>();
        
        // 简化的特征重要性计算
        // 实际应该使用更复杂的机器学习算法
        weights.put("creditScore", 0.25);
        weights.put("paymentTermRisk", 0.20);
        weights.put("customerTypeRisk", 0.15);
        weights.put("creditLevelRisk", 0.15);
        weights.put("purchaseAmountLevel", 0.10);
        weights.put("cooperationStability", 0.10);
        weights.put("isWhitelisted", 0.03);
        weights.put("hasQualityDeposit", 0.02);
        
        return weights;
    }
    
    /**
     * 执行模型训练
     */
    private TrainingMetrics performModelTraining(List<TrainingExample> examples, 
                                               Map<String, Double> featureWeights) {
        // 简化的模型训练过程
        // 实际应该使用机器学习框架进行训练
        
        int correctPredictions = 0;
        int totalPredictions = examples.size();
        
        for (TrainingExample example : examples) {
            double predictedRisk = calculateRiskScore(example.getFeatures(), featureWeights);
            RiskLabel predictedLabel = convertScoreToLabel(predictedRisk);
            
            if (predictedLabel == example.getLabel()) {
                correctPredictions++;
            }
        }
        
        double accuracy = (double) correctPredictions / totalPredictions;
        
        return TrainingMetrics.builder()
            .accuracy(accuracy)
            .precision(accuracy) // 简化处理
            .recall(accuracy)    // 简化处理
            .f1Score(accuracy)   // 简化处理
            .build();
    }
    
    /**
     * 计算风险分数
     */
    private double calculateRiskScore(Map<String, Double> features, Map<String, Double> weights) {
        double score = 0.0;
        
        for (Map.Entry<String, Double> feature : features.entrySet()) {
            Double weight = weights.get(feature.getKey());
            if (weight != null) {
                score += feature.getValue() * weight;
            }
        }
        
        return Math.max(0.0, Math.min(1.0, score)); // 限制在[0,1]范围内
    }
    
    /**
     * 将分数转换为标签
     */
    private RiskLabel convertScoreToLabel(double score) {
        if (score >= 0.7) return RiskLabel.HIGH_RISK;
        if (score >= 0.4) return RiskLabel.MEDIUM_RISK;
        return RiskLabel.LOW_RISK;
    }
    
    /**
     * 更新模型权重
     */
    private void updateModelWeights(Map<String, Double> newWeights) {
        this.modelWeights.clear();
        this.modelWeights.putAll(newWeights);
    }
    
    /**
     * 生成模型版本号
     */
    private String generateModelVersion() {
        return "v" + System.currentTimeMillis();
    }
    
    /**
     * 获取当前模型权重
     */
    public Map<String, Double> getCurrentModelWeights() {
        return new HashMap<>(modelWeights);
    }
    
    /**
     * 获取最后训练时间
     */
    public LocalDateTime getLastTrainingTime() {
        return lastTrainingTime;
    }
    
    // 内部类定义
    public enum RiskLabel {
        LOW_RISK, MEDIUM_RISK, HIGH_RISK, UNKNOWN
    }
}