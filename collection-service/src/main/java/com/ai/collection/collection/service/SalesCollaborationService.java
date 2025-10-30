package com.ai.collection.collection.service;

import com.ai.collection.collection.dto.DailyFollowUpListResponse;
import com.ai.collection.collection.dto.SalesFollowUpRequest;
import com.ai.collection.collection.dto.WeChatNotificationRequest;
import com.ai.collection.collection.repository.CollectionActivityRepository;
import com.ai.collection.collection.repository.CollectionTaskRepository;
import com.ai.collection.common.entity.CollectionActivity;
import com.ai.collection.common.entity.CollectionTask;
import com.ai.collection.common.entity.Customer;
import com.ai.collection.common.enums.CollectionActivityType;
import com.ai.collection.common.enums.CollectionStage;
import com.ai.collection.common.enums.CollectionStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 销售协同催收服务
 * 负责0-15天逾期账户的销售协同催收功能
 */
@Service
@Transactional
public class SalesCollaborationService {

    private static final Logger logger = LoggerFactory.getLogger(SalesCollaborationService.class);

    @Autowired
    private CollectionTaskRepository collectionTaskRepository;

    @Autowired
    private CollectionActivityRepository collectionActivityRepository;

    @Autowired
    private WeChatNotificationService weChatNotificationService;

    /**
     * 生成每日销售跟进清单
     */
    public List<DailyFollowUpListResponse> generateDailyFollowUpList(LocalDate date) {
        logger.info("生成每日销售跟进清单: {}", date);

        // 获取所有销售协同阶段的待处理任务
        List<CollectionTask> salesTasks = collectionTaskRepository.findByStageAndStatusAndDate(
                CollectionStage.SALES_FOLLOW_UP, 
                CollectionStatus.PENDING, 
                date
        );

        // 按销售代表分组
        Map<String, List<CollectionTask>> tasksBySalesRep = salesTasks.stream()
                .collect(Collectors.groupingBy(CollectionTask::getAssignedTo));

        List<DailyFollowUpListResponse> followUpLists = new ArrayList<>();

        for (Map.Entry<String, List<CollectionTask>> entry : tasksBySalesRep.entrySet()) {
            String salesRepId = entry.getKey();
            List<CollectionTask> tasks = entry.getValue();

            DailyFollowUpListResponse followUpList = createFollowUpListForSalesRep(
                    date, salesRepId, tasks);
            followUpLists.add(followUpList);

            // 发送企业微信通知
            sendDailyFollowUpNotification(followUpList);
        }

        logger.info("生成每日销售跟进清单完成，共{}个销售代表", followUpLists.size());
        return followUpLists;
    }

    /**
     * 为销售代表创建跟进清单
     */
    private DailyFollowUpListResponse createFollowUpListForSalesRep(
            LocalDate date, String salesRepId, List<CollectionTask> tasks) {
        
        // 获取销售代表姓名（这里简化处理，实际应该从用户服务获取）
        String salesRepName = getSalesRepName(salesRepId);
        
        DailyFollowUpListResponse followUpList = new DailyFollowUpListResponse(
                date, salesRepId, salesRepName);

        List<DailyFollowUpListResponse.FollowUpTaskItem> taskItems = new ArrayList<>();
        BigDecimal totalAmount = BigDecimal.ZERO;
        int pendingCount = 0;
        int overdueCount = 0;

        for (CollectionTask task : tasks) {
            Customer customer = task.getCustomer();
            
            DailyFollowUpListResponse.FollowUpTaskItem item = 
                    new DailyFollowUpListResponse.FollowUpTaskItem(
                            task.getId(),
                            customer.getId(),
                            customer.getCustomerCode(),
                            customer.getCustomerName(),
                            task.getOverdueAccount().getOrderNumber(),
                            task.getOverdueAmount(),
                            task.getOverdueDays()
                    );

            // 设置客户联系信息
            item.setCustomerPhone(customer.getContactPhone());
            item.setCustomerEmail(customer.getContactEmail());
            item.setDueDate(task.getOverdueAccount().getDueDate());
            item.setStatus(task.getStatus());
            item.setPriority(task.getPriority());
            item.setNotes(task.getNotes());

            // 获取最后一次跟进记录
            Optional<CollectionActivity> lastActivity = getLastFollowUpActivity(task.getId());
            if (lastActivity.isPresent()) {
                item.setLastFollowUpTime(lastActivity.get().getCreatedAt());
                item.setLastFollowUpResult(lastActivity.get().getDescription());
            }

            taskItems.add(item);
            totalAmount = totalAmount.add(task.getOverdueAmount());

            if (task.getStatus() == CollectionStatus.PENDING) {
                pendingCount++;
            }
            
            // 检查是否超时未跟进
            if (isFollowUpOverdue(task)) {
                overdueCount++;
            }
        }

        followUpList.setTasks(taskItems);
        followUpList.setTotalTasks(tasks.size());
        followUpList.setPendingTasks(pendingCount);
        followUpList.setOverdueTasks(overdueCount);
        followUpList.setTotalOverdueAmount(totalAmount);

        return followUpList;
    }

