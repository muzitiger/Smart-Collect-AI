package com.ai.collection.common.enums;

/**
 * 催收活动类型枚举
 */
public enum CollectionActivityType {
    SALES_REMINDER("销售提醒", "销售人员跟进提醒"),
    SALES_FOLLOW_UP("销售跟进", "销售代表跟进反馈"),
    PHONE_CALL("电话催收", "电话联系客户催收"),
    SMS_NOTIFICATION("短信通知", "发送短信催收通知"),
    EMAIL_NOTIFICATION("邮件通知", "发送邮件催收通知"),
    WECHAT_NOTIFICATION("微信通知", "企业微信催收通知"),
    AI_VOICE_CALL("AI语音外呼", "AI智能语音外呼催收"),
    LEGAL_NOTICE("律师函", "发送律师函"),
    CUSTOMER_VISIT("客户拜访", "上门拜访客户"),
    PAYMENT_RECEIVED("收到付款", "客户付款记录"),
    PROMISE_TO_PAY("承诺付款", "客户承诺付款时间"),
    DISPUTE_RAISED("争议提出", "客户提出争议"),
    ACCOUNT_ADJUSTMENT("账户调整", "账户金额调整"),
    TASK_CREATED("任务创建", "催收任务创建"),
    TASK_ESCALATED("任务升级", "催收任务升级"),
    TASK_PAUSED("任务暂停", "催收任务暂停"),
    TASK_RESUMED("任务恢复", "催收任务恢复"),
    TASK_COMPLETED("任务完成", "催收任务完成");

    private final String activityName;
    private final String description;

    CollectionActivityType(String activityName, String description) {
        this.activityName = activityName;
        this.description = description;
    }

    public String getActivityName() {
        return activityName;
    }

    public String getDescription() {
        return description;
    }

    /**
     * 检查是否为通知类型的活动
     */
    public boolean isNotificationActivity() {
        return this == SMS_NOTIFICATION || this == EMAIL_NOTIFICATION || 
               this == WECHAT_NOTIFICATION || this == AI_VOICE_CALL;
    }

    /**
     * 检查是否为人工活动
     */
    public boolean isManualActivity() {
        return this == SALES_REMINDER || this == SALES_FOLLOW_UP || 
               this == PHONE_CALL || this == CUSTOMER_VISIT || 
               this == LEGAL_NOTICE;
    }

    /**
     * 检查是否为系统自动活动
     */
    public boolean isAutomaticActivity() {
        return this == SMS_NOTIFICATION || this == EMAIL_NOTIFICATION || 
               this == AI_VOICE_CALL || this == TASK_CREATED || 
               this == TASK_ESCALATED;
    }

    /**
     * 检查是否为任务状态变更活动
     */
    public boolean isTaskStatusActivity() {
        return this == TASK_CREATED || this == TASK_ESCALATED || 
               this == TASK_PAUSED || this == TASK_RESUMED || 
               this == TASK_COMPLETED;
    }
}