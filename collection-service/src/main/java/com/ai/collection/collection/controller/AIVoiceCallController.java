package com.ai.collection.collection.controller;

import com.ai.collection.collection.dto.*;
import com.ai.collection.collection.service.AIVoiceCallService;
import com.ai.collection.collection.service.AIInstallmentRecommendationService;
import com.ai.collection.collection.repository.CollectionTaskRepository;
import com.ai.collection.common.entity.CollectionTask;
import com.ai.collection.common.entity.Customer;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.concurrent.CompletableFuture;

/**
 * AI语音外呼控制器
 */
@RestController
@RequestMapping("/api/ai/voice-calls")
public class AIVoiceCallController {

    private static final Logger logger = LoggerFactory.getLogger(AIVoiceCallController.class);

    private final AIVoiceCallService voiceCallService;
    private final AIInstallmentRecommendationService installmentService;
    private final CollectionTaskRepository collectionTaskRepository;

    public AIVoiceCallController(AIVoiceCallService voiceCallService,
                               AIInstallmentRecommendationService installmentService,
                               CollectionTaskRepository collectionTaskRepository) {
        this.voiceCallService = voiceCallService;
        this.installmentService = installmentService;
        this.collectionTaskRepository = collectionTaskRepository;
    }

    /**
     * 发起AI语音外呼
     */
    @PostMapping("/initiate")
    public ResponseEntity<VoiceCallResponse> initiateVoiceCall(@Valid @RequestBody VoiceCallRequest request) {
        try {
            // 查找催收任务
            CollectionTask task = collectionTaskRepository.findById(request.getCollectionTaskId())
                    .orElse(null);
            
            if (task == null) {
                return ResponseEntity.badRequest()
                        .body(VoiceCallResponse.failed("催收任务不存在"));
            }

            // 异步发起语音外呼
            CompletableFuture<AIVoiceCallService.VoiceCallResult> future = 
                    voiceCallService.initiateVoiceCall(task);

            // 立即返回响应，实际通话在后台进行
            VoiceCallResponse response = VoiceCallResponse.success(
                    System.currentTimeMillis(), 
                    "语音外呼已发起，正在处理中"
            );

            // 异步处理通话结果
            future.thenAccept(result -> {
                logger.info("Voice call completed for task {}: {}", 
                           request.getCollectionTaskId(), result.isSuccess());
                // 这里可以发送通知或更新数据库
            });

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            logger.error("Failed to initiate voice call", e);
            return ResponseEntity.internalServerError()
                    .body(VoiceCallResponse.failed("语音外呼发起失败: " + e.getMessage()));
        }
    }

    /**
     * 获取语音外呼结果
     */
    @GetMapping("/{callId}/result")
    public ResponseEntity<VoiceCallResponse> getCallResult(@PathVariable Long callId) {
        try {
            // 这里应该从数据库或缓存中获取通话结果
            // 目前返回模拟数据
            VoiceCallResponse response = new VoiceCallResponse(true, "通话已完成");
            response.setCallId(callId);
            response.setStatus("COMPLETED");
            response.setDurationSeconds(120);
            response.setSentiment("配合");
            response.setCooperation("一般配合");
            response.setSummary("客户表示理解逾期情况，愿意协商分期还款方案");
            response.setNextAction("跟进分期方案确认");

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            logger.error("Failed to get call result for callId: {}", callId, e);
            return ResponseEntity.internalServerError()
                    .body(VoiceCallResponse.failed("获取通话结果失败"));
        }
    }

    /**
     * 获取通话录音转录
     */
    @GetMapping("/{callId}/transcript")
    public ResponseEntity<ApiResponse<String>> getCallTranscript(@PathVariable Long callId) {
        try {
            // 这里应该从数据库中获取通话转录
            // 目前返回模拟数据
            String transcript = """
                [通话开始时间: 2024-01-15 14:30:00]
                
                催收员：您好，我是XX公司的客服，请问是张先生吗？
                客户：是的，我是。
                催收员：关于您的逾期账款，我们需要和您沟通一下...
                
                [通话结束时间: 2024-01-15 14:32:30]
                [通话时长: 150秒]
                """;

            return ResponseEntity.ok(ApiResponse.success(transcript));

        } catch (Exception e) {
            logger.error("Failed to get call transcript for callId: {}", callId, e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("获取通话转录失败"));
        }
    }

    /**
     * 重新发起语音外呼
     */
    @PostMapping("/{callId}/retry")
    public ResponseEntity<VoiceCallResponse> retryVoiceCall(@PathVariable Long callId) {
        try {
            // 这里应该根据callId找到原始的催收任务，然后重新发起外呼
            // 目前返回模拟响应
            
            VoiceCallResponse response = VoiceCallResponse.success(
                System.currentTimeMillis(), 
                "语音外呼重试已发起"
            );
            response.setStatus("RETRY_INITIATED");

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            logger.error("Failed to retry voice call for callId: {}", callId, e);
            return ResponseEntity.internalServerError()
                    .body(VoiceCallResponse.failed("重试语音外呼失败"));
        }
    }

    /**
     * 推荐分期方案
     */
    @PostMapping("/installment-plans/recommend")
    public ResponseEntity<InstallmentPlanResponse> recommendInstallmentPlan(
            @Valid @RequestBody InstallmentPlanRequest request) {
        try {
            // 这里应该从数据库获取客户信息
            // 目前使用模拟数据
            String creditLevel = "B"; // 应该从客户信息中获取
            String paymentHistory = "良好";
            String customerType = "REGULAR_CUSTOMER";

            String planDetails;
            if (request.isUrgent()) {
                planDetails = installmentService.recommendUrgentPlan(
                        request.getOverdueAmount(),
                        request.getOverdueDays() != null ? request.getOverdueDays() : 30,
                        request.getFinancialSituation() != null ? request.getFinancialSituation() : "一般"
                );
            } else if (request.getPreferredTerms() != null || request.getConstraints() != null) {
                String customerProfile = String.format("信用等级: %s, 客户类型: %s", creditLevel, customerType);
                planDetails = installmentService.recommendPersonalizedPlan(
                        customerProfile,
                        request.getPreferredTerms() != null ? request.getPreferredTerms() : "",
                        request.getConstraints() != null ? request.getConstraints() : ""
                );
            } else {
                planDetails = installmentService.recommendInstallmentPlan(
                        creditLevel,
                        request.getOverdueAmount(),
                        paymentHistory,
                        customerType
                );
            }

            InstallmentPlanResponse response = InstallmentPlanResponse.success(planDetails);
            response.setRiskAssessment("中等风险，建议加强跟进");

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            logger.error("Failed to recommend installment plan", e);
            return ResponseEntity.internalServerError()
                    .body(InstallmentPlanResponse.failed("分期方案推荐失败: " + e.getMessage()));
        }
    }

    /**
     * 获取AI服务状态
     */
    @GetMapping("/status")
    public ResponseEntity<ApiResponse<String>> getAIServiceStatus() {
        try {
            // 这里可以检查AI服务的健康状态
            return ResponseEntity.ok(ApiResponse.success("AI语音外呼服务运行正常"));
        } catch (Exception e) {
            logger.error("Failed to get AI service status", e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("获取AI服务状态失败"));
        }
    }
}