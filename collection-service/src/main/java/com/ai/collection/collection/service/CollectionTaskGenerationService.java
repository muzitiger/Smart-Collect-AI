package com.ai.collection.collection.service;

import com.ai.collection.collection.repository.CollectionTaskRepository;
import com.ai.collection.common.entity.CollectionActivity;
import com.ai.collection.common.entity.CollectionTask;
import com.ai.collection.common.entity.Customer;
import com.ai.collection.common.entity.OverdueAccount;
import com.ai.collection.common.enums.CollectionActivityType;
import com.ai.collection.common.enums.CollectionStage;
import com.ai.collection.common.enums.CollectionStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * 催收任务生成服务
 * 负责根据逾期账户生成相应的催收任务
 */
@Service
@Transactional
public class CollectionTaskGenerationService {

    private static final Logger logger = LoggerFactory.getLogger(CollectionTaskGenerationService.class);

    @Autowired
    private CollectionTaskRepository collectionTaskRepository;

    @Autowired
    private CollectionStageEvaluationService stageEvaluationService;

    @Autowired
    private CollectionTaskAssignmentService assignmentService;

    /**
     * 为逾期账户生成催收任务（如果需要）
     */
    public CollectionTask generateCollectionTaskIfNeeded(OverdueAccount overdueAccount) {
        logger.info("检查是否需要为逾期账户生成催收任务: 客户ID={}, 订单号={}", 
                   overdueAccount.getCustomer().getId(), overdueAccount.getOrderNumber());

        // 1. 检查是否已存在活跃的催收任务
        Optional<CollectionTask> existingTask = collectionTaskRepository
                .findActiveByOverdueAccountId(overdueAccount.getId());
        
        if (existingTask.isPresent()) {
            logger.info("逾期账户已存在活跃催收任务: 任务ID={}", existingTask.get().getId());
            return updateExistingTask(existingTask.get(), overdueAccount);
        }

        // 2. 检查客户是否在白名单中（白名单客户豁免催收）
        Customer customer = overdueAccount.getCustomer();
        if (customer.isWhitelisted()) {
            logger.info("客户在白名单中，跳过催收任务生成: 客户ID={}", customer.getId());
            return null;
        }

        // 3. 检查是否满足催收条件
        if (!overdueAccount.needsCollection()) {
            logger.info("逾期账户不满足催收条件: 逾期天数={}, 有效逾期金额={}", 
                       overdueAccount.getOverdueDays(), overdueAccount.getEffectiveOverdueAmount());
            return null;
        }

        // 4. 确定催收阶段
        CollectionStage stage = stageEvaluationService.determineCollectionStage(overdueAccount);
        
        // 5. 分配催收人员
        String assignedTo = assignmentService.assignCollectionTask(overdueAccount, stage);

        // 6. 创建催收任务
        CollectionTask collectionTask = new CollectionTask(customer, overdueAccount, stage, assignedTo);
        collectionTask.setDescription(generateTaskDescription(overdueAccount, stage));
        collectionTask.setCreatedBy("SYSTEM");

        // 7. 保存催收任务
        collectionTask = collectionTaskRepository.save(collectionTask);

        // 8. 记录任务创建活动
        recordTaskCreationActivity(collectionTask);

        logger.info("成功创建催收任务: 任务ID={}, 阶段={}, 分配给={}", 
                   collectionTask.getId(), stage, assignedTo);

        return collectionTask;
    }

    /**
     * 更新现有催收任务
     */
    private CollectionTask updateExistingTask(CollectionTask existingTask, OverdueAccount overdueAccount) {
        logger.info("更新现有催收任务: 任务ID={}", existingTask.getId());

        // 更新逾期金额和天数
        existingTask.setOverdueAmount(overdueAccount.getEffectiveOverdueAmount());
        existingTask.setOverdueDays(overdueAccount.getOverdueDays());

        // 检查是否需要升级催收阶段
        CollectionStage currentStage = existingTask.getStage();
        CollectionStage recommendedStage = stageEvaluationService.determineCollectionStage(overdueAccount);

        if (shouldEscalateStage(currentStage, recommendedStage, existingTask)) {
            escalateTask(existingTask, recommendedStage);
        }

        // 重新计算优先级和下次行动时间
        existingTask.calculatePriority();
        existingTask.calculateNextActionDate();
        existingTask.setUpdatedBy("SYSTEM");

        return collectionTaskRepository.save(existingTask);
    }

    /**
     * 判断是否应该升级催收阶段
     */
    private boolean shouldEscalateStage(CollectionStage currentStage, CollectionStage recommendedStage, 
                                      CollectionTask task) {
        // 如果推荐阶段比当前阶段更高级
        if (recommendedStage.ordinal() > currentStage.ordinal()) {
            return true;
        }

        // 如果任务在当前阶段停留时间过长
        LocalDateTime taskCreatedAt = task.getCreatedAt();
        if (taskCreatedAt == null) {
            return false; // 如果创建时间为空，不升级
        }
        LocalDateTime now = LocalDateTime.now();
        long hoursInCurrentStage = java.time.Duration.between(taskCreatedAt, now).toHours();

        switch (currentStage) {
            case SALES_FOLLOW_UP:
                return hoursInCurrentStage > 72; // 3天后升级
            case AUTOMATED_NOTIFICATION:
                return hoursInCurrentStage > 168; // 7天后升级
            case AI_VOICE_CALL:
                return hoursInCurrentStage > 336; // 14天后升级
            default:
                return false;
        }
    }

