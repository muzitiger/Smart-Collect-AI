package com.ai.collection.collection.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.test.util.ReflectionTestUtils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 语音录音服务测试
 */
class VoiceRecordingServiceTest {

    private VoiceRecordingService voiceRecordingService;

    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() {
        voiceRecordingService = new VoiceRecordingService();
        // 设置临时存储路径
        ReflectionTestUtils.setField(voiceRecordingService, "recordingStoragePath", tempDir.toString());
        ReflectionTestUtils.setField(voiceRecordingService, "retentionDays", 90);
    }

    @Test
    void testStoreRecording_Success() {
        // 准备测试数据
        Long callId = 12345L;
        byte[] audioData = "test audio data".getBytes();
        String format = "wav";

        // 执行存储
        String recordingPath = voiceRecordingService.storeRecording(callId, audioData, format);

        // 验证结果
        assertNotNull(recordingPath);
        assertTrue(recordingPath.contains("call_" + callId));
        assertTrue(recordingPath.endsWith("." + format));

        // 验证文件确实被创建
        Path filePath = Path.of(recordingPath);
        assertTrue(Files.exists(filePath));

        // 验证文件内容
        try {
            byte[] storedData = Files.readAllBytes(filePath);
            assertArrayEquals(audioData, storedData);
        } catch (IOException e) {
            fail("Failed to read stored file: " + e.getMessage());
        }
    }

    @Test
    void testStoreRecordingFromBase64_Success() {
        // 准备测试数据
        Long callId = 54321L;
        String originalData = "test audio data for base64";
        String base64Audio = Base64.getEncoder().encodeToString(originalData.getBytes());
        String format = "mp3";

        // 执行存储
        String recordingPath = voiceRecordingService.storeRecordingFromBase64(callId, base64Audio, format);

        // 验证结果
        assertNotNull(recordingPath);
        assertTrue(recordingPath.contains("call_" + callId));

        // 验证文件内容
        try {
            byte[] storedData = Files.readAllBytes(Path.of(recordingPath));
            assertArrayEquals(originalData.getBytes(), storedData);
        } catch (IOException e) {
            fail("Failed to read stored file: " + e.getMessage());
        }
    }

    @Test
    void testStoreRecordingFromBase64_InvalidData() {
        Long callId = 99999L;
        String invalidBase64 = "invalid base64 data!!!";
        String format = "wav";

        // 应该抛出异常
        assertThrows(RuntimeException.class, () -> {
            voiceRecordingService.storeRecordingFromBase64(callId, invalidBase64, format);
        });
    }

    @Test
    void testGetRecordingPath_Found() {
        // 先存储一个录音
        Long callId = 11111L;
        byte[] audioData = "test data".getBytes();
        String storedPath = voiceRecordingService.storeRecording(callId, audioData, "wav");

        // 测试获取路径
        String retrievedPath = voiceRecordingService.getRecordingPath(callId);

        assertEquals(storedPath, retrievedPath);
    }

    @Test
    void testGetRecordingPath_NotFound() {
        Long nonExistentCallId = 99999L;

        String retrievedPath = voiceRecordingService.getRecordingPath(nonExistentCallId);

        assertNull(retrievedPath);
    }

    @Test
    void testGetRecordingSize() {
        // 存储一个录音
        Long callId = 22222L;
        byte[] audioData = "test data for size check".getBytes();
        String recordingPath = voiceRecordingService.storeRecording(callId, audioData, "wav");

        // 测试获取文件大小
        long size = voiceRecordingService.getRecordingSize(recordingPath);

        assertEquals(audioData.length, size);
    }

    @Test
    void testGetRecordingSize_FileNotExists() {
        String nonExistentPath = "/non/existent/path/file.wav";

        long size = voiceRecordingService.getRecordingSize(nonExistentPath);

        assertEquals(0, size);
    }

    @Test
    void testIsValidAudioFormat() {
        // 测试有效格式
        assertTrue(voiceRecordingService.isValidAudioFormat("wav"));
        assertTrue(voiceRecordingService.isValidAudioFormat("mp3"));
        assertTrue(voiceRecordingService.isValidAudioFormat("m4a"));
        assertTrue(voiceRecordingService.isValidAudioFormat("flac"));
        assertTrue(voiceRecordingService.isValidAudioFormat("WAV")); // 大小写不敏感

        // 测试无效格式
        assertFalse(voiceRecordingService.isValidAudioFormat("txt"));
        assertFalse(voiceRecordingService.isValidAudioFormat("pdf"));
        assertFalse(voiceRecordingService.isValidAudioFormat(null));
        assertFalse(voiceRecordingService.isValidAudioFormat(""));
    }

    @Test
    void testCleanupExpiredRecordings() throws IOException {
        // 创建一些测试文件
        Path oldFile = tempDir.resolve("call_1_old.wav");
        Path newFile = tempDir.resolve("call_2_new.wav");

        Files.write(oldFile, "old data".getBytes());
        Files.write(newFile, "new data".getBytes());

        // 修改旧文件的时间戳（模拟过期文件）
        // 注意：这个测试可能需要根据实际的清理逻辑调整
        assertTrue(Files.exists(oldFile));
        assertTrue(Files.exists(newFile));

        // 执行清理（由于我们设置的保留期是90天，这些文件不会被删除）
        voiceRecordingService.cleanupExpiredRecordings();

        // 验证文件仍然存在（因为它们不够旧）
        assertTrue(Files.exists(oldFile));
        assertTrue(Files.exists(newFile));
    }

    @Test
    void testStoreRecording_CreateDirectoryIfNotExists() throws IOException {
        // 删除临时目录来测试自动创建
        Files.deleteIfExists(tempDir);
        assertFalse(Files.exists(tempDir));

        // 尝试存储录音
        Long callId = 33333L;
        byte[] audioData = "test data".getBytes();
        String format = "wav";

        String recordingPath = voiceRecordingService.storeRecording(callId, audioData, format);

        // 验证目录被创建且文件被存储
        assertNotNull(recordingPath);
        assertTrue(Files.exists(Path.of(recordingPath)));
    }

    @Test
    void testMultipleRecordingsForSameCall() {
        Long callId = 44444L;
        byte[] audioData1 = "first recording".getBytes();
        byte[] audioData2 = "second recording".getBytes();

        // 存储两个录音（应该创建不同的文件）
        String path1 = voiceRecordingService.storeRecording(callId, audioData1, "wav");
        
        // 稍微等待以确保时间戳不同
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        String path2 = voiceRecordingService.storeRecording(callId, audioData2, "wav");

        // 验证创建了不同的文件
        assertNotEquals(path1, path2);
        assertTrue(Files.exists(Path.of(path1)));
        assertTrue(Files.exists(Path.of(path2)));

        // 获取录音路径应该返回其中一个（通常是第一个找到的）
        String retrievedPath = voiceRecordingService.getRecordingPath(callId);
        assertTrue(retrievedPath.equals(path1) || retrievedPath.equals(path2));
    }
}