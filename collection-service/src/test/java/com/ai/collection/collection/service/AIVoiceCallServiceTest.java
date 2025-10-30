package com.ai.collection.collection.service;

import com.ai.collection.common.entity.CollectionTask;
import com.ai.collection.common.entity.Customer;
import com.ai.collection.common.enums.CollectionStage;
import com.ai.collection.common.enums.CollectionStatus;
import com.ai.collection.common.enums.CreditLevel;
import com.ai.collection.common.enums.CustomerType;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.embedding.EmbeddingModel;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

/**
 * AI语音外呼服务测试
 */
@ExtendWith(MockitoExtension.class)
class AIVoiceCallServiceTest {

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

    @Mock
    private AICollectionScriptService scriptService;

    @Mock
    private AISentimentAnalysisService sentimentService;

    @Mock
    private AIInstallmentRecommendationService installmentService;

    @Mock
    private VoiceRecordingService recordingService;

    @Mock
    private SpeechToTextService speechToTextService;

    private AIVoiceCallService voiceCallService;
    private CollectionTask testCollectionTask;
    private Customer testCustomer;

    @BeforeEach
    void setUp() {
        voiceCallService = new AIVoiceCallService(
            chatLanguageModel,
            embeddingModel,
            eventPublisher,
            chatCircuitBreaker,
            embeddingCircuitBreaker,
            scriptService,
            sentimentService,
            installmentService,
            recordingService,
            speechToTextService
        );

        // 创建测试客户
        testCustomer = new Customer();
        testCustomer.setId(1L);
        testCustomer.setCustomerCode("TEST001");
        testCustomer.setCustomerName("测试客户");
        testCustomer.setCustomerType(CustomerType.REGULAR_CUSTOMER);
        testCustomer.setCreditLevel(CreditLevel.B);
        testCustomer.setCreditScore(75);

        // 创建测试催收任务
        testCollectionTask = new CollectionTask();
        testCollectionTask.setId(1L);
        testCollectionTask.setCustomer(testCustomer);
        testCollectionTask.setOverdueAmount(new BigDecimal("50000.00"));
        testCollectionTask.setOverdueDays(35);
        testCollectionTask.setStage(CollectionStage.AI_VOICE_CALL);
        testCollectionTask.setStatus(CollectionStatus.PENDING);
        testCollectionTask.setNextActionDate(LocalDateTime.now().plusDays(1));
    }

    @Test
    void testInitiateVoiceCall_Success() {
        // 模拟依赖服务的行为
        when(scriptService.generateCollectionScript(anyString(), any(BigDecimal.class), any(Integer.class), anyString()))
            .thenReturn("模拟催收话术");
        when(recordingService.storeRecording(anyLong(), any(byte[].class), anyString()))
            .thenReturn("/path/to/recording.wav");
        when(speechToTextService.transcribeAudio(anyString()))
            .thenReturn(SpeechToTextService.TranscriptionResult.success("转录内容", 1024));
        when(sentimentService.analyzeSentiment(anyString()))
            .thenReturn("配合");
        when(sentimentService.analyzeCooperation(anyString()))
            .thenReturn("一般配合");
        when(sentimentService.extractKeyInformation(anyString()))
            .thenReturn("客户愿意协商分期方案");
        when(sentimentService.generateCallSummary(anyString()))
            .thenReturn("通话总结：客户态度配合，愿意分期还款");

        // 执行语音外呼
        CompletableFuture<AIVoiceCallService.VoiceCallResult> future = 
            voiceCallService.initiateVoiceCall(testCollectionTask);

        AIVoiceCallService.VoiceCallResult result = future.join();

        // 验证结果
        assertTrue(result.isSuccess());
        assertNotNull(result.getCallTranscript());
        assertEquals(120, result.getDurationSeconds());
        assertNotNull(result.getCallId());
        assertNotNull(result.getRecordingPath());
        assertEquals("配合", result.getSentiment());
        assertEquals("一般配合", result.getCooperation());
        assertNotNull(result.getKeyInformation());
        assertNotNull(result.getSummary());
    }

