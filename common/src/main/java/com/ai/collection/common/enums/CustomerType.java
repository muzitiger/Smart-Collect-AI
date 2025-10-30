package com.ai.collection.common.enums;

/**
 * 客户类型枚举
 */
public enum CustomerType {
    STRATEGIC_PARTNER("集团战略客户"),
    LONG_TERM_PARTNER("长期合作客户"),
    REGULAR_CUSTOMER("普通合作客户"),
    NEW_CUSTOMER("新客户"),
    RISK_WARNING_CUSTOMER("风险预警客户");

    private final String description;

    CustomerType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}