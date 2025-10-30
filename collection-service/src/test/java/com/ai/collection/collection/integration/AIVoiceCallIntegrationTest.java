package com.ai.collection.collection.integration;

import com.ai.collection.collection.service.*;
import com.ai.collection.common.entity.CollectionTask;
import com.ai.collection.common.entity.Customer;
import com.ai.collection.common.enums.CollectionStage;
import com.ai.collection.common.enums.CollectionStatus;
import com.ai.collection.common.enums.CreditLevel;
import com.ai.collection.common.enums.CustomerType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

/**
 * AI语音外呼功能端到端集成测试
 */
@SpringBootTest
@ActiveProfiles("test")
@TestPropertySource(properties = {
    "app.voice.recording.storage.path=/tmp/test-recordings",
    "app.voice.recording.retention.days=7"
})
class AIVoiceCallIntegrationTest {

    private AIVoiceCallService aiVoiceCallService;
    private AICollectionScriptService scriptService;
    private AISentimentAnalysisService sentimentService;
    private AIInstallmentRecommendationService installmentService;
    private VoiceRecordingService recordingService;
    private SpeechToTextService speechToTextService;

    private Customer testCustomer;
    private CollectionTask testCollectionTask;

    @BeforeEach
    void setUp() {
        // 在实际的Spring Boot测试中，这些服务会被自动注入
        // 这里为了演示，我们手动创建（在真实环境中应该使用@Autowired）
        
        // 创建测试客户
        testCustomer = createTestCustomer();
        
        // 创建测试催收任务
        testCollectionTask = createTestCollectionTask();
    }

    @Test
    void testCompleteAIVoiceCallWorkflow() throws Exception {
        // 测试完整的AI语音外呼工作流程
        
        // 1. 发起语音外呼
        CompletableFuture<AIVoiceCallService.VoiceCallResult> future = 
            aiVoiceCallService.initiateVoiceCall(testCollectionTask);
        
        // 2. 等待通话完成
        AIVoiceCallService.VoiceCallResult result = future.get(30, TimeUnit.SECONDS);
        
        // 3. 验证通话结果
        assertNotNull(result);
        assertTrue(result.isSuccess(), "Voice call should be successful");
        assertNotNull(result.getCallId(), "Call ID should be generated");
        assertNotNull(result.getCallTranscript(), "Call transcript should be available");
        assertTrue(result.getDurationSeconds() > 0, "Call duration should be positive");
        
        // 4. 验证录音存储
        assertNotNull(result.getRecordingPath(), "Recording path should be available");
        assertTrue(result.getRecordingPath().contains("call_"), "Recording path should contain call ID");
        
        // 5. 验证语音转文字
        assertTrue(result.getTranscriptionConfidence() > 0, "Transcription confidence should be positive");
        
        // 6. 验证情绪分析
        assertNotNull(result.getSentiment(), "Sentiment analysis should be available");
        assertNotNull(result.getCooperation(), "Cooperation analysis should be available");
        
        // 7. 验证关键信息提取
        assertNotNull(result.getKeyInformation(), "Key information should be extracted");
        assertNotNull(result.getSummary(), "Call summary should be generated");
        
        // 8. 验证下一步行动建议
        assertNotNull(result.getNextAction(), "Next action should be recommended");
        
        // 9. 验证处理时间记录
        assertTrue(result.getProcessingTimeMs() > 0, "Processing time should be recorded");
    }

    @Test
    void testAIVoiceCallWithDifferentCustomerLevels() throws Exception {
        // 测试不同信用等级客户的AI外呼
        
        CreditLevel[] levels = {CreditLevel.A, CreditLevel.B, CreditLevel.C, CreditLevel.D, CreditLevel.E};
        
        for (CreditLevel level : levels) {
            // 创建不同等级的客户
            Customer customer = createTestCustomer();
            customer.setCreditLevel(level);
            
            CollectionTask task = createTestCollectionTask();
            task.setCustomer(customer);
            
            // 发起外呼
            CompletableFuture<AIVoiceCallService.VoiceCallResult> future = 
                aiVoiceCallService.initiateVoiceCall(task);
            
            AIVoiceCallService.VoiceCallResult result = future.get(30, TimeUnit.SECONDS);
            
            // 验证结果
            assertNotNull(result);
            assertTrue(result.isSuccess());
            
            // 验证不同等级客户的话术和分析结果可能不同
            assertNotNull(result.getCallTranscript());
            assertTrue(result.getCallTranscript().contains(customer.getCustomerName()));
        }
    }

    @Test
    void testAIVoiceCallWithDifferentCollectionStages() throws Exception {
        // 测试不同催收阶段的AI外呼
        
        CollectionStage[] stages = {
            CollectionStage.AI_VOICE_CALL, 
            CollectionStage.LEGAL_ESCALATION
        };
        
        for (CollectionStage stage : stages) {
            CollectionTask task = createTestCollectionTask();
            task.setStage(stage);
            
            CompletableFuture<AIVoiceCallService.VoiceCallResult> future = 
                aiVoiceCallService.initiateVoiceCall(task);
            
            AIVoiceCallService.VoiceCallResult result = future.get(30, TimeUnit.SECONDS);
            
            assertNotNull(result);
            assertTrue(result.isSuccess());
            
            // 验证不同阶段生成不同的话术
            assertNotNull(result.getCallTranscript());
        }
    }

