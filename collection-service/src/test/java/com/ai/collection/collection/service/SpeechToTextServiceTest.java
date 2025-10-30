package com.ai.collection.collection.service;

import com.ai.collection.common.service.BaseAIService;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.embedding.EmbeddingModel;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * 语音转文字服务测试
 */
@ExtendWith(MockitoExtension.class)
class SpeechToTextServiceTest {

    @Mock
    private ChatLanguageModel chatLanguageModel;

    @Mock
    private EmbeddingModel embeddingModel;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    @Mock
    private CircuitBreaker chatCircuitBreaker;

    @Mock
    private CircuitBreaker embeddingCircuitBreaker;

    private SpeechToTextService speechToTextService;

    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() {
        // 模拟熔断器行为
        when(chatCircuitBreaker.executeSupplier(any())).thenAnswer(invocation -> {
            return invocation.getArgument(0, java.util.function.Supplier.class).get();
        });

        speechToTextService = new SpeechToTextService(
            chatLanguageModel,
            embeddingModel,
            eventPublisher,
            chatCircuitBreaker,
            embeddingCircuitBreaker
        );
    }

    @Test
    void testTranscribeAudio_Success() throws IOException {
        // 创建测试音频文件
        Path audioFile = tempDir.resolve("test_call_123.wav");
        Files.write(audioFile, "mock audio data".getBytes());

        // 执行转录
        SpeechToTextService.TranscriptionResult result = 
            speechToTextService.transcribeAudio(audioFile.toString());

        // 验证结果
        assertTrue(result.isSuccess());
        assertNotNull(result.getTranscript());
        assertTrue(result.getTranscript().length() > 0);
        assertTrue(result.getConfidence() > 0);
        assertEquals("mock audio data".getBytes().length, result.getAudioFileSize());
        assertNotNull(result.getTranscribedAt());
    }

    @Test
    void testTranscribeAudio_FileNotExists() {
        String nonExistentFile = "/non/existent/audio.wav";

        // 应该抛出异常
        assertThrows(RuntimeException.class, () -> {
            speechToTextService.transcribeAudio(nonExistentFile);
        });
    }

    @Test
    void testTranscribeAudio_CallFile() throws IOException {
        // 创建包含"call_"的文件名来测试特殊处理
        Path audioFile = tempDir.resolve("call_12345_20231201_143000.wav");
        Files.write(audioFile, "call audio data".getBytes());

        SpeechToTextService.TranscriptionResult result = 
            speechToTextService.transcribeAudio(audioFile.toString());

        assertTrue(result.isSuccess());
        assertNotNull(result.getTranscript());
        // 验证返回的是通话转录内容
        assertTrue(result.getTranscript().contains("催收员") || result.getTranscript().contains("客户"));
    }

    @Test
    void testTranscribeBatch_Success() throws IOException {
        // 创建多个测试文件
        Path file1 = tempDir.resolve("audio1.wav");
        Path file2 = tempDir.resolve("audio2.wav");
        Path file3 = tempDir.resolve("audio3.wav");

        Files.write(file1, "audio data 1".getBytes());
        Files.write(file2, "audio data 2".getBytes());
        Files.write(file3, "audio data 3".getBytes());

        String[] filePaths = {
            file1.toString(),
            file2.toString(),
            file3.toString()
        };

        // 执行批量转录
        SpeechToTextService.BatchTranscriptionResult batchResult = 
            speechToTextService.transcribeBatch(filePaths);

        // 验证结果
        assertEquals(3, batchResult.getSuccessCount());
        assertEquals(0, batchResult.getErrorCount());

        for (String filePath : filePaths) {
            assertTrue(batchResult.getResults().containsKey(filePath));
            SpeechToTextService.TranscriptionResult result = batchResult.getResults().get(filePath);
            assertTrue(result.isSuccess());
            assertNotNull(result.getTranscript());
        }
    }

    @Test
    void testTranscribeBatch_PartialFailure() throws IOException {
        // 创建一些存在的文件和一些不存在的文件
        Path existingFile = tempDir.resolve("existing.wav");
        Files.write(existingFile, "existing audio data".getBytes());

        String[] filePaths = {
            existingFile.toString(),
            "/non/existent/file1.wav",
            "/non/existent/file2.wav"
        };

        // 执行批量转录
        SpeechToTextService.BatchTranscriptionResult batchResult = 
            speechToTextService.transcribeBatch(filePaths);

        // 验证结果
        assertEquals(1, batchResult.getSuccessCount());
        assertEquals(2, batchResult.getErrorCount());

        // 验证成功的结果
        assertTrue(batchResult.getResults().containsKey(existingFile.toString()));
        SpeechToTextService.TranscriptionResult successResult = 
            batchResult.getResults().get(existingFile.toString());
        assertTrue(successResult.isSuccess());

        // 验证失败的结果
        assertTrue(batchResult.getErrors().containsKey("/non/existent/file1.wav"));
        assertTrue(batchResult.getErrors().containsKey("/non/existent/file2.wav"));
    }

