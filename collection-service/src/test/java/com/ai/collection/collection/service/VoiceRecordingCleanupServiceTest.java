package com.ai.collection.collection.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.*;

/**
 * 语音录音清理服务测试
 */
@ExtendWith(MockitoExtension.class)
class VoiceRecordingCleanupServiceTest {

    @Mock
    private VoiceRecordingService voiceRecordingService;

    private VoiceRecordingCleanupService cleanupService;

    @BeforeEach
    void setUp() {
        cleanupService = new VoiceRecordingCleanupService(voiceRecordingService);
    }

    @Test
    void testScheduleCleanup_Success() {
        // 模拟清理成功
        doNothing().when(voiceRecordingService).cleanupExpiredRecordings();

        // 执行定时清理
        cleanupService.scheduleCleanup();

        // 验证清理方法被调用
        verify(voiceRecordingService, times(1)).cleanupExpiredRecordings();
    }

    @Test
    void testScheduleCleanup_Exception() {
        // 模拟清理过程中抛出异常
        doThrow(new RuntimeException("清理失败")).when(voiceRecordingService).cleanupExpiredRecordings();

        // 执行定时清理（不应该抛出异常）
        cleanupService.scheduleCleanup();

        // 验证清理方法被调用
        verify(voiceRecordingService, times(1)).cleanupExpiredRecordings();
    }

    @Test
    void testManualCleanup() {
        // 模拟手动清理
        doNothing().when(voiceRecordingService).cleanupExpiredRecordings();

        // 执行手动清理
        cleanupService.manualCleanup();

        // 验证清理方法被调用
        verify(voiceRecordingService, times(1)).cleanupExpiredRecordings();
    }

    @Test
    void testManualCleanup_Exception() {
        // 模拟手动清理过程中抛出异常
        doThrow(new RuntimeException("手动清理失败")).when(voiceRecordingService).cleanupExpiredRecordings();

        // 执行手动清理（应该抛出异常）
        try {
            cleanupService.manualCleanup();
        } catch (RuntimeException e) {
            // 预期的异常
        }

        // 验证清理方法被调用
        verify(voiceRecordingService, times(1)).cleanupExpiredRecordings();
    }
}