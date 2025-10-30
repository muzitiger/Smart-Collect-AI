package com.ai.collection.common.enums;

/**
 * 白名单类型枚举
 */
public enum WhitelistType {
    COLLECTION_EXEMPT("催收豁免"),
    PAYMENT_TERM_EXEMPT("账期豁免"),
    CREDIT_SCORE_EXEMPT("信用分豁免");

    private final String description;

    WhitelistType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}