package com.ai.collection.common.enums;

/**
 * 催收阶段枚举
 */
public enum CollectionStage {
    SALES_FOLLOW_UP("销售协同提醒", "0-15天: 销售协同提醒", 1, 15),
    AUTOMATED_NOTIFICATION("短信+邮箱通知", "16-30天: 短信+邮箱通知", 16, 30),
    AI_VOICE_CALL("AI语音外呼", "31-60天: AI语音外呼", 31, 60),
    LEGAL_ESCALATION("律师函预备案", ">60天: 律师函预备案", 61, Integer.MAX_VALUE);

    private final String stageName;
    private final String description;
    private final int minDays;
    private final int maxDays;

    CollectionStage(String stageName, String description, int minDays, int maxDays) {
        this.stageName = stageName;
        this.description = description;
        this.minDays = minDays;
        this.maxDays = maxDays;
    }

    public String getStageName() {
        return stageName;
    }

    public String getDescription() {
        return description;
    }

    public int getMinDays() {
        return minDays;
    }

    public int getMaxDays() {
        return maxDays;
    }

    /**
     * 根据逾期天数获取对应的催收阶段
     */
    public static CollectionStage fromOverdueDays(int overdueDays) {
        if (overdueDays >= 1 && overdueDays <= 15) {
            return SALES_FOLLOW_UP;
        } else if (overdueDays >= 16 && overdueDays <= 30) {
            return AUTOMATED_NOTIFICATION;
        } else if (overdueDays >= 31 && overdueDays <= 60) {
            return AI_VOICE_CALL;
        } else if (overdueDays > 60) {
            return LEGAL_ESCALATION;
        }
        return SALES_FOLLOW_UP; // 默认返回第一阶段
    }

    /**
     * 获取下一个催收阶段
     */
    public CollectionStage getNextStage() {
        switch (this) {
            case SALES_FOLLOW_UP:
                return AUTOMATED_NOTIFICATION;
            case AUTOMATED_NOTIFICATION:
                return AI_VOICE_CALL;
            case AI_VOICE_CALL:
                return LEGAL_ESCALATION;
            case LEGAL_ESCALATION:
                return LEGAL_ESCALATION; // 已经是最高级别
            default:
                return SALES_FOLLOW_UP;
        }
    }

    /**
     * 检查是否可以升级到下一阶段
     */
    public boolean canEscalate() {
        return this != LEGAL_ESCALATION;
    }
}