    /**
     * 处理销售跟进反馈
     */
    public void processSalesFollowUp(SalesFollowUpRequest request) {
        logger.info("处理销售跟进反馈: 任务ID={}, 销售代表={}", 
                   request.getTaskId(), request.getSalesRepId());

        Optional<CollectionTask> taskOpt = collectionTaskRepository.findById(request.getTaskId());
        if (taskOpt.isEmpty()) {
            throw new IllegalArgumentException("催收任务不存在: " + request.getTaskId());
        }

        CollectionTask task = taskOpt.get();
        
        // 验证销售代表权限
        if (!task.getAssignedTo().equals(request.getSalesRepId())) {
            throw new IllegalArgumentException("无权限处理此任务");
        }

        // 记录跟进活动
        CollectionActivity followUpActivity = new CollectionActivity(
                task,
                CollectionActivityType.SALES_FOLLOW_UP,
                request.getSalesRepId(),
                request.getFollowUpResult()
        );
        followUpActivity.setResult("SUCCESS");
        followUpActivity.setNotes(request.getNotes());
        followUpActivity.setCustomerResponse(request.getCustomerResponse());

        task.addActivity(followUpActivity);

        // 更新任务状态和下次跟进时间
        if (request.getIsResolved() != null && request.getIsResolved()) {
            task.setStatus(CollectionStatus.COMPLETED);
            task.setIsActive(false);
            followUpActivity.setDescription(followUpActivity.getDescription() + " - 问题已解决");
        } else {
            task.setStatus(CollectionStatus.IN_PROGRESS);
            if (request.getNextFollowUpDate() != null) {
                task.setNextActionDate(request.getNextFollowUpDate());
            } else {
                // 默认24小时后再次跟进
                task.setNextActionDate(LocalDateTime.now().plusDays(1));
            }
        }

        task.setNotes(request.getNotes());
        task.setUpdatedBy(request.getSalesRepId());

        collectionTaskRepository.save(task);
        logger.info("销售跟进反馈处理完成: 任务ID={}", request.getTaskId());
    }

    /**
     * 检查超时未跟进的任务并发送提醒
     */
    @Scheduled(cron = "0 0 9,14,18 * * ?") // 每天9点、14点、18点执行
    public void checkOverdueFollowUps() {
        logger.info("检查超时未跟进的销售协同任务");

        LocalDateTime cutoffTime = LocalDateTime.now().minusHours(24);
        List<CollectionTask> overdueTasks = collectionTaskRepository
                .findSalesTasksWithoutRecentActivity(CollectionStage.SALES_FOLLOW_UP, cutoffTime);

        Map<String, List<CollectionTask>> tasksBySalesRep = overdueTasks.stream()
                .collect(Collectors.groupingBy(CollectionTask::getAssignedTo));

        for (Map.Entry<String, List<CollectionTask>> entry : tasksBySalesRep.entrySet()) {
            String salesRepId = entry.getKey();
            List<CollectionTask> tasks = entry.getValue();

            // 发送超时提醒给销售代表
            sendOverdueFollowUpReminder(salesRepId, tasks);

            // 如果超时超过48小时，通知销售经理
            List<CollectionTask> criticalTasks = tasks.stream()
                    .filter(task -> isFollowUpCriticallyOverdue(task))
                    .collect(Collectors.toList());

            if (!criticalTasks.isEmpty()) {
                sendCriticalOverdueNotificationToManager(salesRepId, criticalTasks);
            }
        }

        logger.info("超时跟进检查完成，发现{}个销售代表有超时任务", tasksBySalesRep.size());
    }

    /**
     * 发送每日跟进清单通知
     */
    private void sendDailyFollowUpNotification(DailyFollowUpListResponse followUpList) {
        String content = String.format(
                "【每日催收跟进清单】\n" +
                "日期：%s\n" +
                "待跟进任务：%d个\n" +
                "总逾期金额：%.2f元\n" +
                "超时任务：%d个\n\n" +
                "请及时处理并反馈跟进结果。",
                followUpList.getFollowUpDate(),
                followUpList.getTotalTasks(),
                followUpList.getTotalOverdueAmount(),
                followUpList.getOverdueTasks()
        );

        WeChatNotificationRequest notification = new WeChatNotificationRequest(
                followUpList.getSalesRepId(),
                "text",
                content
        );
        notification.setTitle("每日催收跟进清单");
        notification.setIsUrgent(followUpList.getOverdueTasks() > 0);

        weChatNotificationService.sendNotification(notification);
    }

