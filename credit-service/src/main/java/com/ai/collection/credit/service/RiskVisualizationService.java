package com.ai.collection.credit.service;

import com.ai.collection.credit.dto.RiskPredictionResult;
import com.ai.collection.credit.dto.RiskLevel;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 风险预警结果可视化服务
 * 负责生成风险预警的可视化数据和报表
 */
@Service
public class RiskVisualizationService {
    
    private static final Logger logger = LoggerFactory.getLogger(RiskVisualizationService.class);
    
    /**
     * 生成风险分布图表数据
     */
    public RiskDistributionChart generateRiskDistributionChart(List<RiskPredictionResult> predictions) {
        logger.info("生成风险分布图表: predictionCount={}", predictions.size());
        
        Map<RiskLevel, Long> distribution = predictions.stream()
            .collect(Collectors.groupingBy(
                RiskPredictionResult::getRiskLevel,
                Collectors.counting()
            ));
        
        List<ChartDataPoint> dataPoints = distribution.entrySet().stream()
            .map(entry -> ChartDataPoint.builder()
                .label(entry.getKey().getDescription())
                .value(entry.getValue())
                .color(entry.getKey().getColor())
                .percentage(calculatePercentage(entry.getValue(), predictions.size()))
                .build())
            .sorted(Comparator.comparing(point -> point.getLabel()))
            .collect(Collectors.toList());
        
        return RiskDistributionChart.builder()
            .title("客户风险分布")
            .dataPoints(dataPoints)
            .totalCount(predictions.size())
            .generatedAt(LocalDateTime.now())
            .build();
    }
    
    /**
     * 生成风险趋势图表数据
     */
    public RiskTrendChart generateRiskTrendChart(Map<LocalDate, List<RiskPredictionResult>> historicalData) {
        logger.info("生成风险趋势图表: dateCount={}", historicalData.size());
        
        List<TrendDataPoint> trendPoints = historicalData.entrySet().stream()
            .sorted(Map.Entry.comparingByKey())
            .map(entry -> {
                LocalDate date = entry.getKey();
                List<RiskPredictionResult> dayPredictions = entry.getValue();
                
                double avgRiskScore = dayPredictions.stream()
                    .mapToDouble(RiskPredictionResult::getRiskScore)
                    .average()
                    .orElse(0.0);
                
                long highRiskCount = dayPredictions.stream()
                    .filter(p -> p.getRiskLevel() == RiskLevel.HIGH || p.getRiskLevel() == RiskLevel.MEDIUM_HIGH)
                    .count();
                
                return TrendDataPoint.builder()
                    .date(date)
                    .avgRiskScore(avgRiskScore)
                    .highRiskCount(highRiskCount)
                    .totalCount(dayPredictions.size())
                    .highRiskPercentage(calculatePercentage(highRiskCount, dayPredictions.size()))
                    .build();
            })
            .collect(Collectors.toList());
        
        return RiskTrendChart.builder()
            .title("风险趋势分析")
            .trendPoints(trendPoints)
            .dateRange(calculateDateRange(historicalData.keySet()))
            .generatedAt(LocalDateTime.now())
            .build();
    }
    
    /**
     * 生成风险热力图数据
     */
    public RiskHeatmapData generateRiskHeatmap(List<RiskPredictionResult> predictions) {
        logger.info("生成风险热力图: predictionCount={}", predictions.size());
        
        // 按风险分数区间统计
        Map<String, Integer> heatmapData = new LinkedHashMap<>();
        
        for (double i = 0.0; i < 1.0; i += 0.1) {
            double rangeStart = i;
            double rangeEnd = i + 0.1;
            String rangeLabel = String.format("%.1f-%.1f", rangeStart, rangeEnd);
            
            long count = predictions.stream()
                .filter(p -> p.getRiskScore() >= rangeStart && p.getRiskScore() < rangeEnd)
                .count();
            
            heatmapData.put(rangeLabel, (int) count);
        }
        
        return RiskHeatmapData.builder()
            .title("风险分数热力图")
            .data(heatmapData)
            .maxValue(heatmapData.values().stream().mapToInt(Integer::intValue).max().orElse(0))
            .generatedAt(LocalDateTime.now())
            .build();
    }
    
