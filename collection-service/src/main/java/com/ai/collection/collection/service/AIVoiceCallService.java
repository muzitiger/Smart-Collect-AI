package com.ai.collection.collection.service;

import com.ai.collection.common.service.BaseAIService;
import com.ai.collection.common.entity.CollectionTask;
import com.ai.collection.common.entity.Customer;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.embedding.EmbeddingModel;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.concurrent.CompletableFuture;

/**
 * AI语音外呼服务
 */
@Service
public class AIVoiceCallService extends BaseAIService {

    private static final Logger logger = LoggerFactory.getLogger(AIVoiceCallService.class);

    private final AICollectionScriptService scriptService;
    private final AISentimentAnalysisService sentimentService;
    private final AIInstallmentRecommendationService installmentService;
    private final VoiceRecordingService recordingService;
    private final SpeechToTextService speechToTextService;

    public AIVoiceCallService(ChatLanguageModel chatLanguageModel,
                            EmbeddingModel embeddingModel,
                            ApplicationEventPublisher eventPublisher,
                            CircuitBreaker chatCircuitBreaker,
                            CircuitBreaker embeddingCircuitBreaker,
                            AICollectionScriptService scriptService,
                            AISentimentAnalysisService sentimentService,
                            AIInstallmentRecommendationService installmentService,
                            VoiceRecordingService recordingService,
                            SpeechToTextService speechToTextService) {
        super(chatLanguageModel, embeddingModel, eventPublisher, chatCircuitBreaker, embeddingCircuitBreaker);
        this.scriptService = scriptService;
        this.sentimentService = sentimentService;
        this.installmentService = installmentService;
        this.recordingService = recordingService;
        this.speechToTextService = speechToTextService;
    }

    /**
     * 发起AI语音外呼
     */
    public CompletableFuture<VoiceCallResult> initiateVoiceCall(CollectionTask collectionTask) {
        return CompletableFuture.supplyAsync(() -> {
            long startTime = System.currentTimeMillis();
            VoiceCallResult result = null;
            
            try {
                // 检查通话时间限制
                if (!isCallTimeAllowed()) {
                    logger.warn("Voice call not allowed at current time: {}", LocalDateTime.now());
                    return VoiceCallResult.failed("通话时间不在允许范围内（8:00-22:00）");
                }

                Customer customer = collectionTask.getCustomer();
                
                // 验证客户信息
                if (customer == null || customer.getCustomerName() == null) {
                    return VoiceCallResult.failed("客户信息不完整");
                }
                
                // 检查客户是否在白名单中（白名单客户不进行AI外呼）
                if (isCustomerWhitelisted(customer)) {
                    logger.info("Customer {} is whitelisted, skipping AI voice call", customer.getCustomerCode());
                    return VoiceCallResult.failed("客户在白名单中，跳过AI外呼");
                }
                
                // 生成催收话术
                String script = generateCallScript(collectionTask);
                if (script == null || script.trim().isEmpty()) {
                    return VoiceCallResult.failed("催收话术生成失败");
                }
                
                // 模拟语音通话（实际实现需要集成语音服务）
                result = simulateVoiceCall(customer, script, collectionTask);
                
                // 分析通话结果
                if (result.isSuccess() && result.getCallTranscript() != null) {
                    analyzeCallResult(result);
                    
                    // 根据分析结果推荐后续行动
                    recommendNextAction(result, collectionTask);
                }
                
                // 记录通话统计信息
                long processingTime = System.currentTimeMillis() - startTime;
                result.setProcessingTimeMs(processingTime);
                
                logger.info("Voice call completed for customer {} in {}ms", 
                           customer.getCustomerCode(), processingTime);
                
                return result;
                
            } catch (Exception e) {
                logger.error("Voice call failed for collection task: {}", collectionTask.getId(), e);
                result = VoiceCallResult.failed("语音外呼失败: " + e.getMessage());
                result.setProcessingTimeMs(System.currentTimeMillis() - startTime);
                return result;
            }
        });
    }

    /**
     * 生成通话话术
     */
    private String generateCallScript(CollectionTask collectionTask) {
        Customer customer = collectionTask.getCustomer();
        
        // 根据催收阶段生成不同的话术
        switch (collectionTask.getStage()) {
            case AI_VOICE_CALL:
                return scriptService.generateCollectionScript(
                    customer.getCustomerName(),
                    collectionTask.getOverdueAmount(),
                    collectionTask.getOverdueDays(),
                    customer.getCreditLevel().name()
                );
            case LEGAL_ESCALATION:
                return scriptService.generateLegalEscalationScript(
                    customer.getCustomerName(),
                    collectionTask.getOverdueAmount(),
                    collectionTask.getOverdueDays()
                );
            default:
                return scriptService.generateFirstTimeScript(
                    customer.getCustomerName(),
                    collectionTask.getOverdueAmount(),
                    collectionTask.getOverdueDays()
                );
        }
    }

