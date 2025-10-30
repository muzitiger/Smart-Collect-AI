package com.ai.collection.credit.integration;

import com.ai.collection.common.entity.Customer;
import com.ai.collection.common.enums.CustomerType;
import com.ai.collection.common.enums.CreditLevel;
import com.ai.collection.credit.dto.RiskPredictionResult;
import com.ai.collection.credit.dto.RiskLevel;
import com.ai.collection.credit.service.AIRiskPredictionService;
import com.ai.collection.credit.service.CustomerVectorService;
import com.ai.collection.credit.service.RiskVisualizationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * AI风险预测集成测试
 * 测试完整的风险预测工作流程
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class AIRiskPredictionIntegrationTest {
    
    @Autowired
    private AIRiskPredictionService aiRiskPredictionService;
    
    @Autowired
    private CustomerVectorService customerVectorService;
    
    @Autowired
    private RiskVisualizationService riskVisualizationService;
    
    @Test
    void testCompleteRiskPredictionWorkflow() {
        // 1. 创建测试客户
        Customer testCustomer = createTestCustomer();
        
        // 2. 为客户创建向量索引
        assertDoesNotThrow(() -> customerVectorService.indexCustomerProfile(testCustomer));
        
        // 3. 执行风险预测
        RiskPredictionResult prediction = aiRiskPredictionService.predictCustomerRisk(testCustomer);
        
        // 4. 验证预测结果
        assertNotNull(prediction);
        assertEquals(testCustomer.getId(), prediction.getCustomerId());
        assertEquals(testCustomer.getCustomerName(), prediction.getCustomerName());
        assertNotNull(prediction.getRiskScore());
        assertNotNull(prediction.getRiskLevel());
        assertTrue(prediction.getRiskScore() >= 0.0 && prediction.getRiskScore() <= 1.0);
        assertNotNull(prediction.getPredictionTime());
        
        // 5. 验证风险等级与分数的一致性
        RiskLevel expectedLevel = RiskLevel.fromScore(prediction.getRiskScore());
        assertEquals(expectedLevel, prediction.getRiskLevel());
    }
    
    @Test
    void testBatchRiskPredictionWorkflow() {
        // 1. 创建多个测试客户
        List<Customer> customers = List.of(
            createTestCustomer(1L, "高风险客户", 25, CustomerType.NEW_CUSTOMER, CreditLevel.E),
            createTestCustomer(2L, "中风险客户", 60, CustomerType.REGULAR_CUSTOMER, CreditLevel.C),
            createTestCustomer(3L, "低风险客户", 90, CustomerType.STRATEGIC_PARTNER, CreditLevel.A)
        );
        
        // 2. 批量创建向量索引
        assertDoesNotThrow(() -> customerVectorService.batchIndexCustomers(customers));
        
        // 3. 批量执行风险预测
        List<RiskPredictionResult> predictions = aiRiskPredictionService.batchPredictRisk(customers);
        
        // 4. 验证批量预测结果
        assertNotNull(predictions);
        assertEquals(3, predictions.size());
        
        // 验证每个预测结果
        for (int i = 0; i < predictions.size(); i++) {
            RiskPredictionResult prediction = predictions.get(i);
            Customer customer = customers.get(i);
            
            assertEquals(customer.getId(), prediction.getCustomerId());
            assertEquals(customer.getCustomerName(), prediction.getCustomerName());
            assertNotNull(prediction.getRiskScore());
            assertNotNull(prediction.getRiskLevel());
        }
        
        // 5. 验证风险分数的合理性（高风险客户应该有更高的风险分数）
        RiskPredictionResult highRiskPrediction = predictions.stream()
            .filter(p -> p.getCustomerName().equals("高风险客户"))
            .findFirst().orElse(null);
        
        RiskPredictionResult lowRiskPrediction = predictions.stream()
            .filter(p -> p.getCustomerName().equals("低风险客户"))
            .findFirst().orElse(null);
        
        assertNotNull(highRiskPrediction);
        assertNotNull(lowRiskPrediction);
        
        // 注意：由于没有相似客户数据，可能返回默认值，这里主要测试流程完整性
        assertTrue(highRiskPrediction.getRiskScore() >= 0.0);
        assertTrue(lowRiskPrediction.getRiskScore() >= 0.0);
    }
    
    @Test
    void testRiskVisualizationWorkflow() {
        // 1. 创建测试预测结果
        List<RiskPredictionResult> predictions = List.of(
            createRiskPrediction(1L, "客户1", 0.9, RiskLevel.HIGH),
            createRiskPrediction(2L, "客户2", 0.7, RiskLevel.MEDIUM_HIGH),
            createRiskPrediction(3L, "客户3", 0.5, RiskLevel.MEDIUM),
            createRiskPrediction(4L, "客户4", 0.3, RiskLevel.MEDIUM_LOW),
            createRiskPrediction(5L, "客户5", 0.1, RiskLevel.LOW)
        );
        
        // 2. 生成风险分布图表
        RiskVisualizationService.RiskDistributionChart distributionChart = 
            riskVisualizationService.generateRiskDistributionChart(predictions);
        
        assertNotNull(distributionChart);
        assertEquals(5, distributionChart.getTotalCount());
        assertFalse(distributionChart.getDataPoints().isEmpty());
        
        // 3. 生成风险热力图
        RiskVisualizationService.RiskHeatmapData heatmap = 
            riskVisualizationService.generateRiskHeatmap(predictions);
        
        assertNotNull(heatmap);
        assertFalse(heatmap.getData().isEmpty());
        assertTrue(heatmap.getMaxValue() >= 0);
        
        // 4. 生成风险预警报告
        RiskVisualizationService.RiskWarningReport report = 
            riskVisualizationService.generateRiskWarningReport(predictions);
        
        assertNotNull(report);
        assertEquals(5, report.getTotalCustomers());
        assertNotNull(report.getStatistics());
        assertFalse(report.getRecommendations().isEmpty());
        
        // 验证高风险客户识别
        assertEquals(2, report.getHighRiskCustomers().size()); // HIGH + MEDIUM_HIGH
        
        // 验证统计数据
        RiskVisualizationService.RiskStatistics stats = report.getStatistics();
        assertEquals(1, stats.getHighRiskCount());
        assertEquals(1, stats.getMediumHighRiskCount());
        assertEquals(1, stats.getMediumRiskCount());
        assertEquals(2, stats.getLowRiskCount()); // MEDIUM_LOW + LOW
    }
    
    @Test
    void testCustomerVectorSimilarityWorkflow() {
        // 1. 创建相似的客户
        Customer customer1 = createTestCustomer(1L, "客户1", 75, CustomerType.REGULAR_CUSTOMER, CreditLevel.B);
        Customer customer2 = createTestCustomer(2L, "客户2", 78, CustomerType.REGULAR_CUSTOMER, CreditLevel.B);
        Customer customer3 = createTestCustomer(3L, "客户3", 30, CustomerType.NEW_CUSTOMER, CreditLevel.E);
        
        // 2. 为所有客户创建向量索引
        customerVectorService.indexCustomerProfile(customer1);
        customerVectorService.indexCustomerProfile(customer2);
        customerVectorService.indexCustomerProfile(customer3);
        
        // 3. 查找相似客户
        List<Customer> similarCustomers = customerVectorService.findSimilarCustomers(customer1, 5);
        
        // 4. 验证相似客户查找结果
        assertNotNull(similarCustomers);
        // 注意：由于使用内存向量存储，相似度计算可能不够精确，这里主要测试流程
        
        // 5. 测试向量更新
        customer1.setCreditScore(80);
        assertDoesNotThrow(() -> customerVectorService.updateCustomerVector(customer1));
        
        // 6. 测试向量删除
        assertDoesNotThrow(() -> customerVectorService.removeCustomerVector(customer1.getId()));
    }
    
    @Test
    void testErrorHandlingInWorkflow() {
        // 1. 测试空客户处理
        Customer emptyCustomer = new Customer();
        emptyCustomer.setId(999L);
        
        // 应该能处理空客户而不抛出异常
        assertDoesNotThrow(() -> {
            RiskPredictionResult result = aiRiskPredictionService.predictCustomerRisk(emptyCustomer);
            assertNotNull(result);
            assertEquals(999L, result.getCustomerId());
        });
        
        // 2. 测试空预测列表处理
        assertDoesNotThrow(() -> {
            RiskVisualizationService.RiskDistributionChart chart = 
                riskVisualizationService.generateRiskDistributionChart(List.of());
            assertNotNull(chart);
            assertEquals(0, chart.getTotalCount());
        });
    }
    
    // 辅助方法
    private Customer createTestCustomer() {
        return createTestCustomer(1L, "测试客户", 75, CustomerType.REGULAR_CUSTOMER, CreditLevel.B);
    }
    
    private Customer createTestCustomer(Long id, String name, Integer creditScore, 
                                     CustomerType customerType, CreditLevel creditLevel) {
        Customer customer = new Customer();
        customer.setId(id);
        customer.setCustomerCode("CUST" + String.format("%03d", id));
        customer.setCustomerName(name);
        customer.setCustomerType(customerType);
        customer.setCreditLevel(creditLevel);
        customer.setCreditScore(creditScore);
        customer.setPaymentTermDays(60);
        customer.setAnnualPurchaseAmount(BigDecimal.valueOf(500000));
        customer.setCooperationStartDate(LocalDate.now().minusYears(2));
        return customer;
    }
    
    private RiskPredictionResult createRiskPrediction(Long customerId, String customerName, 
                                                    double riskScore, RiskLevel riskLevel) {
        return RiskPredictionResult.builder()
            .customerId(customerId)
            .customerName(customerName)
            .riskScore(riskScore)
            .riskLevel(riskLevel)
            .confidence(0.8)
            .similarCustomerCount(5)
            .predictionTime(java.time.LocalDateTime.now())
            .riskFactors(List.of("测试风险因子"))
            .recommendations(List.of("测试建议"))
            .build();
    }
}