    /**
     * 升级催收任务
     */
    private void escalateTask(CollectionTask task, CollectionStage newStage) {
        logger.info("升级催收任务: 任务ID={}, 从 {} 升级到 {}", 
                   task.getId(), task.getStage(), newStage);

        CollectionStage oldStage = task.getStage();
        task.setStage(newStage);

        // 重新分配催收人员
        String newAssignedTo = assignmentService.assignCollectionTask(task.getOverdueAccount(), newStage);
        task.setAssignedTo(newAssignedTo);

        // 记录升级活动
        CollectionActivity escalationActivity = new CollectionActivity(
                task,
                CollectionActivityType.TASK_ESCALATED,
                "SYSTEM",
                String.format("任务从 %s 升级到 %s", oldStage.getStageName(), newStage.getStageName())
        );
        task.addActivity(escalationActivity);
    }

    /**
     * 生成任务描述
     */
    private String generateTaskDescription(OverdueAccount overdueAccount, CollectionStage stage) {
        Customer customer = overdueAccount.getCustomer();
        
        return String.format("客户 %s (编码: %s) 订单 %s 逾期 %d 天，逾期金额 %.2f 元，进入 %s 阶段",
                customer.getCustomerName(),
                customer.getCustomerCode(),
                overdueAccount.getOrderNumber(),
                overdueAccount.getOverdueDays(),
                overdueAccount.getEffectiveOverdueAmount(),
                stage.getStageName());
    }

    /**
     * 记录任务创建活动
     */
    private void recordTaskCreationActivity(CollectionTask task) {
        CollectionActivity activity = new CollectionActivity(
                task,
                CollectionActivityType.TASK_CREATED,
                "SYSTEM",
                "系统自动创建催收任务"
        );
        activity.setResult("SUCCESS");
        activity.setCreatedBy("SYSTEM");
        
        task.addActivity(activity);
    }

    /**
     * 批量生成催收任务
     */
    public void batchGenerateCollectionTasks(java.util.List<OverdueAccount> overdueAccounts) {
        logger.info("开始批量生成催收任务，账户数量: {}", overdueAccounts.size());

        int successCount = 0;
        int skipCount = 0;
        int errorCount = 0;

        for (OverdueAccount account : overdueAccounts) {
            try {
                CollectionTask task = generateCollectionTaskIfNeeded(account);
                if (task != null) {
                    successCount++;
                } else {
                    skipCount++;
                }
            } catch (Exception e) {
                errorCount++;
                logger.error("批量生成催收任务失败: 客户ID={}, 订单号={}", 
                           account.getCustomer().getId(), account.getOrderNumber(), e);
            }
        }

        logger.info("批量生成催收任务完成: 成功={}, 跳过={}, 失败={}", 
                   successCount, skipCount, errorCount);
    }

    /**
     * 暂停催收任务
     */
    public void pauseCollectionTask(Long taskId, String reason, LocalDateTime pauseUntil, String operatorId) {
        Optional<CollectionTask> taskOpt = collectionTaskRepository.findById(taskId);
        if (taskOpt.isEmpty()) {
            throw new IllegalArgumentException("催收任务不存在: " + taskId);
        }

        CollectionTask task = taskOpt.get();
        if (!task.getStatus().canPause()) {
            throw new IllegalStateException("当前状态不允许暂停: " + task.getStatus());
        }

        task.pause(reason, pauseUntil);
        task.setUpdatedBy(operatorId);

        // 记录暂停活动
        CollectionActivity pauseActivity = new CollectionActivity(
                task,
                CollectionActivityType.TASK_PAUSED,
                operatorId,
                "暂停催收任务: " + reason
        );
        pauseActivity.setResult("SUCCESS");
        task.addActivity(pauseActivity);

        collectionTaskRepository.save(task);
        logger.info("催收任务已暂停: 任务ID={}, 原因={}, 暂停至={}", taskId, reason, pauseUntil);
    }

    /**
     * 恢复催收任务
     */
    public void resumeCollectionTask(Long taskId, String operatorId) {
        Optional<CollectionTask> taskOpt = collectionTaskRepository.findById(taskId);
        if (taskOpt.isEmpty()) {
            throw new IllegalArgumentException("催收任务不存在: " + taskId);
        }

        CollectionTask task = taskOpt.get();
        if (!task.getStatus().canResume()) {
            throw new IllegalStateException("当前状态不允许恢复: " + task.getStatus());
        }

        task.resume();
        task.setUpdatedBy(operatorId);

        // 记录恢复活动
        CollectionActivity resumeActivity = new CollectionActivity(
                task,
                CollectionActivityType.TASK_RESUMED,
                operatorId,
                "恢复催收任务"
        );
        resumeActivity.setResult("SUCCESS");
        task.addActivity(resumeActivity);

        collectionTaskRepository.save(task);
        logger.info("催收任务已恢复: 任务ID={}", taskId);
    }

    /**
     * 完成催收任务
     */
    public void completeCollectionTask(Long taskId, String result, String operatorId) {
        Optional<CollectionTask> taskOpt = collectionTaskRepository.findById(taskId);
        if (taskOpt.isEmpty()) {
            throw new IllegalArgumentException("催收任务不存在: " + taskId);
        }

        CollectionTask task = taskOpt.get();
        task.complete();
        task.setUpdatedBy(operatorId);

        // 记录完成活动
        CollectionActivity completeActivity = new CollectionActivity(
                task,
                CollectionActivityType.TASK_COMPLETED,
                operatorId,
                "完成催收任务: " + result
        );
        completeActivity.setResult("SUCCESS");
        task.addActivity(completeActivity);

        collectionTaskRepository.save(task);
        logger.info("催收任务已完成: 任务ID={}, 结果={}", taskId, result);
    }
}