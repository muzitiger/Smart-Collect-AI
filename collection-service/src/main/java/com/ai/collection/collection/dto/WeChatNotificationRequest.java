package com.ai.collection.collection.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.Map;

/**
 * 企业微信通知请求DTO
 */
public class WeChatNotificationRequest {

    @NotBlank(message = "接收人不能为空")
    private String toUser;

    @NotBlank(message = "消息类型不能为空")
    private String msgType;

    @NotBlank(message = "消息内容不能为空")
    private String content;

    private String title;

    private String description;

    private String url;

    private Map<String, Object> templateData;

    private Boolean isUrgent;

    // 默认构造函数
    public WeChatNotificationRequest() {}

    // 构造函数
    public WeChatNotificationRequest(String toUser, String msgType, String content) {
        this.toUser = toUser;
        this.msgType = msgType;
        this.content = content;
        this.isUrgent = false;
    }

    // Getters and Setters
    public String getToUser() {
        return toUser;
    }

    public void setToUser(String toUser) {
        this.toUser = toUser;
    }

    public String getMsgType() {
        return msgType;
    }

    public void setMsgType(String msgType) {
        this.msgType = msgType;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public Map<String, Object> getTemplateData() {
        return templateData;
    }

    public void setTemplateData(Map<String, Object> templateData) {
        this.templateData = templateData;
    }

    public Boolean getIsUrgent() {
        return isUrgent;
    }

    public void setIsUrgent(Boolean isUrgent) {
        this.isUrgent = isUrgent;
    }
}