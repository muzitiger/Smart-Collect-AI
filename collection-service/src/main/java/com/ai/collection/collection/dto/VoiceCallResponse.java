package com.ai.collection.collection.dto;

import java.time.LocalDateTime;

/**
 * 语音外呼响应
 */
public class VoiceCallResponse {

    private Long callId;
    private boolean success;
    private String message;
    private String status; // INITIATED, IN_PROGRESS, COMPLETED, FAILED
    private LocalDateTime callTime;
    private Integer durationSeconds;
    private String sentiment;
    private String cooperation;
    private String summary;
    private String nextAction;

    public VoiceCallResponse() {}

    public VoiceCallResponse(boolean success, String message) {
        this.success = success;
        this.message = message;
        this.callTime = LocalDateTime.now();
    }

    public static VoiceCallResponse success(Long callId, String message) {
        VoiceCallResponse response = new VoiceCallResponse(true, message);
        response.callId = callId;
        response.status = "INITIATED";
        return response;
    }

    public static VoiceCallResponse failed(String message) {
        VoiceCallResponse response = new VoiceCallResponse(false, message);
        response.status = "FAILED";
        return response;
    }

    // Getters and setters
    public Long getCallId() {
        return callId;
    }

    public void setCallId(Long callId) {
        this.callId = callId;
    }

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

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getCallTime() {
        return callTime;
    }

    public void setCallTime(LocalDateTime callTime) {
        this.callTime = callTime;
    }

    public Integer getDurationSeconds() {
        return durationSeconds;
    }

    public void setDurationSeconds(Integer durationSeconds) {
        this.durationSeconds = durationSeconds;
    }

    public String getSentiment() {
        return sentiment;
    }

    public void setSentiment(String sentiment) {
        this.sentiment = sentiment;
    }

    public String getCooperation() {
        return cooperation;
    }

    public void setCooperation(String cooperation) {
        this.cooperation = cooperation;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public String getNextAction() {
        return nextAction;
    }

    public void setNextAction(String nextAction) {
        this.nextAction = nextAction;
    }
}