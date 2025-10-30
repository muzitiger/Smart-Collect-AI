package com.ai.collection.common.enums;

/**
 * 催收状态枚举
 */
public enum CollectionStatus {
    PENDING("待处理", "催收任务已创建，等待执行"),
    IN_PROGRESS("进行中", "催收任务正在执行中"),
    PAUSED("已暂停", "催收任务已暂停"),
    COMPLETED("已完成", "催收任务已完成"),
    ESCALATED("已升级", "催收任务已升级到更高级别");

    private final String statusName;
    private final String description;

    CollectionStatus(String statusName, String description) {
        this.statusName = statusName;
        this.description = description;
    }

    public String getStatusName() {
        return statusName;
    }

    public String getDescription() {
        return description;
    }

    /**
     * 检查状态是否为活跃状态（可以执行操作）
     */
    public boolean isActive() {
        return this == PENDING || this == IN_PROGRESS;
    }

    /**
     * 检查状态是否为终止状态（不可再执行操作）
     */
    public boolean isTerminal() {
        return this == COMPLETED || this == ESCALATED;
    }

    /**
     * 检查是否可以暂停
     */
    public boolean canPause() {
        return this == PENDING || this == IN_PROGRESS;
    }

    /**
     * 检查是否可以恢复
     */
    public boolean canResume() {
        return this == PAUSED;
    }
}