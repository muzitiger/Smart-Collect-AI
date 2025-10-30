package com.ai.collection.collection.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 催收统计响应DTO
 */
@Schema(description = "催收统计信息")
public class CollectionStatisticsResponse {

    @Schema(description = "总逾期账户数")
    private int totalOverdueAccounts;

    @Schema(description = "总逾期金额")
    private BigDecimal totalOverdueAmount;

    @Schema(description = "第一阶段账户数（1-15天）")
    private long stage1Count;

    @Schema(description = "第二阶段账户数（16-30天）")
    private long stage2Count;

    @Schema(description = "第三阶段账户数（31-60天）")
    private long stage3Count;

    @Schema(description = "第四阶段账户数（>60天）")
    private long stage4Count;

    @Schema(description = "各阶段任务统计")
    private List<Object[]> tasksByStage;

    @Schema(description = "各状态任务统计")
    private List<Object[]> tasksByStatus;

    @Schema(description = "统计时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime statisticsTime;

    // 默认构造函数
    public CollectionStatisticsResponse() {}

    // 全参构造函数
    public CollectionStatisticsResponse(int totalOverdueAccounts, BigDecimal totalOverdueAmount,
                                      long stage1Count, long stage2Count, long stage3Count,
                                      long stage4Count, List<Object[]> tasksByStage,
                                      List<Object[]> tasksByStatus, LocalDateTime statisticsTime) {
        this.totalOverdueAccounts = totalOverdueAccounts;
        this.totalOverdueAmount = totalOverdueAmount;
        this.stage1Count = stage1Count;
        this.stage2Count = stage2Count;
        this.stage3Count = stage3Count;
        this.stage4Count = stage4Count;
        this.tasksByStage = tasksByStage;
        this.tasksByStatus = tasksByStatus;
        this.statisticsTime = statisticsTime;
    }

    // Getters and Setters
    public int getTotalOverdueAccounts() {
        return totalOverdueAccounts;
    }

    public void setTotalOverdueAccounts(int totalOverdueAccounts) {
        this.totalOverdueAccounts = totalOverdueAccounts;
    }

    public BigDecimal getTotalOverdueAmount() {
        return totalOverdueAmount;
    }

    public void setTotalOverdueAmount(BigDecimal totalOverdueAmount) {
        this.totalOverdueAmount = totalOverdueAmount;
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

    public List<Object[]> getTasksByStage() {
        return tasksByStage;
    }

    public void setTasksByStage(List<Object[]> tasksByStage) {
        this.tasksByStage = tasksByStage;
    }

    public List<Object[]> getTasksByStatus() {
        return tasksByStatus;
    }

    public void setTasksByStatus(List<Object[]> tasksByStatus) {
        this.tasksByStatus = tasksByStatus;
    }

    public LocalDateTime getStatisticsTime() {
        return statisticsTime;
    }

    public void setStatisticsTime(LocalDateTime statisticsTime) {
        this.statisticsTime = statisticsTime;
    }
}