    /**
     * 生成风险预警报告
     */
    public RiskWarningReport generateRiskWarningReport(List<RiskPredictionResult> predictions) {
        logger.info("生成风险预警报告: predictionCount={}", predictions.size());
        
        // 高风险客户
        List<RiskPredictionResult> highRiskCustomers = predictions.stream()
            .filter(p -> p.getRiskLevel() == RiskLevel.HIGH || p.getRiskLevel() == RiskLevel.MEDIUM_HIGH)
            .sorted(Comparator.comparing(RiskPredictionResult::getRiskScore).reversed())
            .collect(Collectors.toList());
        
        // 风险统计
        RiskStatistics statistics = calculateRiskStatistics(predictions);
        
        // 关键风险因子分析
        Map<String, Integer> riskFactorFrequency = analyzeRiskFactors(predictions);
        
        // 生成建议
        List<String> recommendations = generateReportRecommendations(statistics, riskFactorFrequency);
        
        return RiskWarningReport.builder()
            .reportTitle("客户风险预警报告")
            .reportDate(LocalDate.now())
            .totalCustomers(predictions.size())
            .highRiskCustomers(highRiskCustomers)
            .statistics(statistics)
            .topRiskFactors(getTopRiskFactors(riskFactorFrequency, 5))
            .recommendations(recommendations)
            .generatedAt(LocalDateTime.now())
            .build();
    }
    
    /**
     * 计算百分比
     */
    private double calculatePercentage(long count, int total) {
        return total > 0 ? (double) count / total * 100 : 0.0;
    }
    
    /**
     * 计算日期范围
     */
    private String calculateDateRange(Set<LocalDate> dates) {
        if (dates.isEmpty()) return "";
        
        LocalDate minDate = dates.stream().min(LocalDate::compareTo).orElse(LocalDate.now());
        LocalDate maxDate = dates.stream().max(LocalDate::compareTo).orElse(LocalDate.now());
        
        return minDate.toString() + " 至 " + maxDate.toString();
    }
    
    /**
     * 计算风险统计
     */
    private RiskStatistics calculateRiskStatistics(List<RiskPredictionResult> predictions) {
        if (predictions.isEmpty()) {
            return RiskStatistics.builder().build();
        }
        
        double avgRiskScore = predictions.stream()
            .mapToDouble(RiskPredictionResult::getRiskScore)
            .average()
            .orElse(0.0);
        
        double avgConfidence = predictions.stream()
            .mapToDouble(RiskPredictionResult::getConfidence)
            .average()
            .orElse(0.0);
        
        Map<RiskLevel, Long> levelDistribution = predictions.stream()
            .collect(Collectors.groupingBy(
                RiskPredictionResult::getRiskLevel,
                Collectors.counting()
            ));
        
        return RiskStatistics.builder()
            .totalCount(predictions.size())
            .avgRiskScore(avgRiskScore)
            .avgConfidence(avgConfidence)
            .highRiskCount(levelDistribution.getOrDefault(RiskLevel.HIGH, 0L).intValue())
            .mediumHighRiskCount(levelDistribution.getOrDefault(RiskLevel.MEDIUM_HIGH, 0L).intValue())
            .mediumRiskCount(levelDistribution.getOrDefault(RiskLevel.MEDIUM, 0L).intValue())
            .lowRiskCount(levelDistribution.getOrDefault(RiskLevel.LOW, 0L).intValue() + 
                         levelDistribution.getOrDefault(RiskLevel.MEDIUM_LOW, 0L).intValue())
            .build();
    }
    
    /**
     * 分析风险因子
     */
    private Map<String, Integer> analyzeRiskFactors(List<RiskPredictionResult> predictions) {
        Map<String, Integer> factorFrequency = new HashMap<>();
        
        predictions.forEach(prediction -> {
            if (prediction.getRiskFactors() != null) {
                prediction.getRiskFactors().forEach(factor -> 
                    factorFrequency.merge(factor, 1, Integer::sum)
                );
            }
        });
        
        return factorFrequency;
    }
    
