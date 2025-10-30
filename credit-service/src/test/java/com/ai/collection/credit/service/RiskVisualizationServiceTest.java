package com.ai.collection.credit.service;

import com.ai.collection.credit.dto.RiskPredictionResult;
import com.ai.collection.credit.dto.RiskLevel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 风险可视化服务测试
 */
@ExtendWith(MockitoExtension.class)
class RiskVisualizationServiceTest {
    
    @InjectMocks
    private RiskVisualizationService riskVisualizationService;
    
    private List<RiskPredictionResult> testPredictions;
    
    @BeforeEach
    void setUp() {
        // 创建测试数据
        testPredictions = List.of(
            createRiskPrediction(1L, "客户1", 0.9, RiskLevel.HIGH, List.of("信用分过低", "逾期记录")),
            createRiskPrediction(2L, "客户2", 0.7, RiskLevel.MEDIUM_HIGH, List.of("付款周期长")),
            createRiskPrediction(3L, "客户3", 0.5, RiskLevel.MEDIUM, List.of()),
            createRiskPrediction(4L, "客户4", 0.3, RiskLevel.MEDIUM_LOW, List.of()),
            createRiskPrediction(5L, "客户5", 0.1, RiskLevel.LOW, List.of())
        );
    }
    
    private RiskPredictionResult createRiskPrediction(Long customerId, String customerName, 
                                                    double riskScore, RiskLevel riskLevel, 
                                                    List<String> riskFactors) {
        return RiskPredictionResult.builder()
            .customerId(customerId)
            .customerName(customerName)
            .riskScore(riskScore)
            .riskLevel(riskLevel)
            .confidence(0.8)
            .similarCustomerCount(5)
            .predictionTime(LocalDateTime.now())
            .riskFactors(riskFactors)
            .recommendations(List.of("建议加强监控"))
            .build();
    }
    
    @Test
    void testGenerateRiskDistributionChart() {
        // 执行测试
        RiskVisualizationService.RiskDistributionChart chart = 
            riskVisualizationService.generateRiskDistributionChart(testPredictions);
        
        // 验证结果
        assertNotNull(chart);
        assertEquals("客户风险分布", chart.getTitle());
        assertEquals(5, chart.getTotalCount());
        assertNotNull(chart.getDataPoints());
        assertNotNull(chart.getGeneratedAt());
        
        // 验证数据点
        Map<String, Long> distributionMap = chart.getDataPoints().stream()
            .collect(java.util.stream.Collectors.toMap(
                RiskVisualizationService.ChartDataPoint::getLabel,
                RiskVisualizationService.ChartDataPoint::getValue
            ));
        
        assertEquals(1L, distributionMap.get("高风险"));
        assertEquals(1L, distributionMap.get("中高风险"));
        assertEquals(1L, distributionMap.get("中等风险"));
        assertEquals(1L, distributionMap.get("中低风险"));
        assertEquals(1L, distributionMap.get("低风险"));
    }
    
    @Test
    void testGenerateRiskDistributionChart_EmptyData() {
        // 执行测试
        RiskVisualizationService.RiskDistributionChart chart = 
            riskVisualizationService.generateRiskDistributionChart(List.of());
        
        // 验证结果
        assertNotNull(chart);
        assertEquals(0, chart.getTotalCount());
        assertTrue(chart.getDataPoints().isEmpty());
    }
    
    @Test
    void testGenerateRiskTrendChart() {
        // 准备历史数据
        LocalDate today = LocalDate.now();
        LocalDate yesterday = today.minusDays(1);
        
        Map<LocalDate, List<RiskPredictionResult>> historicalData = Map.of(
            today, testPredictions.subList(0, 3),
            yesterday, testPredictions.subList(2, 5)
        );
        
        // 执行测试
        RiskVisualizationService.RiskTrendChart chart = 
            riskVisualizationService.generateRiskTrendChart(historicalData);
        
        // 验证结果
        assertNotNull(chart);
        assertEquals("风险趋势分析", chart.getTitle());
        assertNotNull(chart.getTrendPoints());
        assertEquals(2, chart.getTrendPoints().size());
        assertNotNull(chart.getDateRange());
        assertNotNull(chart.getGeneratedAt());
        
        // 验证趋势点数据
        RiskVisualizationService.TrendDataPoint todayPoint = chart.getTrendPoints().stream()
            .filter(p -> p.getDate().equals(today))
            .findFirst()
            .orElse(null);
        
        assertNotNull(todayPoint);
        assertEquals(3, todayPoint.getTotalCount());
        assertTrue(todayPoint.getAvgRiskScore() > 0);
    }
    