    /**
     * 发送超时跟进提醒
     */
    private void sendOverdueFollowUpReminder(String salesRepId, List<CollectionTask> overdueTasks) {
        String content = String.format(
                "【催收跟进超时提醒】\n" +
                "您有%d个催收任务超过24小时未跟进：\n\n",
                overdueTasks.size()
        );

        for (CollectionTask task : overdueTasks) {
            content += String.format(
                    "• 客户：%s\n  订单：%s\n  逾期金额：%.2f元\n  逾期天数：%d天\n\n",
                    task.getCustomer().getCustomerName(),
                    task.getOverdueAccount().getOrderNumber(),
                    task.getOverdueAmount(),
                    task.getOverdueDays()
            );
        }

        content += "请尽快跟进并反馈结果。";

        WeChatNotificationRequest notification = new WeChatNotificationRequest(
                salesRepId,
                "text",
                content
        );
        notification.setTitle("催收跟进超时提醒");
        notification.setIsUrgent(true);

        weChatNotificationService.sendNotification(notification);
    }

    /**
     * 发送严重超时通知给销售经理
     */
    private void sendCriticalOverdueNotificationToManager(String salesRepId, List<CollectionTask> criticalTasks) {
        // 获取销售经理ID（这里简化处理，实际应该从组织架构服务获取）
        String managerId = getSalesManagerId(salesRepId);
        
        String salesRepName = getSalesRepName(salesRepId);
        String content = String.format(
                "【严重超时催收提醒】\n" +
                "销售代表：%s\n" +
                "超过48小时未跟进的任务：%d个\n\n",
                salesRepName,
                criticalTasks.size()
        );

        BigDecimal totalAmount = BigDecimal.ZERO;
        for (CollectionTask task : criticalTasks) {
            totalAmount = totalAmount.add(task.getOverdueAmount());
            content += String.format(
                    "• 客户：%s\n  逾期金额：%.2f元\n  逾期天数：%d天\n\n",
                    task.getCustomer().getCustomerName(),
                    task.getOverdueAmount(),
                    task.getOverdueDays()
            );
        }

        content += String.format("总逾期金额：%.2f元\n请及时督促跟进。", totalAmount);

        WeChatNotificationRequest notification = new WeChatNotificationRequest(
                managerId,
                "text",
                content
        );
        notification.setTitle("严重超时催收提醒");
        notification.setIsUrgent(true);

        weChatNotificationService.sendNotification(notification);
    }

    /**
     * 获取最后一次跟进活动
     */
    private Optional<CollectionActivity> getLastFollowUpActivity(Long taskId) {
        return collectionActivityRepository.findTopByCollectionTaskIdAndActivityTypeOrderByCreatedAtDesc(
                taskId, CollectionActivityType.SALES_FOLLOW_UP);
    }

    /**
     * 检查跟进是否超时
     */
    private boolean isFollowUpOverdue(CollectionTask task) {
        LocalDateTime cutoffTime = LocalDateTime.now().minusHours(24);
        
        Optional<CollectionActivity> lastActivity = getLastFollowUpActivity(task.getId());
        if (lastActivity.isPresent()) {
            return lastActivity.get().getCreatedAt().isBefore(cutoffTime);
        }
        
        // 如果没有跟进记录，检查任务创建时间
        return task.getCreatedAt().isBefore(cutoffTime);
    }

    /**
     * 检查跟进是否严重超时（超过48小时）
     */
    private boolean isFollowUpCriticallyOverdue(CollectionTask task) {
        LocalDateTime cutoffTime = LocalDateTime.now().minusHours(48);
        
        Optional<CollectionActivity> lastActivity = getLastFollowUpActivity(task.getId());
        if (lastActivity.isPresent()) {
            return lastActivity.get().getCreatedAt().isBefore(cutoffTime);
        }
        
        return task.getCreatedAt().isBefore(cutoffTime);
    }

    /**
     * 获取销售代表姓名（简化实现）
     */
    private String getSalesRepName(String salesRepId) {
        // 实际实现应该调用用户服务获取用户信息
        return "销售代表-" + salesRepId;
    }

    /**
     * 获取销售经理ID（简化实现）
     */
    private String getSalesManagerId(String salesRepId) {
        // 实际实现应该调用组织架构服务获取上级经理
        return "MANAGER-" + salesRepId.substring(0, Math.min(salesRepId.length(), 3));
    }

    /**
     * 获取指定销售代表的跟进清单
     */
    public DailyFollowUpListResponse getFollowUpListBySalesRep(String salesRepId, LocalDate date) {
        logger.info("获取销售代表跟进清单: 销售代表={}, 日期={}", salesRepId, date);

        List<CollectionTask> tasks = collectionTaskRepository.findByAssignedToAndStageAndDate(
                salesRepId, CollectionStage.SALES_FOLLOW_UP, date);

        return createFollowUpListForSalesRep(date, salesRepId, tasks);
    }

    /**
     * 每日自动生成跟进清单
     */
    @Scheduled(cron = "0 0 8 * * ?") // 每天早上8点执行
    public void dailyFollowUpListGeneration() {
        logger.info("开始每日自动生成销售跟进清单");
        
        LocalDate today = LocalDate.now();
        List<DailyFollowUpListResponse> followUpLists = generateDailyFollowUpList(today);
        
        logger.info("每日销售跟进清单生成完成，共生成{}个清单", followUpLists.size());
    }
}