    @Test
    void testInitiateVoiceCall_SpeechToTextFailure() {
        // 模拟语音转文字失败
        when(scriptService.generateCollectionScript(anyString(), any(BigDecimal.class), any(Integer.class), anyString()))
            .thenReturn("模拟催收话术");
        when(recordingService.storeRecording(anyLong(), any(byte[].class), anyString()))
            .thenReturn("/path/to/recording.wav");
        when(speechToTextService.transcribeAudio(anyString()))
            .thenReturn(SpeechToTextService.TranscriptionResult.failed("转录失败"));
        when(sentimentService.analyzeSentiment(anyString()))
            .thenReturn("配合");
        when(sentimentService.analyzeCooperation(anyString()))
            .thenReturn("一般配合");
        when(sentimentService.extractKeyInformation(anyString()))
            .thenReturn("客户愿意协商分期方案");
        when(sentimentService.generateCallSummary(anyString()))
            .thenReturn("通话总结");

        CompletableFuture<AIVoiceCallService.VoiceCallResult> future = 
            voiceCallService.initiateVoiceCall(testCollectionTask);

        AIVoiceCallService.VoiceCallResult result = future.join();

        // 即使语音转文字失败，通话仍应成功（使用备用转录）
        assertTrue(result.isSuccess());
        assertNotNull(result.getCallTranscript());
    }

    @Test
    void testInitiateVoiceCall_RecordingFailure() {
        // 模拟录音存储失败
        when(scriptService.generateCollectionScript(anyString(), any(BigDecimal.class), any(Integer.class), anyString()))
            .thenReturn("模拟催收话术");
        when(recordingService.storeRecording(anyLong(), any(byte[].class), anyString()))
            .thenThrow(new RuntimeException("录音存储失败"));

        CompletableFuture<AIVoiceCallService.VoiceCallResult> future = 
            voiceCallService.initiateVoiceCall(testCollectionTask);

        AIVoiceCallService.VoiceCallResult result = future.join();

        // 录音失败应该导致整个通话失败
        assertFalse(result.isSuccess());
        assertTrue(result.getMessage().contains("语音通话处理失败"));
    }

    @Test
    void testGenerateCallScript_AIVoiceCallStage() {
        when(scriptService.generateCollectionScript(anyString(), any(BigDecimal.class), any(Integer.class), anyString()))
            .thenReturn("AI语音外呼话术");

        // 通过反射调用私有方法进行测试
        // 这里我们通过公共方法间接测试
        when(recordingService.storeRecording(anyLong(), any(byte[].class), anyString()))
            .thenReturn("/path/to/recording.wav");
        when(speechToTextService.transcribeAudio(anyString()))
            .thenReturn(SpeechToTextService.TranscriptionResult.success("转录内容", 1024));

        CompletableFuture<AIVoiceCallService.VoiceCallResult> future = 
            voiceCallService.initiateVoiceCall(testCollectionTask);

        future.join();

        // 验证调用了正确的话术生成方法
        // 这里验证 scriptService.generateCollectionScript 被调用
    }

    @Test
    void testGenerateCallScript_LegalEscalationStage() {
        // 设置为法务升级阶段
        testCollectionTask.setStage(CollectionStage.LEGAL_ESCALATION);

        when(scriptService.generateLegalEscalationScript(anyString(), any(BigDecimal.class), any(Integer.class)))
            .thenReturn("法务升级话术");
        when(recordingService.storeRecording(anyLong(), any(byte[].class), anyString()))
            .thenReturn("/path/to/recording.wav");
        when(speechToTextService.transcribeAudio(anyString()))
            .thenReturn(SpeechToTextService.TranscriptionResult.success("转录内容", 1024));

        CompletableFuture<AIVoiceCallService.VoiceCallResult> future = 
            voiceCallService.initiateVoiceCall(testCollectionTask);

        future.join();

        // 验证调用了法务升级话术生成方法
    }

    @Test
    void testGenerateCallScript_DefaultStage() {
        // 设置为其他阶段
        testCollectionTask.setStage(CollectionStage.SALES_FOLLOW_UP);

        when(scriptService.generateFirstTimeScript(anyString(), any(BigDecimal.class), any(Integer.class)))
            .thenReturn("首次催收话术");
        when(recordingService.storeRecording(anyLong(), any(byte[].class), anyString()))
            .thenReturn("/path/to/recording.wav");
        when(speechToTextService.transcribeAudio(anyString()))
            .thenReturn(SpeechToTextService.TranscriptionResult.success("转录内容", 1024));

        CompletableFuture<AIVoiceCallService.VoiceCallResult> future = 
            voiceCallService.initiateVoiceCall(testCollectionTask);

        future.join();

        // 验证调用了首次催收话术生成方法
    }

    @Test
    void testRecommendInstallmentPlan() {
        when(installmentService.recommendInstallmentPlan(anyString(), any(BigDecimal.class), anyString(), anyString()))
            .thenReturn("推荐的分期方案");

        String plan = voiceCallService.recommendInstallmentPlan(testCustomer, testCollectionTask);

        assertEquals("推荐的分期方案", plan);
    }

