package com.ai.collection.collection.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * 语音外呼请求
 */
public class VoiceCallRequest {

    @NotNull(message = "催收任务ID不能为空")
    @Positive(message = "催收任务ID必须为正数")
    private Long collectionTaskId;

    private String customScript; // 自定义话术
    private boolean urgent; // 是否紧急
    private String callbackNumber; // 回拨号码

    public VoiceCallRequest() {}

    public VoiceCallRequest(Long collectionTaskId) {
        this.collectionTaskId = collectionTaskId;
    }

    public Long getCollectionTaskId() {
        return collectionTaskId;
    }

    public void setCollectionTaskId(Long collectionTaskId) {
        this.collectionTaskId = collectionTaskId;
    }

    public String getCustomScript() {
        return customScript;
    }

    public void setCustomScript(String customScript) {
        this.customScript = customScript;
    }

    public boolean isUrgent() {
        return urgent;
    }

    public void setUrgent(boolean urgent) {
        this.urgent = urgent;
    }

    public String getCallbackNumber() {
        return callbackNumber;
    }

    public void setCallbackNumber(String callbackNumber) {
        this.callbackNumber = callbackNumber;
    }
}