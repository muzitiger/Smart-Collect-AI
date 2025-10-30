package com.ai.collection.collection.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 逾期检测结果响应DTO
 */
@Schema(description = "逾期检测结果")
public class OverdueDetectionResultResponse {

    @Schema(description = "检测是否成功")
    private boolean success;

    @Schema(description = "检测结果消息")
    private String message;

    @Schema(description = "总逾期账户数")
    private int totalOverdueAccounts;

    @Schema(description = "第一阶段账户数（1-15天）")
    private long stage1Count;

    @Schema(description = "第二阶段账户数（16-30天）")
    private long stage2Count;

    @Schema(description = "第三阶段账户数（31-60天）")
    private long stage3Count;

    @Schema(description = "第四阶段账户数（>60天）")
    private long stage4Count;

    @Schema(description = "总逾期金额")
    private BigDecimal totalOverdueAmount;

    @Schema(description = "检测时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime detectionTime;

    // 默认构造函数
    public OverdueDetectionResultResponse() {}

    // 全参构造函数
    public OverdueDetectionResultResponse(boolean success, String message, int totalOverdueAccounts,
                                        long stage1Count, long stage2Count, long stage3Count,
                                        long stage4Count, BigDecimal totalOverdueAmount,
                                        LocalDateTime detectionTime) {
        this.success = success;
        this.message = message;
        this.totalOverdueAccounts = totalOverdueAccounts;
        this.stage1Count = stage1Count;
        this.stage2Count = stage2Count;
        this.stage3Count = stage3Count;
        this.stage4Count = stage4Count;
        this.totalOverdueAmount = totalOverdueAmount;
        this.detectionTime = detectionTime;
    }

    // Getters and Setters
    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public int getTotalOverdueAccounts() {
        return totalOverdueAccounts;
    }

    public void setTotalOverdueAccounts(int totalOverdueAccounts) {
        this.totalOverdueAccounts = totalOverdueAccounts;
    }

    public long getStage1Count() {
        return stage1Count;
    }

    public void setStage1Count(long stage1Count) {
        this.stage1Count = stage1Count;
    }

    public long getStage2Count() {
        return stage2Count;
    }

    public void setStage2Count(long stage2Count) {
        this.stage2Count = stage2Count;
    }

    public long getStage3Count() {
        return stage3Count;
    }

    public void setStage3Count(long stage3Count) {
        this.stage3Count = stage3Count;
    }

    public long getStage4Count() {
        return stage4Count;
    }

    public void setStage4Count(long stage4Count) {
        this.stage4Count = stage4Count;
    }

    public BigDecimal getTotalOverdueAmount() {
        return totalOverdueAmount;
    }

    public void setTotalOverdueAmount(BigDecimal totalOverdueAmount) {
        this.totalOverdueAmount = totalOverdueAmount;
    }

    public LocalDateTime getDetectionTime() {
        return detectionTime;
    }

    public void setDetectionTime(LocalDateTime detectionTime) {
        this.detectionTime = detectionTime;
    }
}