    @Test
    void testGenerateRiskHeatmap() {
        // 执行测试
        RiskVisualizationService.RiskHeatmapData heatmap = 
            riskVisualizationService.generateRiskHeatmap(testPredictions);
        
        // 验证结果
        assertNotNull(heatmap);
        assertEquals("风险分数热力图", heatmap.getTitle());
        assertNotNull(heatmap.getData());
        assertTrue(heatmap.getMaxValue() >= 0);
        assertNotNull(heatmap.getGeneratedAt());
        
        // 验证热力图数据
        assertTrue(heatmap.getData().containsKey("0.0-0.1"));
        assertTrue(heatmap.getData().containsKey("0.9-1.0"));
        
        // 验证数据分布
        int totalCount = heatmap.getData().values().stream().mapToInt(Integer::intValue).sum();
        assertEquals(testPredictions.size(), totalCount);
    }
    
    @Test
    void testGenerateRiskWarningReport() {
        // 执行测试
        RiskVisualizationService.RiskWarningReport report = 
            riskVisualizationService.generateRiskWarningReport(testPredictions);
        
        // 验证结果
        assertNotNull(report);
        assertEquals("客户风险预警报告", report.getReportTitle());
        assertEquals(LocalDate.now(), report.getReportDate());
        assertEquals(5, report.getTotalCustomers());
        assertNotNull(report.getHighRiskCustomers());
        assertNotNull(report.getStatistics());
        assertNotNull(report.getTopRiskFactors());
        assertNotNull(report.getRecommendations());
        assertNotNull(report.getGeneratedAt());
        
        // 验证高风险客户
        assertEquals(2, report.getHighRiskCustomers().size()); // HIGH + MEDIUM_HIGH
        
        // 验证统计数据
        RiskVisualizationService.RiskStatistics stats = report.getStatistics();
        assertEquals(5, stats.getTotalCount());
        assertEquals(1, stats.getHighRiskCount());
        assertEquals(1, stats.getMediumHighRiskCount());
        assertEquals(1, stats.getMediumRiskCount());
        assertEquals(2, stats.getLowRiskCount()); // LOW + MEDIUM_LOW
        
        // 验证风险因子
        assertFalse(report.getTopRiskFactors().isEmpty());
        
        // 验证建议
        assertFalse(report.getRecommendations().isEmpty());
    }
    
    @Test
    void testGenerateRiskWarningReport_HighRiskPercentage() {
        // 创建高风险比例的测试数据
        List<RiskPredictionResult> highRiskPredictions = List.of(
            createRiskPrediction(1L, "客户1", 0.9, RiskLevel.HIGH, List.of("信用分过低")),
            createRiskPrediction(2L, "客户2", 0.8, RiskLevel.HIGH, List.of("信用分过低")),
            createRiskPrediction(3L, "客户3", 0.7, RiskLevel.MEDIUM_HIGH, List.of("付款周期长")),
            createRiskPrediction(4L, "客户4", 0.1, RiskLevel.LOW, List.of())
        );
        
        // 执行测试
        RiskVisualizationService.RiskWarningReport report = 
            riskVisualizationService.generateRiskWarningReport(highRiskPredictions);
        
        // 验证建议包含高风险警告
        assertTrue(report.getRecommendations().stream()
            .anyMatch(r -> r.contains("高风险客户比例")));
    }
    
    @Test
    void testRiskFactorAnalysis() {
        // 执行测试
        RiskVisualizationService.RiskWarningReport report = 
            riskVisualizationService.generateRiskWarningReport(testPredictions);
        
        // 验证风险因子分析
        List<RiskVisualizationService.RiskFactorItem> topFactors = report.getTopRiskFactors();
        assertFalse(topFactors.isEmpty());
        
        // 验证最常见的风险因子
        RiskVisualizationService.RiskFactorItem topFactor = topFactors.get(0);
        assertEquals("信用分过低", topFactor.getFactor());
        assertTrue(topFactor.getFrequency() > 0);
    }
    
    @Test
    void testEmptyPredictionsHandling() {
        // 测试空数据处理
        List<RiskPredictionResult> emptyPredictions = List.of();
        
        // 测试各个方法都能正常处理空数据
        assertDoesNotThrow(() -> {
            riskVisualizationService.generateRiskDistributionChart(emptyPredictions);
            riskVisualizationService.generateRiskHeatmap(emptyPredictions);
            riskVisualizationService.generateRiskWarningReport(emptyPredictions);
        });
    }
}