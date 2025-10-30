package com.ai.collection.credit.dto;

/**
 * 风险等级枚举
 */
public enum RiskLevel {
    
    /**
     * 低风险
     */
    LOW("低风险", "green", 0.0, 0.2),
    
    /**
     * 中低风险
     */
    MEDIUM_LOW("中低风险", "lightgreen", 0.2, 0.4),
    
    /**
     * 中等风险
     */
    MEDIUM("中等风险", "yellow", 0.4, 0.6),
    
    /**
     * 中高风险
     */
    MEDIUM_HIGH("中高风险", "orange", 0.6, 0.8),
    
    /**
     * 高风险
     */
    HIGH("高风险", "red", 0.8, 1.0);
    
    private final String description;
    private final String color;
    private final double minScore;
    private final double maxScore;
    
    RiskLevel(String description, String color, double minScore, double maxScore) {
        this.description = description;
        this.color = color;
        this.minScore = minScore;
        this.maxScore = maxScore;
    }
    
    public String getDescription() {
        return description;
    }
    
    public String getColor() {
        return color;
    }
    
    public double getMinScore() {
        return minScore;
    }
    
    public double getMaxScore() {
        return maxScore;
    }
    
    /**
     * 根据风险分数获取风险等级
     */
    public static RiskLevel fromScore(double score) {
        for (RiskLevel level : values()) {
            if (score >= level.minScore && score < level.maxScore) {
                return level;
            }
        }
        return HIGH; // 默认返回高风险
    }
}