    /**
     * 检查客户是否在白名单中
     */
    private boolean isCustomerWhitelisted(Customer customer) {
        // 检查客户的白名单状态
        return customer.getWhitelistStatus() != null && 
               customer.getWhitelistStatus().isActive();
    }

    /**
     * 推荐下一步行动
     */
    private void recommendNextAction(VoiceCallResult result, CollectionTask task) {
        try {
            String sentiment = result.getSentiment();
            String cooperation = result.getCooperation();
            
            if ("配合".equals(sentiment) && "高度配合".equals(cooperation)) {
                result.setNextAction("跟进分期方案确认，3天内联系");
            } else if ("犹豫".equals(sentiment)) {
                result.setNextAction("提供更多分期选项，1周内再次联系");
            } else if ("拒绝".equals(sentiment) || "不配合".equals(cooperation)) {
                result.setNextAction("考虑升级到法务部门处理");
            } else if ("愤怒".equals(sentiment)) {
                result.setNextAction("暂停催收24小时，后续由人工处理");
            } else {
                result.setNextAction("继续按标准流程跟进");
            }
            
            logger.debug("Recommended next action for call {}: {}", result.getCallId(), result.getNextAction());
            
        } catch (Exception e) {
            logger.warn("Failed to recommend next action for call: {}", result.getCallId(), e);
            result.setNextAction("按标准流程跟进");
        }
    }

    /**
     * 模拟语音通话（实际实现需要集成真实的语音服务）
     */
    private VoiceCallResult simulateVoiceCall(Customer customer, String script, CollectionTask task) {
        logger.info("Simulating voice call to customer: {} for task: {}", 
                   customer.getCustomerName(), task.getId());
        
        // 模拟通话过程
        try {
            // 模拟拨号和接通时间
            int dialingTime = 3000 + (int)(Math.random() * 2000); // 3-5秒
            Thread.sleep(dialingTime);
            
            // 模拟通话是否接通（90%接通率）
            boolean callAnswered = Math.random() > 0.1;
            if (!callAnswered) {
                logger.info("Call not answered for customer: {}", customer.getCustomerName());
                return VoiceCallResult.failed("客户未接听电话");
            }
            
            // 模拟通话时长（1-5分钟）
            int callDuration = 60 + (int)(Math.random() * 240);
            Thread.sleep(Math.min(callDuration * 10, 2000)); // 实际等待时间缩短用于测试
            
            // 生成模拟录音数据
            byte[] mockAudioData = generateMockAudioData(callDuration);
            Long callId = System.currentTimeMillis(); // 使用时间戳作为通话ID
            
            // 存储录音
            String recordingPath = recordingService.storeRecording(callId, mockAudioData, "wav");
            logger.info("Voice recording stored at: {}", recordingPath);
            
            // 语音转文字
            SpeechToTextService.TranscriptionResult transcriptionResult = 
                speechToTextService.transcribeAudio(recordingPath);
            
            String transcript;
            double confidence = 0.0;
            
            if (transcriptionResult.isSuccess()) {
                transcript = transcriptionResult.getTranscript();
                confidence = transcriptionResult.getConfidence();
                logger.info("Speech-to-text conversion successful, confidence: {:.2f}", confidence);
            } else {
                // 如果语音转文字失败，使用备用的模拟转录
                transcript = generateMockTranscript(customer, script, task);
                confidence = 0.75; // 备用转录的置信度
                logger.warn("Speech-to-text conversion failed, using mock transcript");
            }
            
            VoiceCallResult result = VoiceCallResult.success(transcript, callDuration);
            result.setCallId(callId);
            result.setRecordingPath(recordingPath);
            result.setTranscriptionConfidence(confidence);
            result.setDialingTimeMs(dialingTime);
            
            return result;
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return VoiceCallResult.failed("通话被中断");
        } catch (Exception e) {
            logger.error("Voice call simulation failed", e);
            return VoiceCallResult.failed("语音通话处理失败: " + e.getMessage());
        }
    }

