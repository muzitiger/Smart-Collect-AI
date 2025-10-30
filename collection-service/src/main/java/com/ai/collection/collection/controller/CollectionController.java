package com.ai.collection.collection.controller;

import com.ai.collection.collection.dto.*;
import com.ai.collection.collection.dto.NotificationStatusResponse;
import com.ai.collection.collection.service.CollectionTaskGenerationService;
import com.ai.collection.collection.service.OverdueDetectionService;
import com.ai.collection.collection.service.SalesCollaborationService;
import com.ai.collection.collection.service.AutomatedNotificationService;
import com.ai.collection.collection.repository.CollectionTaskRepository;
import com.ai.collection.collection.repository.OverdueAccountRepository;
import com.ai.collection.common.entity.CollectionTask;
import com.ai.collection.common.entity.OverdueAccount;
import com.ai.collection.common.enums.CollectionStage;
import com.ai.collection.common.enums.CollectionStatus;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 催收控制器
 * 提供催收任务管理和逾期账户查询的REST API
 */
@RestController
@RequestMapping("/api/collection")
@Tag(name = "催收管理", description = "催收任务和逾期账户管理API")
public class CollectionController {

    private static final Logger logger = LoggerFactory.getLogger(CollectionController.class);

    @Autowired
    private OverdueDetectionService overdueDetectionService;

    @Autowired
    private CollectionTaskGenerationService taskGenerationService;

    @Autowired
    private CollectionTaskRepository collectionTaskRepository;

    @Autowired
    private OverdueAccountRepository overdueAccountRepository;

    @Autowired
    private SalesCollaborationService salesCollaborationService;
    
    @Autowired
    private AutomatedNotificationService automatedNotificationService;

