package com.ai.collection.collection.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;

/**
 * 语音录音存储服务
 */
@Service
public class VoiceRecordingService {

    private static final Logger logger = LoggerFactory.getLogger(VoiceRecordingService.class);

    @Value("${app.voice.recording.storage.path:/var/recordings}")
    private String recordingStoragePath;

    @Value("${app.voice.recording.retention.days:90}")
    private int retentionDays;

    /**
     * 存储语音录音
     */
    public String storeRecording(Long callId, byte[] audioData, String format) {
        try {
            // 创建存储目录
            Path storagePath = Paths.get(recordingStoragePath);
            if (!Files.exists(storagePath)) {
                Files.createDirectories(storagePath);
            }

            // 生成文件名
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String fileName = String.format("call_%d_%s.%s", callId, timestamp, format);
            Path filePath = storagePath.resolve(fileName);

            // 保存文件
            Files.write(filePath, audioData);

            logger.info("Voice recording stored: {}", filePath);
            return filePath.toString();

        } catch (IOException e) {
            logger.error("Failed to store voice recording for call: {}", callId, e);
            throw new RuntimeException("语音录音存储失败", e);
        }
    }

    /**
     * 存储Base64编码的录音
     */
    public String storeRecordingFromBase64(Long callId, String base64Audio, String format) {
        try {
            byte[] audioData = Base64.getDecoder().decode(base64Audio);
            return storeRecording(callId, audioData, format);
        } catch (IllegalArgumentException e) {
            logger.error("Invalid base64 audio data for call: {}", callId, e);
            throw new RuntimeException("无效的音频数据格式", e);
        }
    }

    /**
     * 获取录音文件路径
     */
    public String getRecordingPath(Long callId) {
        try {
            Path storagePath = Paths.get(recordingStoragePath);
            String pattern = String.format("call_%d_", callId);
            
            return Files.list(storagePath)
                    .filter(path -> path.getFileName().toString().startsWith(pattern))
                    .findFirst()
                    .map(Path::toString)
                    .orElse(null);
                    
        } catch (IOException e) {
            logger.error("Failed to find recording for call: {}", callId, e);
            return null;
        }
    }

    /**
     * 删除过期录音
     */
    public void cleanupExpiredRecordings() {
        try {
            Path storagePath = Paths.get(recordingStoragePath);
            if (!Files.exists(storagePath)) {
                return;
            }

            LocalDateTime cutoffDate = LocalDateTime.now().minusDays(retentionDays);
            int deletedCount = 0;
            long totalSizeDeleted = 0;
            
            try (var stream = Files.list(storagePath)) {
                var expiredFiles = stream
                        .filter(path -> {
                            try {
                                return Files.getLastModifiedTime(path)
                                        .toInstant()
                                        .isBefore(cutoffDate.toInstant(java.time.ZoneOffset.UTC));
                            } catch (IOException e) {
                                logger.warn("Failed to check file modification time: {}", path, e);
                                return false;
                            }
                        })
                        .toList();

                for (Path path : expiredFiles) {
                    try {
                        long fileSize = Files.size(path);
                        Files.delete(path);
                        deletedCount++;
                        totalSizeDeleted += fileSize;
                        logger.info("Deleted expired recording: {} (size: {} bytes)", path, fileSize);
                    } catch (IOException e) {
                        logger.warn("Failed to delete expired recording: {}", path, e);
                    }
                }
            }

            logger.info("Cleanup completed: {} files deleted, {} bytes freed", deletedCount, totalSizeDeleted);

        } catch (IOException e) {
            logger.error("Failed to cleanup expired recordings", e);
        }
    }

    /**
     * 验证录音文件格式
     */
    public boolean isValidAudioFormat(String format) {
        return format != null && (
                format.equalsIgnoreCase("wav") ||
                format.equalsIgnoreCase("mp3") ||
                format.equalsIgnoreCase("m4a") ||
                format.equalsIgnoreCase("flac")
        );
    }

    /**
     * 获取录音文件大小
     */
    public long getRecordingSize(String filePath) {
        try {
            Path path = Paths.get(filePath);
            return Files.size(path);
        } catch (IOException e) {
            logger.error("Failed to get recording size: {}", filePath, e);
            return 0;
        }
    }
}