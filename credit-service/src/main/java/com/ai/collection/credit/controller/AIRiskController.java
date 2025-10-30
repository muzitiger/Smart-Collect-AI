package com.ai.collection.credit.controller;

import com.ai.collection.common.entity.Customer;
import com.ai.collection.credit.dto.RiskPredictionResult;
import com.ai.collection.credit.dto.ModelTrainingResult;
import com.ai.collection.credit.service.AIRiskPredictionService;
import com.ai.collection.credit.service.RiskModelTrainingService;
import com.ai.collection.credit.service.RiskVisualizationService;
import com.ai.collection.credit.service.CustomerVectorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * AI风险预警控制器
 */
@RestController
@RequestMapping("/api/v1/ai-risk")
@Tag(name = "AI风险预警", description = "AI风险预警相关接口")
public class AIRiskController {
    
    @Autowired
    private AIRiskPredictionService aiRiskPredictionService;
    
    @Autowired
    private RiskModelTrainingService riskModelTrainingService;
    
    @Autowired
    private RiskVisualizationService riskVisualizationService;
    
    @Autowired
    private CustomerVectorService customerVectorService;
    
    /**
     * 预测单个客户风险
     */
    @PostMapping("/predict/{customerId}")
    @Operation(summary = "预测客户风险", description = "基于AI模型预测指定客户的风险等级")
    public ResponseEntity<RiskPredictionResult> predictCustomerRisk(
            @Parameter(description = "客户ID") @PathVariable Long customerId) {
        
        // 这里需要根据customerId查询Customer对象
        // 简化处理，实际应该注入CustomerService
        Customer customer = new Customer();
        customer.setId(customerId);
        
        RiskPredictionResult result = aiRiskPredictionService.predictCustomerRisk(customer);
        return ResponseEntity.ok(result);
    }
    
    /**
     * 批量预测客户风险
     */
    @PostMapping("/predict/batch")
    @Operation(summary = "批量预测客户风险", description = "批量预测多个客户的风险等级")
    public ResponseEntity<List<RiskPredictionResult>> batchPredictRisk(
            @RequestBody List<Long> customerIds) {
        
        // 简化处理，实际应该查询完整的Customer对象
        List<Customer> customers = customerIds.stream()
            .map(id -> {
                Customer customer = new Customer();
                customer.setId(id);
                return customer;
            })
            .toList();
        
        List<RiskPredictionResult> results = aiRiskPredictionService.batchPredictRisk(customers);
        return ResponseEntity.ok(results);
    }
    
    /**
     * 训练风险预测模型
     */
    @PostMapping("/model/train")
    @Operation(summary = "训练风险预测模型", description = "使用历史数据训练AI风险预测模型")
    public ResponseEntity<ModelTrainingResult> trainRiskModel() {
        
        // 这里需要获取训练数据
        // 简化处理，实际应该从数据库查询历史数据
        List<Customer> trainingData = List.of(); // 空列表，实际应该查询数据
        
        ModelTrainingResult result = riskModelTrainingService.trainRiskModel(trainingData);
        return ResponseEntity.ok(result);
    }
    
    /**
     * 获取模型信息
     */
    @GetMapping("/model/info")
    @Operation(summary = "获取模型信息", description = "获取当前风险预测模型的信息")
    public ResponseEntity<Map<String, Object>> getModelInfo() {
        
        Map<String, Object> modelInfo = Map.of(
            "modelWeights", riskModelTrainingService.getCurrentModelWeights(),
            "lastTrainingTime", riskModelTrainingService.getLastTrainingTime(),
            "status", "active"
        );
        
        return ResponseEntity.ok(modelInfo);
    }
    
    /**
     * 生成风险分布图表
     */
    @GetMapping("/visualization/distribution")
    @Operation(summary = "生成风险分布图表", description = "生成客户风险分布的可视化图表数据")
    public ResponseEntity<RiskVisualizationService.RiskDistributionChart> getRiskDistribution() {
        
        // 这里需要获取所有客户的风险预测结果
        // 简化处理
        List<RiskPredictionResult> predictions = List.of();
        
        RiskVisualizationService.RiskDistributionChart chart = 
            riskVisualizationService.generateRiskDistributionChart(predictions);
        
        return ResponseEntity.ok(chart);
    }
    