    /**
     * 获取逾期账户列表
     */
    @GetMapping("/overdue-accounts")
    @Operation(summary = "获取逾期账户列表", description = "根据条件查询逾期账户")
    public ResponseEntity<List<OverdueAccountResponse>> getOverdueAccounts(
            @Parameter(description = "客户ID") @RequestParam(required = false) Long customerId,
            @Parameter(description = "最小逾期天数") @RequestParam(required = false) Integer minOverdueDays,
            @Parameter(description = "最大逾期天数") @RequestParam(required = false) Integer maxOverdueDays,
            @Parameter(description = "页码") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "页大小") @RequestParam(defaultValue = "20") int size) {

        logger.info("查询逾期账户: 客户ID={}, 逾期天数范围={}-{}", customerId, minOverdueDays, maxOverdueDays);

        List<OverdueAccount> overdueAccounts;

        if (customerId != null) {
            overdueAccounts = overdueAccountRepository.findActiveByCustomerId(customerId);
        } else if (minOverdueDays != null && maxOverdueDays != null) {
            overdueAccounts = overdueAccountRepository.findByOverdueDaysRangeAndMinAmount(
                    minOverdueDays, maxOverdueDays, java.math.BigDecimal.ZERO);
        } else {
            Pageable pageable = PageRequest.of(page, size);
            overdueAccounts = overdueAccountRepository.findAll(pageable).getContent();
        }

        List<OverdueAccountResponse> responses = overdueAccounts.stream()
                .map(this::convertToOverdueAccountResponse)
                .collect(java.util.stream.Collectors.toList());

        return ResponseEntity.ok(responses);
    }

    /**
     * 获取催收任务列表
     */
    @GetMapping("/tasks")
    @Operation(summary = "获取催收任务列表", description = "根据条件查询催收任务")
    public ResponseEntity<List<CollectionTaskResponse>> getCollectionTasks(
            @Parameter(description = "分配人") @RequestParam(required = false) String assignedTo,
            @Parameter(description = "催收阶段") @RequestParam(required = false) CollectionStage stage,
            @Parameter(description = "催收状态") @RequestParam(required = false) CollectionStatus status,
            @Parameter(description = "页码") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "页大小") @RequestParam(defaultValue = "20") int size) {

        logger.info("查询催收任务: 分配人={}, 阶段={}, 状态={}", assignedTo, stage, status);

        List<CollectionTask> tasks;

        if (assignedTo != null) {
            tasks = collectionTaskRepository.findByAssignedTo(assignedTo);
        } else if (stage != null) {
            tasks = collectionTaskRepository.findByStage(stage);
        } else {
            Pageable pageable = PageRequest.of(page, size);
            tasks = collectionTaskRepository.findAll(pageable).getContent();
        }

        List<CollectionTaskResponse> responses = tasks.stream()
                .map(this::convertToCollectionTaskResponse)
                .collect(java.util.stream.Collectors.toList());

        return ResponseEntity.ok(responses);
    }

    /**
     * 获取需要执行的催收任务
     */
    @GetMapping("/tasks/pending")
    @Operation(summary = "获取待执行任务", description = "获取需要立即执行的催收任务")
    public ResponseEntity<List<CollectionTaskResponse>> getPendingTasks() {
        logger.info("查询待执行催收任务");

        List<CollectionTask> pendingTasks = collectionTaskRepository.findTasksNeedingAction(LocalDateTime.now());
        List<CollectionTaskResponse> responses = pendingTasks.stream()
                .map(this::convertToCollectionTaskResponse)
                .collect(java.util.stream.Collectors.toList());

        return ResponseEntity.ok(responses);
    }

    /**
     * 获取今日任务
     */
    @GetMapping("/tasks/today")
    @Operation(summary = "获取今日任务", description = "获取今日需要处理的催收任务")
    public ResponseEntity<List<CollectionTaskResponse>> getTodaysTasks() {
        logger.info("查询今日催收任务");

        List<CollectionTask> todaysTasks = collectionTaskRepository.findTodaysTasks();
        List<CollectionTaskResponse> responses = todaysTasks.stream()
                .map(this::convertToCollectionTaskResponse)
                .collect(java.util.stream.Collectors.toList());

        return ResponseEntity.ok(responses);
    }

    /**
     * 手动触发逾期检测
     */
    @PostMapping("/detect-overdue")
    @Operation(summary = "手动逾期检测", description = "手动触发逾期账户检测和催收任务生成")
    public ResponseEntity<OverdueDetectionResultResponse> triggerOverdueDetection() {
        logger.info("手动触发逾期检测");

        try {
            overdueDetectionService.manualOverdueDetection();
            OverdueDetectionService.OverdueDetectionStats stats = overdueDetectionService.getOverdueDetectionStats();

            OverdueDetectionResultResponse response = new OverdueDetectionResultResponse(
                    true,
                    "逾期检测执行成功",
                    stats.getTotalOverdueAccounts(),
                    stats.getStage1Count(),
                    stats.getStage2Count(),
                    stats.getStage3Count(),
                    stats.getStage4Count(),
                    stats.getTotalOverdueAmount(),
                    stats.getLastDetectionTime()
            );

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("逾期检测执行失败", e);
            OverdueDetectionResultResponse response = new OverdueDetectionResultResponse(
                    false,
                    "逾期检测执行失败: " + e.getMessage(),
                    0, 0, 0, 0, 0,
                    java.math.BigDecimal.ZERO,
                    LocalDateTime.now()
            );
            return ResponseEntity.ok(response);
        }
    }

    /**
     * 暂停催收任务
     */
    @PostMapping("/tasks/{taskId}/pause")
    @Operation(summary = "暂停催收任务", description = "暂停指定的催收任务")
    public ResponseEntity<ApiResponse> pauseCollectionTask(
            @Parameter(description = "任务ID") @PathVariable Long taskId,
            @Valid @RequestBody PauseCollectionTaskRequest request) {

        logger.info("暂停催收任务: 任务ID={}, 原因={}", taskId, request.getReason());

        try {
            taskGenerationService.pauseCollectionTask(
                    taskId,
                    request.getReason(),
                    request.getPauseUntil(),
                    request.getOperatorId()
            );

            return ResponseEntity.ok(new ApiResponse(true, "催收任务已暂停"));
        } catch (Exception e) {
            logger.error("暂停催收任务失败: 任务ID={}", taskId, e);
            return ResponseEntity.ok(new ApiResponse(false, "暂停催收任务失败: " + e.getMessage()));
        }
    }

    /**
     * 恢复催收任务
     */
    @PostMapping("/tasks/{taskId}/resume")
    @Operation(summary = "恢复催收任务", description = "恢复已暂停的催收任务")
    public ResponseEntity<ApiResponse> resumeCollectionTask(
            @Parameter(description = "任务ID") @PathVariable Long taskId,
            @Valid @RequestBody ResumeCollectionTaskRequest request) {

        logger.info("恢复催收任务: 任务ID={}", taskId);

        try {
            taskGenerationService.resumeCollectionTask(taskId, request.getOperatorId());
            return ResponseEntity.ok(new ApiResponse(true, "催收任务已恢复"));
        } catch (Exception e) {
            logger.error("恢复催收任务失败: 任务ID={}", taskId, e);
            return ResponseEntity.ok(new ApiResponse(false, "恢复催收任务失败: " + e.getMessage()));
        }
    }

    /**
     * 完成催收任务
     */
    @PostMapping("/tasks/{taskId}/complete")
    @Operation(summary = "完成催收任务", description = "标记催收任务为已完成")
    public ResponseEntity<ApiResponse> completeCollectionTask(
            @Parameter(description = "任务ID") @PathVariable Long taskId,
            @Valid @RequestBody CompleteCollectionTaskRequest request) {

        logger.info("完成催收任务: 任务ID={}, 结果={}", taskId, request.getResult());

        try {
            taskGenerationService.completeCollectionTask(
                    taskId,
                    request.getResult(),
                    request.getOperatorId()
            );

            return ResponseEntity.ok(new ApiResponse(true, "催收任务已完成"));
        } catch (Exception e) {
            logger.error("完成催收任务失败: 任务ID={}", taskId, e);
            return ResponseEntity.ok(new ApiResponse(false, "完成催收任务失败: " + e.getMessage()));
        }
    }

    /**
     * 获取催收统计信息
     */
    @GetMapping("/statistics")
    @Operation(summary = "获取催收统计", description = "获取催收任务和逾期账户的统计信息")
    public ResponseEntity<CollectionStatisticsResponse> getCollectionStatistics() {
        logger.info("查询催收统计信息");

        // 获取逾期检测统计
        OverdueDetectionService.OverdueDetectionStats overdueStats = 
                overdueDetectionService.getOverdueDetectionStats();

        // 获取任务统计
        List<Object[]> tasksByStage = collectionTaskRepository.countTasksByStage();
        List<Object[]> tasksByStatus = collectionTaskRepository.countTasksByStatus();

        CollectionStatisticsResponse response = new CollectionStatisticsResponse(
                overdueStats.getTotalOverdueAccounts(),
                overdueStats.getTotalOverdueAmount(),
                overdueStats.getStage1Count(),
                overdueStats.getStage2Count(),
                overdueStats.getStage3Count(),
                overdueStats.getStage4Count(),
                tasksByStage,
                tasksByStatus,
                LocalDateTime.now()
        );

        return ResponseEntity.ok(response);
    }

    // ==================== 销售协同催收功能 ====================

    /**
     * 生成每日销售跟进清单
     */
    @GetMapping("/sales-collaboration/daily-followup")
    @Operation(summary = "生成每日销售跟进清单", description = "为所有销售代表生成当日的催收跟进清单")
    public ResponseEntity<List<DailyFollowUpListResponse>> generateDailyFollowUpList(
            @Parameter(description = "跟进日期") @RequestParam(required = false) 
            @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate date) {

        if (date == null) {
            date = LocalDate.now();
        }

        logger.info("生成每日销售跟进清单: {}", date);

        List<DailyFollowUpListResponse> followUpLists = salesCollaborationService.generateDailyFollowUpList(date);
        return ResponseEntity.ok(followUpLists);
    }

    /**
     * 获取指定销售代表的跟进清单
     */
    @GetMapping("/sales-collaboration/followup/{salesRepId}")
    @Operation(summary = "获取销售代表跟进清单", description = "获取指定销售代表的催收跟进清单")
    public ResponseEntity<DailyFollowUpListResponse> getSalesRepFollowUpList(
            @Parameter(description = "销售代表ID") @PathVariable String salesRepId,
            @Parameter(description = "跟进日期") @RequestParam(required = false) 
            @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate date) {

        if (date == null) {
            date = LocalDate.now();
        }

        logger.info("获取销售代表跟进清单: 销售代表={}, 日期={}", salesRepId, date);

        DailyFollowUpListResponse followUpList = salesCollaborationService.getFollowUpListBySalesRep(salesRepId, date);
        return ResponseEntity.ok(followUpList);
    }

    /**
     * 提交销售跟进反馈
     */
    @PostMapping("/sales-collaboration/followup")
    @Operation(summary = "提交销售跟进反馈", description = "销售代表提交催收跟进结果")
    public ResponseEntity<ApiResponse> submitSalesFollowUp(
            @Valid @RequestBody SalesFollowUpRequest request) {

        logger.info("提交销售跟进反馈: 任务ID={}, 销售代表={}", 
                   request.getTaskId(), request.getSalesRepId());

        try {
            salesCollaborationService.processSalesFollowUp(request);
            return ResponseEntity.ok(new ApiResponse(true, "销售跟进反馈提交成功"));
        } catch (Exception e) {
            logger.error("提交销售跟进反馈失败: 任务ID={}", request.getTaskId(), e);
            return ResponseEntity.ok(new ApiResponse(false, "提交销售跟进反馈失败: " + e.getMessage()));
        }
    }

    /**
     * 手动触发超时跟进检查
     */
    @PostMapping("/sales-collaboration/check-overdue-followups")
    @Operation(summary = "检查超时跟进", description = "手动触发超时未跟进任务的检查和提醒")
    public ResponseEntity<ApiResponse> checkOverdueFollowUps() {
        logger.info("手动触发超时跟进检查");

        try {
            salesCollaborationService.checkOverdueFollowUps();
            return ResponseEntity.ok(new ApiResponse(true, "超时跟进检查执行成功"));
        } catch (Exception e) {
            logger.error("超时跟进检查执行失败", e);
            return ResponseEntity.ok(new ApiResponse(false, "超时跟进检查执行失败: " + e.getMessage()));
        }
    }

    // ==================== 自动化通知功能 ====================

    /**
     * 手动触发自动化通知
     */
    @PostMapping("/notifications/trigger-automated")
    @Operation(summary = "触发自动化通知", description = "手动触发16-30天逾期客户的自动化短信和邮件通知")
    public ResponseEntity<ApiResponse> triggerAutomatedNotifications() {
        logger.info("手动触发自动化通知");

        try {
            // 获取16-30天逾期账户
            List<OverdueAccount> overdueAccounts = overdueAccountRepository
                .findByOverdueDaysRangeAndMinAmount(16, 30, new java.math.BigDecimal("5000"));
            
            automatedNotificationService.createAutomatedNotifications(overdueAccounts);
            
            return ResponseEntity.ok(new ApiResponse(true, 
                String.format("自动化通知触发成功，处理了%d个逾期账户", overdueAccounts.size())));
        } catch (Exception e) {
            logger.error("触发自动化通知失败", e);
            return ResponseEntity.ok(new ApiResponse(false, "触发自动化通知失败: " + e.getMessage()));
        }
    }

    /**
     * 获取客户通知状态
     */
    @GetMapping("/notifications/status/{customerId}")
    @Operation(summary = "获取客户通知状态", description = "获取指定客户的通知发送状态和历史记录")
    public ResponseEntity<List<NotificationStatusResponse>> getCustomerNotificationStatus(
            @Parameter(description = "客户ID") @PathVariable Long customerId) {
        
        logger.info("查询客户通知状态: 客户ID={}", customerId);
        
        List<NotificationStatusResponse> status = automatedNotificationService.getNotificationStatus(customerId);
        return ResponseEntity.ok(status);
    }

    /**
     * 转换逾期账户实体为响应对象
     */
    private OverdueAccountResponse convertToOverdueAccountResponse(OverdueAccount account) {
        return new OverdueAccountResponse(
                account.getId(),
                account.getCustomer().getId(),
                account.getCustomer().getCustomerCode(),
                account.getCustomer().getCustomerName(),
                account.getOrderNumber(),
                account.getOrderAmount(),
                account.getPaidAmount(),
                account.getOverdueAmount(),
                account.getEffectiveOverdueAmount(),
                account.getDueDate(),
                account.getOverdueDays(),
                account.getQualityDepositAmount(),
                account.getQualityDepositDueDate(),
                account.getIsActive(),
                account.getCreatedAt(),
                account.getUpdatedAt()
        );
    }

    /**
     * 转换催收任务实体为响应对象
     */
    private CollectionTaskResponse convertToCollectionTaskResponse(CollectionTask task) {
        return new CollectionTaskResponse(
                task.getId(),
                task.getCustomer().getId(),
                task.getCustomer().getCustomerCode(),
                task.getCustomer().getCustomerName(),
                task.getOverdueAccount().getId(),
                task.getOverdueAccount().getOrderNumber(),
                task.getOverdueAmount(),
                task.getOverdueDays(),
                task.getStage(),
                task.getStatus(),
                task.getNextActionDate(),
                task.getAssignedTo(),
                task.getPriority(),
                task.getDescription(),
                task.getNotes(),
                task.getPauseReason(),
                task.getPauseUntil(),
                task.getIsActive(),
                task.getCreatedAt(),
                task.getUpdatedAt()
        );
    }
}