    /**
     * 生成模拟通话记录（用于测试）
     */
    private String generateMockTranscript(Customer customer, String script, CollectionTask task) {
        // 根据客户信用等级和逾期情况生成不同的对话
        String customerResponse = generateCustomerResponse(customer, task);
        
        return String.format("""
            [通话开始时间: %s]
            
            催收员：您好，我是XX公司的客服，请问是%s先生/女士吗？
            
            客户（%s）：是的，我是。
            
            催收员：%s
            
            客户：%s
            
            催收员：我理解您的情况。根据您的信用记录，我们可以为您提供一些解决方案。
            
            客户：具体有什么方案？
            
            催收员：我们可以提供分期还款方案，或者您也可以考虑部分还款。您看哪种比较合适？
            
            客户：%s
            
            催收员：好的，我会为您记录下来。请您在约定时间内联系我们确认。
            
            客户：好的，谢谢。
            
            [通话结束时间: %s]
            [通话时长: %d秒]
            """, 
            LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")),
            customer.getCustomerName(),
            customer.getCustomerName(),
            script.length() > 100 ? script.substring(0, 100) + "..." : script,
            customerResponse,
            generateFollowUpResponse(customer),
            LocalDateTime.now().plusMinutes(2).format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")),
            task.getOverdueDays() != null ? Math.min(task.getOverdueDays() * 10, 300) : 120
        );
    }

    /**
     * 根据客户情况生成客户回应
     */
    private String generateCustomerResponse(Customer customer, CollectionTask task) {
        String[] responses;
        
        // 根据信用等级生成不同的回应
        switch (customer.getCreditLevel()) {
            case A:
            case B:
                responses = new String[]{
                    "我知道逾期了，最近确实资金紧张，但我会尽快处理的。",
                    "抱歉，公司最近回款慢了一些，我正在想办法解决。",
                    "我理解，这确实是我的责任，让我看看怎么安排。"
                };
                break;
            case C:
                responses = new String[]{
                    "最近生意不太好，能不能宽限几天？",
                    "我知道逾期了，但现在真的有困难。",
                    "能不能分期还款？一次性还清压力太大。"
                };
                break;
            case D:
            case E:
                responses = new String[]{
                    "我现在真的没钱，你们能理解一下吗？",
                    "这个月特别困难，下个月应该会好一些。",
                    "能不能再给我一些时间？我一定会还的。"
                };
                break;
            default:
                responses = new String[]{
                    "我知道逾期了，最近资金确实紧张。"
                };
        }
        
        return responses[(int)(Math.random() * responses.length)];
    }

    /**
     * 生成后续回应
     */
    private String generateFollowUpResponse(Customer customer) {
        String[] responses = {
            "让我考虑一下，明天给您回复可以吗？",
            "我需要和家人商量一下，后天联系您。",
            "这个方案听起来不错，我尽快确认。",
            "我先看看资金情况，三天内给您答复。",
            "好的，我会按照这个方案来安排。"
        };
        
        return responses[(int)(Math.random() * responses.length)];
    }

    /**
     * 分析通话结果
     */
    private void analyzeCallResult(VoiceCallResult result) {
        try {
            // 情绪分析
            String sentiment = sentimentService.analyzeSentiment(result.getCallTranscript());
            result.setSentiment(sentiment);
            
            // 配合度分析
            String cooperation = sentimentService.analyzeCooperation(result.getCallTranscript());
            result.setCooperation(cooperation);
            
            // 提取关键信息
            String keyInfo = sentimentService.extractKeyInformation(result.getCallTranscript());
            result.setKeyInformation(keyInfo);
            
            // 生成通话总结
            String summary = sentimentService.generateCallSummary(result.getCallTranscript());
            result.setSummary(summary);
            
            logger.info("Call analysis completed - Sentiment: {}, Cooperation: {}", sentiment, cooperation);
            
        } catch (Exception e) {
            logger.error("Failed to analyze call result", e);
        }
    }

    /**
     * 检查是否在允许的通话时间内
     */
    private boolean isCallTimeAllowed() {
        LocalTime now = LocalTime.now();
        LocalTime startTime = LocalTime.of(8, 0);
        LocalTime endTime = LocalTime.of(22, 0);
        
        return now.isAfter(startTime) && now.isBefore(endTime);
    }

    /**
     * 推荐分期方案
     */
    public String recommendInstallmentPlan(Customer customer, CollectionTask task) {
        return installmentService.recommendInstallmentPlan(
            customer.getCreditLevel().name(),
            task.getOverdueAmount(),
            "良好", // 这里应该从历史记录中获取
            customer.getCustomerType().name()
        );
    }

    @Override
    protected String getServiceName() {
        return "ai-voice-call-service";
    }

