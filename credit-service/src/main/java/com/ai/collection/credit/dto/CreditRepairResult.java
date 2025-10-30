package com.ai.collection.credit.dto;

import com.ai.collection.common.enums.CreditLevel;

/**
 * 信用修复结果DTO
 */
public class CreditRepairResult {

    private boolean success;
    private String message;
    private Integer oldScore;
    private Integer newScore;
    private CreditLevel newLevel;
    private Integer scoreImprovement;

    // 私有构造函数
    private CreditRepairResult(boolean success, String message) {
        this.success = success;
        this.message = message;
    }

    private CreditRepairResult(boolean success, String message, Integer oldScore, 
                              Integer newScore, CreditLevel newLevel) {
        this.success = success;
        this.message = message;
        this.oldScore = oldScore;
        this.newScore = newScore;
        this.newLevel = newLevel;
        this.scoreImprovement = newScore - oldScore;
    }

    /**
     * 创建成功结果
     */
    public static CreditRepairResult success(Integer oldScore, Integer newScore, CreditLevel newLevel) {
        return new CreditRepairResult(true, "信用修复成功", oldScore, newScore, newLevel);
    }

    /**
     * 创建失败结果
     */
    public static CreditRepairResult failure(String message) {
        return new CreditRepairResult(false, message);
    }

    // Getters
    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public Integer getOldScore() {
        return oldScore;
    }

    public Integer getNewScore() {
        return newScore;
    }

    public CreditLevel getNewLevel() {
        return newLevel;
    }

    public Integer getScoreImprovement() {
        return scoreImprovement;
    }

    @Override
    public String toString() {
        return "CreditRepairResult{" +
                "success=" + success +
                ", message='" + message + '\'' +
                ", oldScore=" + oldScore +
                ", newScore=" + newScore +
                ", newLevel=" + newLevel +
                ", scoreImprovement=" + scoreImprovement +
                '}';
    }
}