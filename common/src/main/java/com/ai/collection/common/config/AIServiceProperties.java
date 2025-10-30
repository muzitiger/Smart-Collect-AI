package com.ai.collection.common.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * AI服务配置属性
 */
@Configuration
@ConfigurationProperties(prefix = "ai.service")
public class AIServiceProperties {

    private boolean enabled = true;
    private Chat chat = new Chat();
    private Embedding embedding = new Embedding();
    private VoiceCall voiceCall = new VoiceCall();
    private Monitoring monitoring = new Monitoring();

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public Chat getChat() {
        return chat;
    }

    public void setChat(Chat chat) {
        this.chat = chat;
    }

    public Embedding getEmbedding() {
        return embedding;
    }

    public void setEmbedding(Embedding embedding) {
        this.embedding = embedding;
    }

    public VoiceCall getVoiceCall() {
        return voiceCall;
    }

    public void setVoiceCall(VoiceCall voiceCall) {
        this.voiceCall = voiceCall;
    }

    public Monitoring getMonitoring() {
        return monitoring;
    }

    public void setMonitoring(Monitoring monitoring) {
        this.monitoring = monitoring;
    }

    /**
     * 聊天服务配置
     */
    public static class Chat {
        private boolean enabled = true;
        private int maxRetries = 3;
        private int timeoutSeconds = 60;
        private double temperature = 0.3;
        private int maxTokens = 1000;

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public int getMaxRetries() {
            return maxRetries;
        }

        public void setMaxRetries(int maxRetries) {
            this.maxRetries = maxRetries;
        }

        public int getTimeoutSeconds() {
            return timeoutSeconds;
        }

        public void setTimeoutSeconds(int timeoutSeconds) {
            this.timeoutSeconds = timeoutSeconds;
        }

        public double getTemperature() {
            return temperature;
        }

        public void setTemperature(double temperature) {
            this.temperature = temperature;
        }

        public int getMaxTokens() {
            return maxTokens;
        }

        public void setMaxTokens(int maxTokens) {
            this.maxTokens = maxTokens;
        }
    }

    /**
     * 嵌入服务配置
     */
    public static class Embedding {
        private boolean enabled = true;
        private int maxRetries = 3;
        private int timeoutSeconds = 90;
        private int batchSize = 100;

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public int getMaxRetries() {
            return maxRetries;
        }

        public void setMaxRetries(int maxRetries) {
            this.maxRetries = maxRetries;
        }

        public int getTimeoutSeconds() {
            return timeoutSeconds;
        }

        public void setTimeoutSeconds(int timeoutSeconds) {
            this.timeoutSeconds = timeoutSeconds;
        }

        public int getBatchSize() {
            return batchSize;
        }

        public void setBatchSize(int batchSize) {
            this.batchSize = batchSize;
        }
    }

    /**
     * 语音通话配置
     */
    public static class VoiceCall {
        private boolean enabled = true;
        private int maxConcurrentCalls = 50;
        private int callTimeoutSeconds = 300;
        private String[] allowedTimeSlots = {"08:00-22:00"};

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public int getMaxConcurrentCalls() {
            return maxConcurrentCalls;
        }

        public void setMaxConcurrentCalls(int maxConcurrentCalls) {
            this.maxConcurrentCalls = maxConcurrentCalls;
        }

        public int getCallTimeoutSeconds() {
            return callTimeoutSeconds;
        }

        public void setCallTimeoutSeconds(int callTimeoutSeconds) {
            this.callTimeoutSeconds = callTimeoutSeconds;
        }

        public String[] getAllowedTimeSlots() {
            return allowedTimeSlots;
        }

        public void setAllowedTimeSlots(String[] allowedTimeSlots) {
            this.allowedTimeSlots = allowedTimeSlots;
        }
    }

    /**
     * 监控配置
     */
    public static class Monitoring {
        private boolean enabled = true;
        private boolean logRequests = false;
        private boolean logResponses = false;
        private int metricsRetentionDays = 30;

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public boolean isLogRequests() {
            return logRequests;
        }

        public void setLogRequests(boolean logRequests) {
            this.logRequests = logRequests;
        }

        public boolean isLogResponses() {
            return logResponses;
        }

        public void setLogResponses(boolean logResponses) {
            this.logResponses = logResponses;
        }

        public int getMetricsRetentionDays() {
            return metricsRetentionDays;
        }

        public void setMetricsRetentionDays(int metricsRetentionDays) {
            this.metricsRetentionDays = metricsRetentionDays;
        }
    }
}