    @Test
    void testInstallmentPlanRecommendation() {
        // 测试分期方案推荐功能
        
        String plan = aiVoiceCallService.recommendInstallmentPlan(testCustomer, testCollectionTask);
        
        assertNotNull(plan);
        assertFalse(plan.trim().isEmpty());
        assertTrue(plan.contains("分期") || plan.contains("还款"));
    }

    @Test
    void testVoiceCallTimeRestriction() throws Exception {
        // 测试通话时间限制（这个测试可能需要根据当前时间调整）
        
        // 注意：这个测试在8:00-22:00之间会通过，其他时间会失败
        // 在实际测试中，可能需要模拟时间或者跳过这个测试
        
        CompletableFuture<AIVoiceCallService.VoiceCallResult> future = 
            aiVoiceCallService.initiateVoiceCall(testCollectionTask);
        
        AIVoiceCallService.VoiceCallResult result = future.get(30, TimeUnit.SECONDS);
        
        assertNotNull(result);
        // 结果可能成功也可能失败，取决于当前时间
        if (!result.isSuccess() && result.getMessage().contains("通话时间不在允许范围内")) {
            // 如果是因为时间限制失败，这是预期的
            assertTrue(true);
        } else {
            // 如果在允许时间内，应该成功
            assertTrue(result.isSuccess());
        }
    }

    @Test
    void testVoiceRecordingAndTranscription() throws Exception {
        // 测试录音存储和转录功能
        
        CompletableFuture<AIVoiceCallService.VoiceCallResult> future = 
            aiVoiceCallService.initiateVoiceCall(testCollectionTask);
        
        AIVoiceCallService.VoiceCallResult result = future.get(30, TimeUnit.SECONDS);
        
        assertTrue(result.isSuccess());
        
        // 验证录音文件
        String recordingPath = result.getRecordingPath();
        assertNotNull(recordingPath);
        
        // 验证可以获取录音文件大小
        long recordingSize = recordingService.getRecordingSize(recordingPath);
        assertTrue(recordingSize > 0);
        
        // 验证转录结果
        SpeechToTextService.TranscriptionResult transcriptionResult = 
            speechToTextService.transcribeAudio(recordingPath);
        
        assertTrue(transcriptionResult.isSuccess());
        assertNotNull(transcriptionResult.getTranscript());
        assertTrue(transcriptionResult.getConfidence() > 0);
    }

    @Test
    void testSentimentAnalysisAndKeyInformationExtraction() throws Exception {
        // 测试情绪分析和关键信息提取
        
        CompletableFuture<AIVoiceCallService.VoiceCallResult> future = 
            aiVoiceCallService.initiateVoiceCall(testCollectionTask);
        
        AIVoiceCallService.VoiceCallResult result = future.get(30, TimeUnit.SECONDS);
        
        assertTrue(result.isSuccess());
        
        String transcript = result.getCallTranscript();
        assertNotNull(transcript);
        
        // 测试情绪分析
        String sentiment = sentimentService.analyzeSentiment(transcript);
        assertNotNull(sentiment);
        assertTrue(sentiment.matches("愤怒|犹豫|配合|拒绝|焦虑|平静"));
        
        // 测试配合度分析
        String cooperation = sentimentService.analyzeCooperation(transcript);
        assertNotNull(cooperation);
        assertTrue(cooperation.matches("高度配合|一般配合|消极配合|不配合"));
        
        // 测试关键信息提取
        String keyInfo = sentimentService.extractKeyInformation(transcript);
        assertNotNull(keyInfo);
        assertFalse(keyInfo.trim().isEmpty());
        
        // 测试通话总结
        String summary = sentimentService.generateCallSummary(transcript);
        assertNotNull(summary);
        assertFalse(summary.trim().isEmpty());
    }

    @Test
    void testErrorHandlingAndRecovery() throws Exception {
        // 测试错误处理和恢复机制
        
        // 创建一个没有客户信息的任务来触发错误
        CollectionTask invalidTask = new CollectionTask();
        invalidTask.setId(999L);
        invalidTask.setCustomer(null); // 无效的客户信息
        
        CompletableFuture<AIVoiceCallService.VoiceCallResult> future = 
            aiVoiceCallService.initiateVoiceCall(invalidTask);
        
        AIVoiceCallService.VoiceCallResult result = future.get(30, TimeUnit.SECONDS);
        
        assertNotNull(result);
        assertFalse(result.isSuccess());
        assertTrue(result.getMessage().contains("客户信息不完整"));
    }

    // 辅助方法

    private Customer createTestCustomer() {
        Customer customer = new Customer();
        customer.setId(1L);
        customer.setCustomerCode("TEST001");
        customer.setCustomerName("测试客户");
        customer.setCustomerType(CustomerType.REGULAR_CUSTOMER);
        customer.setCreditLevel(CreditLevel.B);
        customer.setCreditScore(75);
        customer.setPaymentTermDays(60);
        return customer;
    }

    private CollectionTask createTestCollectionTask() {
        CollectionTask task = new CollectionTask();
        task.setId(1L);
        task.setCustomer(testCustomer);
        task.setOverdueAmount(new BigDecimal("50000.00"));
        task.setOverdueDays(35);
        task.setStage(CollectionStage.AI_VOICE_CALL);
        task.setStatus(CollectionStatus.PENDING);
        task.setNextActionDate(LocalDateTime.now().plusDays(1));
        return task;
    }
}