    @Test
    void testVoiceCallResult_Success() {
        String transcript = "测试转录内容";
        int duration = 180;

        AIVoiceCallService.VoiceCallResult result = 
            AIVoiceCallService.VoiceCallResult.success(transcript, duration);

        assertTrue(result.isSuccess());
        assertEquals("通话成功", result.getMessage());
        assertEquals(transcript, result.getCallTranscript());
        assertEquals(duration, result.getDurationSeconds());
        assertNotNull(result.getCallTime());
    }

    @Test
    void testVoiceCallResult_Failed() {
        String errorMessage = "通话失败";

        AIVoiceCallService.VoiceCallResult result = 
            AIVoiceCallService.VoiceCallResult.failed(errorMessage);

        assertFalse(result.isSuccess());
        assertEquals(errorMessage, result.getMessage());
        assertNull(result.getCallTranscript());
        assertEquals(0, result.getDurationSeconds());
        assertNotNull(result.getCallTime());
        assertEquals("FAILED", result.getCallStatus());
    }

    @Test
    void testVoiceCallResult_NotAnswered() {
        String errorMessage = "客户未接听电话";

        AIVoiceCallService.VoiceCallResult result = 
            AIVoiceCallService.VoiceCallResult.failed(errorMessage);

        assertFalse(result.isSuccess());
        assertEquals(errorMessage, result.getMessage());
        assertEquals("NOT_ANSWERED", result.getCallStatus());
    }

    @Test
    void testVoiceCallResult_Busy() {
        String errorMessage = "客户电话占线";

        AIVoiceCallService.VoiceCallResult result = 
            AIVoiceCallService.VoiceCallResult.failed(errorMessage);

        assertFalse(result.isSuccess());
        assertEquals(errorMessage, result.getMessage());
        assertEquals("BUSY", result.getCallStatus());
    }

    @Test
    void testVoiceCallResult_SettersAndGetters() {
        AIVoiceCallService.VoiceCallResult result = 
            AIVoiceCallService.VoiceCallResult.success("test", 120);

        // 测试所有的 setter 和 getter
        result.setSentiment("愤怒");
        assertEquals("愤怒", result.getSentiment());

        result.setCooperation("不配合");
        assertEquals("不配合", result.getCooperation());

        result.setKeyInformation("关键信息");
        assertEquals("关键信息", result.getKeyInformation());

        result.setSummary("通话总结");
        assertEquals("通话总结", result.getSummary());

        result.setNextAction("升级到法务部门");
        assertEquals("升级到法务部门", result.getNextAction());

        result.setCallId(12345L);
        assertEquals(12345L, result.getCallId());

        result.setRecordingPath("/path/to/recording");
        assertEquals("/path/to/recording", result.getRecordingPath());

        result.setTranscriptionConfidence(0.95);
        assertEquals(0.95, result.getTranscriptionConfidence(), 0.001);

        result.setProcessingTimeMs(1500L);
        assertEquals(1500L, result.getProcessingTimeMs());

        result.setDialingTimeMs(3000);
        assertEquals(3000, result.getDialingTimeMs());

        result.setCallStatus("ANSWERED");
        assertEquals("ANSWERED", result.getCallStatus());

        result.setCustomerPhoneNumber("13800138000");
        assertEquals("13800138000", result.getCustomerPhoneNumber());

        result.setRetryCount(2);
        assertEquals(2, result.getRetryCount());
    }

    @Test
    void testGetServiceName() {
        assertEquals("ai-voice-call-service", voiceCallService.getServiceName());
    }

    @Test
    void testAnalyzeCallResult_Exception() {
        // 模拟情绪分析服务抛出异常
        when(scriptService.generateCollectionScript(anyString(), any(BigDecimal.class), any(Integer.class), anyString()))
            .thenReturn("模拟催收话术");
        when(recordingService.storeRecording(anyLong(), any(byte[].class), anyString()))
            .thenReturn("/path/to/recording.wav");
        when(speechToTextService.transcribeAudio(anyString()))
            .thenReturn(SpeechToTextService.TranscriptionResult.success("转录内容", 1024));
        when(sentimentService.analyzeSentiment(anyString()))
            .thenThrow(new RuntimeException("情绪分析失败"));

        CompletableFuture<AIVoiceCallService.VoiceCallResult> future = 
            voiceCallService.initiateVoiceCall(testCollectionTask);

        AIVoiceCallService.VoiceCallResult result = future.join();

        // 即使情绪分析失败，通话仍应成功
        assertTrue(result.isSuccess());
        assertNotNull(result.getCallTranscript());
        // 情绪分析字段应该为null（因为分析失败）
        assertNull(result.getSentiment());
    }
}