    /**
     * 获取前N个风险因子
     */
    private List<RiskFactorItem> getTopRiskFactors(Map<String, Integer> factorFrequency, int topN) {
        return factorFrequency.entrySet().stream()
            .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
            .limit(topN)
            .map(entry -> RiskFactorItem.builder()
                .factor(entry.getKey())
                .frequency(entry.getValue())
                .build())
            .collect(Collectors.toList());
    }
    
    /**
     * 生成报告建议
     */
    private List<String> generateReportRecommendations(RiskStatistics statistics, 
                                                     Map<String, Integer> riskFactorFrequency) {
        List<String> recommendations = new ArrayList<>();
        
        // 基于高风险客户比例给出建议
        double highRiskPercentage = (double) statistics.getHighRiskCount() / statistics.getTotalCount() * 100;
        
        if (highRiskPercentage > 20) {
            recommendations.add("高风险客户比例过高(" + String.format("%.1f", highRiskPercentage) + "%)，建议立即审查授信政策");
        } else if (highRiskPercentage > 10) {
            recommendations.add("高风险客户比例偏高(" + String.format("%.1f", highRiskPercentage) + "%)，建议加强风险监控");
        }
        
        // 基于主要风险因子给出建议
        String topRiskFactor = riskFactorFrequency.entrySet().stream()
            .max(Map.Entry.comparingByValue())
            .map(Map.Entry::getKey)
            .orElse("");
        
        if (!topRiskFactor.isEmpty()) {
            recommendations.add("主要风险因子为'" + topRiskFactor + "'，建议针对性制定风控措施");
        }
        
        // 基于平均置信度给出建议
        if (statistics.getAvgConfidence() < 0.6) {
            recommendations.add("预测置信度较低，建议增加训练数据以提高模型准确性");
        }
        
        return recommendations;
    }
    
    // 内部数据类定义
    @lombok.Data
    @lombok.Builder
    public static class ChartDataPoint {
        private String label;
        private Long value;
        private String color;
        private Double percentage;
    }
    
    @lombok.Data
    @lombok.Builder
    public static class RiskDistributionChart {
        private String title;
        private List<ChartDataPoint> dataPoints;
        private Integer totalCount;
        private LocalDateTime generatedAt;
    }
    
    @lombok.Data
    @lombok.Builder
    public static class TrendDataPoint {
        private LocalDate date;
        private Double avgRiskScore;
        private Long highRiskCount;
        private Integer totalCount;
        private Double highRiskPercentage;
    }
    
    @lombok.Data
    @lombok.Builder
    public static class RiskTrendChart {
        private String title;
        private List<TrendDataPoint> trendPoints;
        private String dateRange;
        private LocalDateTime generatedAt;
    }
    
    @lombok.Data
    @lombok.Builder
    public static class RiskHeatmapData {
        private String title;
        private Map<String, Integer> data;
        private Integer maxValue;
        private LocalDateTime generatedAt;
    }
    
    @lombok.Data
    @lombok.Builder
    public static class RiskStatistics {
        private Integer totalCount;
        private Double avgRiskScore;
        private Double avgConfidence;
        private Integer highRiskCount;
        private Integer mediumHighRiskCount;
        private Integer mediumRiskCount;
        private Integer lowRiskCount;
    }
    
    @lombok.Data
    @lombok.Builder
    public static class RiskFactorItem {
        private String factor;
        private Integer frequency;
    }
    
    @lombok.Data
    @lombok.Builder
    public static class RiskWarningReport {
        private String reportTitle;
        private LocalDate reportDate;
        private Integer totalCustomers;
        private List<RiskPredictionResult> highRiskCustomers;
        private RiskStatistics statistics;
        private List<RiskFactorItem> topRiskFactors;
        private List<String> recommendations;
        private LocalDateTime generatedAt;
    }
}