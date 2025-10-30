package com.ai.collection.collection.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

/**
 * 语音录音清理定时服务
 */
@Service
public class VoiceRecordingCleanupService {

    private static final Logger logger = LoggerFactory.getLogger(VoiceRecordingCleanupService.class);

    private final VoiceRecordingService voiceRecordingService;

    public VoiceRecordingCleanupService(VoiceRecordingService voiceRecordingService) {
        this.voiceRecordingService = voiceRecordingService;
    }

    /**
     * 每天凌晨2点执行录音清理
     */
    @Scheduled(cron = "0 0 2 * * ?")
    public void scheduleCleanup() {
        logger.info("Starting scheduled voice recording cleanup");
        try {
            voiceRecordingService.cleanupExpiredRecordings();
            logger.info("Scheduled voice recording cleanup completed successfully");
        } catch (Exception e) {
            logger.error("Scheduled voice recording cleanup failed", e);
        }
    }

    /**
     * 手动触发清理
     */
    public void manualCleanup() {
        logger.info("Starting manual voice recording cleanup");
        voiceRecordingService.cleanupExpiredRecordings();
    }
}