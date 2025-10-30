package com.ai.collection.customer.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * 质保金释放请求DTO
 */
public class QualityDepositReleaseRequest {
    
    @NotNull(message = "释放金额不能为空")
    @Positive(message = "释放金额必须大于0")
    private BigDecimal releaseAmount;
    
    @Size(max = 500, message = "释放原因长度不能超过500个字符")
    private String releaseReason;
    
    @Size(max = 50, message = "操作人长度不能超过50个字符")
    private String releasedBy;

    // 默认构造函数
    public QualityDepositReleaseRequest() {}

    // 构造函数
    public QualityDepositReleaseRequest(BigDecimal releaseAmount, String releaseReason, String releasedBy) {
        this.releaseAmount = releaseAmount;
        this.releaseReason = releaseReason;
        this.releasedBy = releasedBy;
    }

    // Getters and Setters
    public BigDecimal getReleaseAmount() {
        return releaseAmount;
    }

    public void setReleaseAmount(BigDecimal releaseAmount) {
        this.releaseAmount = releaseAmount;
    }

    public String getReleaseReason() {
        return releaseReason;
    }

    public void setReleaseReason(String releaseReason) {
        this.releaseReason = releaseReason;
    }

    public String getReleasedBy() {
        return releasedBy;
    }

    public void setReleasedBy(String releasedBy) {
        this.releasedBy = releasedBy;
    }
}