    /**
     * 生成风险趋势图表
     */
    @GetMapping("/visualization/trend")
    @Operation(summary = "生成风险趋势图表", description = "生成风险趋势分析的可视化图表数据")
    public ResponseEntity<RiskVisualizationService.RiskTrendChart> getRiskTrend(
            @Parameter(description = "开始日期") @RequestParam LocalDate startDate,
            @Parameter(description = "结束日期") @RequestParam LocalDate endDate) {
        
        // 这里需要获取历史风险数据
        // 简化处理
        Map<LocalDate, List<RiskPredictionResult>> historicalData = Map.of();
        
        RiskVisualizationService.RiskTrendChart chart = 
            riskVisualizationService.generateRiskTrendChart(historicalData);
        
        return ResponseEntity.ok(chart);
    }
    
    /**
     * 生成风险热力图
     */
    @GetMapping("/visualization/heatmap")
    @Operation(summary = "生成风险热力图", description = "生成风险分数分布的热力图数据")
    public ResponseEntity<RiskVisualizationService.RiskHeatmapData> getRiskHeatmap() {
        
        // 这里需要获取风险预测数据
        List<RiskPredictionResult> predictions = List.of();
        
        RiskVisualizationService.RiskHeatmapData heatmap = 
            riskVisualizationService.generateRiskHeatmap(predictions);
        
        return ResponseEntity.ok(heatmap);
    }
    
    /**
     * 生成风险预警报告
     */
    @GetMapping("/report")
    @Operation(summary = "生成风险预警报告", description = "生成完整的风险预警分析报告")
    public ResponseEntity<RiskVisualizationService.RiskWarningReport> getRiskWarningReport() {
        
        // 这里需要获取风险预测数据
        List<RiskPredictionResult> predictions = List.of();
        
        RiskVisualizationService.RiskWarningReport report = 
            riskVisualizationService.generateRiskWarningReport(predictions);
        
        return ResponseEntity.ok(report);
    }
    
    /**
     * 为客户创建向量索引
     */
    @PostMapping("/vector/index/{customerId}")
    @Operation(summary = "创建客户向量索引", description = "为指定客户创建特征向量索引")
    public ResponseEntity<Void> indexCustomer(
            @Parameter(description = "客户ID") @PathVariable Long customerId) {
        
        // 简化处理，实际应该查询完整的Customer对象
        Customer customer = new Customer();
        customer.setId(customerId);
        
        customerVectorService.indexCustomerProfile(customer);
        return ResponseEntity.ok().build();
    }
    
    /**
     * 批量创建向量索引
     */
    @PostMapping("/vector/index/batch")
    @Operation(summary = "批量创建向量索引", description = "为多个客户批量创建特征向量索引")
    public ResponseEntity<Void> batchIndexCustomers(@RequestBody List<Long> customerIds) {
        
        List<Customer> customers = customerIds.stream()
            .map(id -> {
                Customer customer = new Customer();
                customer.setId(id);
                return customer;
            })
            .toList();
        
        customerVectorService.batchIndexCustomers(customers);
        return ResponseEntity.ok().build();
    }
    
    /**
     * 查找相似客户
     */
    @GetMapping("/similar/{customerId}")
    @Operation(summary = "查找相似客户", description = "基于向量相似度查找相似客户")
    public ResponseEntity<List<Customer>> findSimilarCustomers(
            @Parameter(description = "客户ID") @PathVariable Long customerId,
            @Parameter(description = "返回数量") @RequestParam(defaultValue = "10") int limit) {
        
        Customer customer = new Customer();
        customer.setId(customerId);
        
        List<Customer> similarCustomers = customerVectorService.findSimilarCustomers(customer, limit);
        return ResponseEntity.ok(similarCustomers);
    }
}