    @Test
    void testTranscribeRealtime() {
        String sessionId = "session_123";
        byte[] audioChunk = "realtime audio chunk".getBytes();

        // 执行实时转录
        String partialTranscript = speechToTextService.transcribeRealtime(audioChunk, sessionId);

        // 验证结果
        assertNotNull(partialTranscript);
        assertTrue(partialTranscript.length() > 0);
    }

    @Test
    void testTranscribeRealtime_DifferentSessions() {
        byte[] audioChunk = "same audio data".getBytes();

        // 不同的会话ID应该可能产生不同的结果
        String result1 = speechToTextService.transcribeRealtime(audioChunk, "session_1");
        String result2 = speechToTextService.transcribeRealtime(audioChunk, "session_2");

        assertNotNull(result1);
        assertNotNull(result2);
        // 结果可能相同也可能不同，这取决于模拟实现
    }

    @Test
    void testTranscribeRealtime_EmptyAudioChunk() {
        String sessionId = "session_empty";
        byte[] emptyChunk = new byte[0];

        String result = speechToTextService.transcribeRealtime(emptyChunk, sessionId);

        assertNotNull(result);
        // 空音频块也应该返回某种结果
    }

    @Test
    void testTranscriptionResult_Success() {
        String transcript = "测试转录内容";
        long fileSize = 1024;

        SpeechToTextService.TranscriptionResult result = 
            SpeechToTextService.TranscriptionResult.success(transcript, fileSize);

        assertTrue(result.isSuccess());
        assertEquals(transcript, result.getTranscript());
        assertEquals(fileSize, result.getAudioFileSize());
        assertNull(result.getErrorMessage());
        assertNotNull(result.getTranscribedAt());
        assertTrue(result.getConfidence() > 0);
        assertEquals("zh-CN", result.getLanguage());
        assertEquals(transcript.length(), result.getWordCount());
        assertTrue(result.getProcessingTimeMs() > 0);
    }

    @Test
    void testTranscriptionResult_SuccessWithCustomParameters() {
        String transcript = "自定义转录内容";
        long fileSize = 2048;
        double confidence = 0.88;
        String language = "en-US";

        SpeechToTextService.TranscriptionResult result = 
            SpeechToTextService.TranscriptionResult.success(transcript, fileSize, confidence, language);

        assertTrue(result.isSuccess());
        assertEquals(transcript, result.getTranscript());
        assertEquals(fileSize, result.getAudioFileSize());
        assertEquals(confidence, result.getConfidence(), 0.001);
        assertEquals(language, result.getLanguage());
        assertEquals(transcript.length(), result.getWordCount());
        assertTrue(result.getProcessingTimeMs() > 0);
    }

    @Test
    void testTranscriptionResult_Failed() {
        String errorMessage = "转录失败";

        SpeechToTextService.TranscriptionResult result = 
            SpeechToTextService.TranscriptionResult.failed(errorMessage);

        assertFalse(result.isSuccess());
        assertEquals(errorMessage, result.getErrorMessage());
        assertNull(result.getTranscript());
        assertEquals(0, result.getAudioFileSize());
        assertNotNull(result.getTranscribedAt());
    }

    @Test
    void testBatchTranscriptionResult() {
        SpeechToTextService.BatchTranscriptionResult batchResult = 
            new SpeechToTextService.BatchTranscriptionResult();

        // 添加成功结果
        String filePath1 = "/path/to/file1.wav";
        SpeechToTextService.TranscriptionResult successResult = 
            SpeechToTextService.TranscriptionResult.success("transcript1", 1024);
        batchResult.addResult(filePath1, successResult);

        // 添加错误
        String filePath2 = "/path/to/file2.wav";
        String errorMessage = "文件不存在";
        batchResult.addError(filePath2, errorMessage);

        // 验证结果
        assertEquals(1, batchResult.getSuccessCount());
        assertEquals(1, batchResult.getErrorCount());

        assertTrue(batchResult.getResults().containsKey(filePath1));
        assertEquals(successResult, batchResult.getResults().get(filePath1));

        assertTrue(batchResult.getErrors().containsKey(filePath2));
        assertEquals(errorMessage, batchResult.getErrors().get(filePath2));
    }

    @Test
    void testGetServiceName() {
        assertEquals("speech-to-text-service", speechToTextService.getServiceName());
    }
}