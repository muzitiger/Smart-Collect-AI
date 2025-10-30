package com.ai.collection.collection.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

/**
 * 暂停催收任务请求DTO
 */
@Schema(description = "暂停催收任务请求")
public class PauseCollectionTaskRequest {

    @Schema(description = "暂停原因", required = true)
    @NotBlank(message = "暂停原因不能为空")
    private String reason;

    @Schema(description = "暂停至", required = true)
    @NotNull(message = "暂停时间不能为空")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime pauseUntil;

    @Schema(description = "操作人ID", required = true)
    @NotBlank(message = "操作人ID不能为空")
    private String operatorId;

    // 默认构造函数
    public PauseCollectionTaskRequest() {}

    // 构造函数
    public PauseCollectionTaskRequest(String reason, LocalDateTime pauseUntil, String operatorId) {
        this.reason = reason;
        this.pauseUntil = pauseUntil;
        this.operatorId = operatorId;
    }

    // Getters and Setters
    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public LocalDateTime getPauseUntil() {
        return pauseUntil;
    }

    public void setPauseUntil(LocalDateTime pauseUntil) {
        this.pauseUntil = pauseUntil;
    }

    public String getOperatorId() {
        return operatorId;
    }

    public void setOperatorId(String operatorId) {
        this.operatorId = operatorId;
    }
}