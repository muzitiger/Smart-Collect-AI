package com.ai.collection.collection.service;

import com.ai.collection.common.service.BaseAIService;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.service.AiServices;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;

/**
 * 语音转文字服务
 */
@Service
public class SpeechToTextService extends BaseAIService {

    private static final Logger logger = LoggerFactory.getLogger(SpeechToTextService.class);

    private final AudioTranscriber audioTranscriber;

    public SpeechToTextService(ChatLanguageModel chatLanguageModel,
                             EmbeddingModel embeddingModel,
                             ApplicationEventPublisher eventPublisher,
                             CircuitBreaker chatCircuitBreaker,
                             CircuitBreaker embeddingCircuitBreaker) {
        super(chatLanguageModel, embeddingModel, eventPublisher, chatCircuitBreaker, embeddingCircuitBreaker);
        
        this.audioTranscriber = AiServices.builder(AudioTranscriber.class)
                .chatLanguageModel(chatLanguageModel)
                .build();
    }

    /**
     * 将语音文件转换为文字
     */
    public TranscriptionResult transcribeAudio(String audioFilePath) {
        return executeWithChatCircuitBreaker("speech-to-text", () -> {
            try {
                // 验证文件存在
                Path filePath = Paths.get(audioFilePath);
                if (!Files.exists(filePath)) {
                    throw new RuntimeException("音频文件不存在: " + audioFilePath);
                }

                // 验证文件格式
                String fileName = filePath.getFileName().toString();
                String fileExtension = getFileExtension(fileName);
                if (!isValidAudioFormat(fileExtension)) {
                    throw new RuntimeException("不支持的音频格式: " + fileExtension);
                }

                // 获取文件信息
                long fileSize = Files.size(filePath);
                
                logger.info("Transcribing audio file: {} (size: {} bytes)", fileName, fileSize);

                // 检查文件大小限制（100MB）
                if (fileSize > 100 * 1024 * 1024) {
                    throw new RuntimeException("音频文件过大，超过100MB限制");
                }

                // 模拟语音识别过程（实际实现需要集成真实的语音识别服务）
                TranscriptionDetails details = performTranscription(fileName, fileSize);
                
                return TranscriptionResult.success(details.transcript, fileSize, details.confidence, details.language);

            } catch (IOException e) {
                logger.error("Failed to read audio file: {}", audioFilePath, e);
                return TranscriptionResult.failed("读取音频文件失败: " + e.getMessage());
            } catch (Exception e) {
                logger.error("Speech to text conversion failed: {}", audioFilePath, e);
                return TranscriptionResult.failed("语音转文字失败: " + e.getMessage());
            }
        });
    }

    /**
     * 批量转换语音文件
     */
    public BatchTranscriptionResult transcribeBatch(String[] audioFilePaths) {
        BatchTranscriptionResult batchResult = new BatchTranscriptionResult();
        
        for (String filePath : audioFilePaths) {
            try {
                TranscriptionResult result = transcribeAudio(filePath);
                batchResult.addResult(filePath, result);
            } catch (Exception e) {
                logger.error("Failed to transcribe audio file: {}", filePath, e);
                batchResult.addError(filePath, e.getMessage());
            }
        }
        
        return batchResult;
    }

    /**
     * 实时语音转文字（流式处理）
     */
    public String transcribeRealtime(byte[] audioChunk, String sessionId) {
        try {
            // 模拟实时转录
            logger.debug("Processing realtime audio chunk for session: {} (size: {} bytes)", 
                        sessionId, audioChunk.length);
            
            // 实际实现需要集成流式语音识别服务
            return simulateRealtimeTranscription(audioChunk, sessionId);
        } catch (Exception e) {
            logger.error("Realtime transcription failed for session: {}", sessionId, e);
            return "";
        }
    }

    /**
     * 执行转录处理
     */
    private TranscriptionDetails performTranscription(String fileName, long fileSize) {
        // 根据文件名和大小生成模拟的转录内容
        String transcript;
        double confidence;
        String language = "zh-CN";

        if (fileName.contains("call_")) {
            transcript = generateMockCallTranscript();
            confidence = calculateConfidenceScore(fileSize, true);
        } else {
            transcript = "这是一段模拟的语音转文字内容。客户表示理解当前的逾期情况，愿意配合解决问题。";
            confidence = calculateConfidenceScore(fileSize, false);
        }

        return new TranscriptionDetails(transcript, confidence, language);
    }

    /**
     * 计算置信度分数
     */
    private double calculateConfidenceScore(long fileSize, boolean isCallRecording) {
        // 基础置信度
        double baseConfidence = isCallRecording ? 0.85 : 0.90;
        
        // 根据文件大小调整置信度
        if (fileSize < 1024) { // 小于1KB，质量可能较差
            baseConfidence -= 0.15;
        } else if (fileSize > 10 * 1024 * 1024) { // 大于10MB，质量较好
            baseConfidence += 0.05;
        }
        
        // 添加随机波动
        double randomFactor = (Math.random() - 0.5) * 0.1; // ±5%
        baseConfidence += randomFactor;
        
        // 确保在合理范围内
        return Math.max(0.5, Math.min(0.99, baseConfidence));
    }

    /**
     * 获取文件扩展名
     */
    private String getFileExtension(String fileName) {
        int lastDotIndex = fileName.lastIndexOf('.');
        if (lastDotIndex > 0 && lastDotIndex < fileName.length() - 1) {
            return fileName.substring(lastDotIndex + 1).toLowerCase();
        }
        return "";
    }

