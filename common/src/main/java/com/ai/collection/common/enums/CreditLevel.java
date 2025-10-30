package com.ai.collection.common.enums;

/**
 * 信用等级枚举
 */
public enum CreditLevel {
    A(90, 120, "A级: 90分, 月结120天"),
    B(75, 90, "B级: 75分, 月结90天"),
    C(60, 60, "C级: 60分, 月结60天"),
    D(45, 30, "D级: 45分, 月结30天"),
    E(30, 0, "E级: 30分, 款到发货");

    private final int minScore;
    private final int paymentTermDays;
    private final String description;

    CreditLevel(int minScore, int paymentTermDays, String description) {
        this.minScore = minScore;
        this.paymentTermDays = paymentTermDays;
        this.description = description;
    }

    public int getMinScore() {
        return minScore;
    }

    public int getPaymentTermDays() {
        return paymentTermDays;
    }

    public String getDescription() {
        return description;
    }

    /**
     * 根据信用分获取对应的信用等级
     */
    public static CreditLevel fromScore(int score) {
        if (score >= A.minScore) return A;
        if (score >= B.minScore) return B;
        if (score >= C.minScore) return C;
        if (score >= D.minScore) return D;
        return E;
    }
}