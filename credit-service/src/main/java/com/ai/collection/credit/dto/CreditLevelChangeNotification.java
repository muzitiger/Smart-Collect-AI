package com.ai.collection.credit.dto;

import com.ai.collection.common.enums.CreditLevel;

import java.time.LocalDateTime;

/**
 * 客户等级变更通知DTO
 */
public class CreditLevelChangeNotification {

    private Long customerId;
    private String customerCode;
    private String customerName;
    private CreditLevel oldLevel;
    private CreditLevel newLevel;
    private String changeReason;
    private LocalDateTime changeTime;
    private boolean levelUpgraded;
    private boolean levelDowngraded;

    // 默认构造函数
    public CreditLevelChangeNotification() {}

    // 构造函数
    public CreditLevelChangeNotification(Long customerId, String customerCode, String customerName,
                                       CreditLevel oldLevel, CreditLevel newLevel, 
                                       String changeReason, LocalDateTime changeTime) {
        this.customerId = customerId;
        this.customerCode = customerCode;
        this.customerName = customerName;
        this.oldLevel = oldLevel;
        this.newLevel = newLevel;
        this.changeReason = changeReason;
        this.changeTime = changeTime;
        
        // 判断等级变化方向
        if (oldLevel != null && newLevel != null) {
            this.levelUpgraded = newLevel.getMinScore() > oldLevel.getMinScore();
            this.levelDowngraded = newLevel.getMinScore() < oldLevel.getMinScore();
        }
    }

    /**
     * 获取等级变化描述
     */
    public String getLevelChangeDescription() {
        if (oldLevel == null) {
            return "初始等级: " + newLevel.name();
        }
        
        if (levelUpgraded) {
            return "等级提升: " + oldLevel.name() + " → " + newLevel.name();
        } else if (levelDowngraded) {
            return "等级下调: " + oldLevel.name() + " → " + newLevel.name();
        } else {
            return "等级保持: " + newLevel.name();
        }
    }

    /**
     * 获取付款条件变化描述
     */
    public String getPaymentTermChangeDescription() {
        if (oldLevel == null) {
            return "付款条件: " + newLevel.getPaymentTermDays() + "天";
        }
        
        int oldDays = oldLevel.getPaymentTermDays();
        int newDays = newLevel.getPaymentTermDays();
        
        if (newDays > oldDays) {
            return "付款条件放宽: " + oldDays + "天 → " + newDays + "天";
        } else if (newDays < oldDays) {
            return "付款条件收紧: " + oldDays + "天 → " + newDays + "天";
        } else {
            return "付款条件不变: " + newDays + "天";
        }
    }

    /**
     * 检查是否需要发送通知
     */
    public boolean shouldNotify() {
        return levelUpgraded || levelDowngraded;
    }

    // Getters and Setters
    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public String getCustomerCode() {
        return customerCode;
    }

    public void setCustomerCode(String customerCode) {
        this.customerCode = customerCode;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public CreditLevel getOldLevel() {
        return oldLevel;
    }

    public void setOldLevel(CreditLevel oldLevel) {
        this.oldLevel = oldLevel;
    }

    public CreditLevel getNewLevel() {
        return newLevel;
    }

    public void setNewLevel(CreditLevel newLevel) {
        this.newLevel = newLevel;
    }

    public String getChangeReason() {
        return changeReason;
    }

    public void setChangeReason(String changeReason) {
        this.changeReason = changeReason;
    }

    public LocalDateTime getChangeTime() {
        return changeTime;
    }

    public void setChangeTime(LocalDateTime changeTime) {
        this.changeTime = changeTime;
    }

    public boolean isLevelUpgraded() {
        return levelUpgraded;
    }

    public void setLevelUpgraded(boolean levelUpgraded) {
        this.levelUpgraded = levelUpgraded;
    }

    public boolean isLevelDowngraded() {
        return levelDowngraded;
    }

    public void setLevelDowngraded(boolean levelDowngraded) {
        this.levelDowngraded = levelDowngraded;
    }

    @Override
    public String toString() {
        return "CreditLevelChangeNotification{" +
                "customerId=" + customerId +
                ", customerCode='" + customerCode + '\'' +
                ", customerName='" + customerName + '\'' +
                ", oldLevel=" + oldLevel +
                ", newLevel=" + newLevel +
                ", changeReason='" + changeReason + '\'' +
                ", changeTime=" + changeTime +
                ", levelUpgraded=" + levelUpgraded +
                ", levelDowngraded=" + levelDowngraded +
                '}';
    }
}