    /**
     * 验证音频格式
     */
    private boolean isValidAudioFormat(String extension) {
        return extension.matches("(?i)(wav|mp3|m4a|flac|aac|ogg)");
    }

    /**
     * 模拟语音转文字（用于测试）
     */
    private String simulateTranscription(String fileName) {
        // 根据文件名生成模拟的转录内容
        if (fileName.contains("call_")) {
            return generateMockCallTranscript();
        } else {
            return "这是一段模拟的语音转文字内容。客户表示理解当前的逾期情况，愿意配合解决问题。";
        }
    }

    /**
     * 生成模拟通话转录
     */
    private String generateMockCallTranscript() {
        return """
            催收员：您好，我是XX公司的客服，关于您的逾期账款，我们需要和您沟通一下。
            
            客户：我知道逾期了，最近确实资金比较紧张。
            
            催收员：我理解您的困难，我们可以为您提供一些解决方案，比如分期还款。
            
            客户：分期的话具体怎么安排？我需要了解一下详细情况。
            
            催收员：根据您的情况，我们可以提供3到6个月的分期方案，您看哪种比较合适？
            
            客户：让我考虑一下，明天给您回复可以吗？
            
            催收员：好的，请您在明天下午5点前联系我们，我们会为您保留这个优惠方案。
            
            客户：好的，谢谢您的理解。
            """;
    }

    /**
     * 模拟实时转录
     */
    private String simulateRealtimeTranscription(byte[] audioChunk, String sessionId) {
        // 模拟实时转录结果
        String[] phrases = {
            "您好", "我是", "客服", "关于", "逾期", "账款", "需要", "沟通",
            "理解", "困难", "分期", "还款", "方案", "考虑", "明天", "回复"
        };
        
        int index = Math.abs(sessionId.hashCode() + audioChunk.length) % phrases.length;
        return phrases[index];
    }

    @Override
    protected String getServiceName() {
        return "speech-to-text-service";
    }

    /**
     * 音频转录器接口
     */
    interface AudioTranscriber {
        
        @dev.langchain4j.service.SystemMessage("""
            你是一个专业的语音转文字助手。请将音频内容准确转换为文字。
            
            要求：
            1. 准确识别语音内容
            2. 正确标点符号
            3. 区分不同说话人
            4. 保持语言的自然性
            5. 标注不清楚的部分为[不清楚]
            
            请返回准确的转录文本。
            """)
        String transcribe(@dev.langchain4j.service.UserMessage String audioDescription);
    }

    /**
     * 转录详情内部类
     */
    private static class TranscriptionDetails {
        final String transcript;
        final double confidence;
        final String language;

        TranscriptionDetails(String transcript, double confidence, String language) {
            this.transcript = transcript;
            this.confidence = confidence;
            this.language = language;
        }
    }

    /**
     * 转录结果
     */
    public static class TranscriptionResult {
        private boolean success;
        private String transcript;
        private String errorMessage;
        private long audioFileSize;
        private LocalDateTime transcribedAt;
        private double confidence;
        private String language;
        private int wordCount;
        private long processingTimeMs;

        private TranscriptionResult(boolean success) {
            this.success = success;
            this.transcribedAt = LocalDateTime.now();
        }

        public static TranscriptionResult success(String transcript, long fileSize) {
            TranscriptionResult result = new TranscriptionResult(true);
            result.transcript = transcript;
            result.audioFileSize = fileSize;
            result.confidence = 0.95; // 模拟置信度
            result.language = "zh-CN";
            result.wordCount = transcript != null ? transcript.length() : 0;
            result.processingTimeMs = System.currentTimeMillis() % 1000 + 500; // 模拟处理时间
            return result;
        }

        public static TranscriptionResult success(String transcript, long fileSize, double confidence, String language) {
            TranscriptionResult result = new TranscriptionResult(true);
            result.transcript = transcript;
            result.audioFileSize = fileSize;
            result.confidence = confidence;
            result.language = language;
            result.wordCount = transcript != null ? transcript.length() : 0;
            result.processingTimeMs = System.currentTimeMillis() % 1000 + 500; // 模拟处理时间
            return result;
        }

        public static TranscriptionResult failed(String errorMessage) {
            TranscriptionResult result = new TranscriptionResult(false);
            result.errorMessage = errorMessage;
            return result;
        }

        // Getters
        public boolean isSuccess() { return success; }
        public String getTranscript() { return transcript; }
        public String getErrorMessage() { return errorMessage; }
        public long getAudioFileSize() { return audioFileSize; }
        public LocalDateTime getTranscribedAt() { return transcribedAt; }
        public double getConfidence() { return confidence; }
        public String getLanguage() { return language; }
        public int getWordCount() { return wordCount; }
        public long getProcessingTimeMs() { return processingTimeMs; }
    }

    /**
     * 批量转录结果
     */
    public static class BatchTranscriptionResult {
        private final java.util.Map<String, TranscriptionResult> results = new java.util.HashMap<>();
        private final java.util.Map<String, String> errors = new java.util.HashMap<>();

        public void addResult(String filePath, TranscriptionResult result) {
            results.put(filePath, result);
        }

        public void addError(String filePath, String error) {
            errors.put(filePath, error);
        }

        public java.util.Map<String, TranscriptionResult> getResults() { return results; }
        public java.util.Map<String, String> getErrors() { return errors; }
        public int getSuccessCount() { return results.size(); }
        public int getErrorCount() { return errors.size(); }
    }
}