    /**
     * 生成模拟音频数据
     */
    private byte[] generateMockAudioData(int durationSeconds) {
        // 根据通话时长生成相应大小的音频数据
        // 假设音频质量为 16kHz, 16bit, mono，每秒约32KB
        int audioSize = durationSeconds * 32 * 1024;
        byte[] mockData = new byte[audioSize];
        
        // 生成更真实的音频波形数据
        for (int i = 0; i < mockData.length; i++) {
            // 混合多个频率的正弦波来模拟语音
            double sample = 0;
            sample += Math.sin(2 * Math.PI * 440 * i / 32000) * 0.3; // 440Hz基频
            sample += Math.sin(2 * Math.PI * 880 * i / 32000) * 0.2; // 880Hz谐波
            sample += Math.sin(2 * Math.PI * 220 * i / 32000) * 0.1; // 220Hz低频
            
            // 添加一些随机噪声模拟环境音
            sample += (Math.random() - 0.5) * 0.05;
            
            // 转换为字节
            mockData[i] = (byte) (sample * 127);
        }
        
        logger.debug("Generated mock audio data: {} bytes for {} seconds", audioSize, durationSeconds);
        return mockData;
    }

    /**
     * 生成模拟音频数据（兼容性方法）
     */
    private byte[] generateMockAudioData() {
        return generateMockAudioData(120); // 默认2分钟
    }

    /**
     * 语音通话结果
     */
    public static class VoiceCallResult {
        private boolean success;
        private String message;
        private String callTranscript;
        private int durationSeconds;
        private String sentiment;
        private String cooperation;
        private String keyInformation;
        private String summary;
        private String nextAction;
        private LocalDateTime callTime;
        private Long callId;
        private String recordingPath;
        private double transcriptionConfidence;
        private long processingTimeMs;
        private int dialingTimeMs;
        private String callStatus; // ANSWERED, NOT_ANSWERED, BUSY, FAILED
        private String customerPhoneNumber;
        private int retryCount;

        private VoiceCallResult(boolean success, String message) {
            this.success = success;
            this.message = message;
            this.callTime = LocalDateTime.now();
            this.callStatus = success ? "ANSWERED" : "FAILED";
            this.retryCount = 0;
        }

        public static VoiceCallResult success(String transcript, int duration) {
            VoiceCallResult result = new VoiceCallResult(true, "通话成功");
            result.callTranscript = transcript;
            result.durationSeconds = duration;
            result.callStatus = "ANSWERED";
            return result;
        }

        public static VoiceCallResult failed(String message) {
            VoiceCallResult result = new VoiceCallResult(false, message);
            if (message.contains("未接听")) {
                result.callStatus = "NOT_ANSWERED";
            } else if (message.contains("占线")) {
                result.callStatus = "BUSY";
            } else {
                result.callStatus = "FAILED";
            }
            return result;
        }

        // Getters and setters
        public boolean isSuccess() { return success; }
        public String getMessage() { return message; }
        public String getCallTranscript() { return callTranscript; }
        public int getDurationSeconds() { return durationSeconds; }
        public String getSentiment() { return sentiment; }
        public void setSentiment(String sentiment) { this.sentiment = sentiment; }
        public String getCooperation() { return cooperation; }
        public void setCooperation(String cooperation) { this.cooperation = cooperation; }
        public String getKeyInformation() { return keyInformation; }
        public void setKeyInformation(String keyInformation) { this.keyInformation = keyInformation; }
        public String getSummary() { return summary; }
        public void setSummary(String summary) { this.summary = summary; }
        public String getNextAction() { return nextAction; }
        public void setNextAction(String nextAction) { this.nextAction = nextAction; }
        public LocalDateTime getCallTime() { return callTime; }
        public Long getCallId() { return callId; }
        public void setCallId(Long callId) { this.callId = callId; }
        public String getRecordingPath() { return recordingPath; }
        public void setRecordingPath(String recordingPath) { this.recordingPath = recordingPath; }
        public double getTranscriptionConfidence() { return transcriptionConfidence; }
        public void setTranscriptionConfidence(double transcriptionConfidence) { this.transcriptionConfidence = transcriptionConfidence; }
        public long getProcessingTimeMs() { return processingTimeMs; }
        public void setProcessingTimeMs(long processingTimeMs) { this.processingTimeMs = processingTimeMs; }
        public int getDialingTimeMs() { return dialingTimeMs; }
        public void setDialingTimeMs(int dialingTimeMs) { this.dialingTimeMs = dialingTimeMs; }
        public String getCallStatus() { return callStatus; }
        public void setCallStatus(String callStatus) { this.callStatus = callStatus; }
        public String getCustomerPhoneNumber() { return customerPhoneNumber; }
        public void setCustomerPhoneNumber(String customerPhoneNumber) { this.customerPhoneNumber = customerPhoneNumber; }
        public int getRetryCount() { return retryCount; }
        public void setRetryCount(int retryCount) { this.retryCount = retryCount; }
    }
}