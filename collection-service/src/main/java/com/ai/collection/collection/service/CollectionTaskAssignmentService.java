package com.ai.collection.collection.service;

import com.ai.collection.common.entity.OverdueAccount;
import com.ai.collection.common.enums.CollectionStage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

/**
 * 催收任务分配服务
 * 负责根据催收阶段和客户情况分配合适的催收人员
 */
@Service
public class CollectionTaskAssignmentService {

    private static final Logger logger = LoggerFactory.getLogger(CollectionTaskAssignmentService.class);

    // 销售人员列表（实际应该从数据库或配置中获取）
    private static final List<String> SALES_REPRESENTATIVES = Arrays.asList(
            "张销售", "李销售", "王销售", "赵销售", "陈销售"
    );

    // 催收专员列表
    private static final List<String> COLLECTION_SPECIALISTS = Arrays.asList(
            "张催收", "李催收", "王催收", "赵催收"
    );

    // 高级催收专员列表
    private static final List<String> SENIOR_COLLECTION_SPECIALISTS = Arrays.asList(
            "张高级催收", "李高级催收"
    );

    // 法务人员列表
    private static final List<String> LEGAL_STAFF = Arrays.asList(
            "张法务", "李法务"
    );

    private final Random random = new Random();

    /**
     * 分配催收任务
     */
    public String assignCollectionTask(OverdueAccount overdueAccount, CollectionStage stage) {
        logger.debug("分配催收任务: 客户ID={}, 阶段={}", 
                    overdueAccount.getCustomer().getId(), stage);

        switch (stage) {
            case SALES_FOLLOW_UP:
                return assignSalesFollowUp(overdueAccount);
                
            case AUTOMATED_NOTIFICATION:
                return assignAutomatedNotification(overdueAccount);
                
            case AI_VOICE_CALL:
                return assignAIVoiceCall(overdueAccount);
                
            case LEGAL_ESCALATION:
                return assignLegalEscalation(overdueAccount);
                
            default:
                return "SYSTEM";
        }
    }

    /**
     * 分配销售协同催收任务
     */
    private String assignSalesFollowUp(OverdueAccount overdueAccount) {
        // 优先分配给客户的专属销售（如果有的话）
        String dedicatedSales = getDedicatedSalesRepresentative(overdueAccount.getCustomer().getId());
        if (dedicatedSales != null) {
            logger.debug("分配给专属销售: {}", dedicatedSales);
            return dedicatedSales;
        }

        // 否则随机分配给销售代表
        String assignedSales = SALES_REPRESENTATIVES.get(random.nextInt(SALES_REPRESENTATIVES.size()));
        logger.debug("随机分配给销售: {}", assignedSales);
        return assignedSales;
    }

    /**
     * 分配自动化通知任务
     */
    private String assignAutomatedNotification(OverdueAccount overdueAccount) {
        // 自动化通知阶段通常由系统处理，但需要催收专员监控
        BigDecimal amount = overdueAccount.getEffectiveOverdueAmount();
        
        if (amount.compareTo(new BigDecimal("20000")) >= 0) {
            // 高金额案件分配给高级催收专员
            String assignedSpecialist = SENIOR_COLLECTION_SPECIALISTS.get(
                    random.nextInt(SENIOR_COLLECTION_SPECIALISTS.size()));
            logger.debug("高金额案件分配给高级催收专员: {}", assignedSpecialist);
            return assignedSpecialist;
        } else {
            // 普通案件分配给催收专员
            String assignedSpecialist = COLLECTION_SPECIALISTS.get(
                    random.nextInt(COLLECTION_SPECIALISTS.size()));
            logger.debug("普通案件分配给催收专员: {}", assignedSpecialist);
            return assignedSpecialist;
        }
    }

    /**
     * 分配AI语音外呼任务
     */
    private String assignAIVoiceCall(OverdueAccount overdueAccount) {
        // AI外呼需要催收专员监控和跟进
        BigDecimal amount = overdueAccount.getEffectiveOverdueAmount();
        
        if (amount.compareTo(new BigDecimal("50000")) >= 0 || 
            overdueAccount.getOverdueDays() > 45) {
            // 高风险案件分配给高级催收专员
            String assignedSpecialist = SENIOR_COLLECTION_SPECIALISTS.get(
                    random.nextInt(SENIOR_COLLECTION_SPECIALISTS.size()));
            logger.debug("高风险AI外呼案件分配给高级催收专员: {}", assignedSpecialist);
            return assignedSpecialist;
        } else {
            // 普通AI外呼案件分配给催收专员
            String assignedSpecialist = COLLECTION_SPECIALISTS.get(
                    random.nextInt(COLLECTION_SPECIALISTS.size()));
            logger.debug("普通AI外呼案件分配给催收专员: {}", assignedSpecialist);
            return assignedSpecialist;
        }
    }

    /**
     * 分配法务升级任务
     */
    private String assignLegalEscalation(OverdueAccount overdueAccount) {
        // 法务升级案件分配给法务人员
        String assignedLegal = LEGAL_STAFF.get(random.nextInt(LEGAL_STAFF.size()));
        logger.debug("法务升级案件分配给法务人员: {}", assignedLegal);
        return assignedLegal;
    }

    /**
     * 获取客户的专属销售代表
     * 实际实现中应该从客户关系管理系统中获取
     */
    private String getDedicatedSalesRepresentative(Long customerId) {
        // 这里是模拟实现，实际应该查询数据库
        // 假设客户ID为偶数的有专属销售
        if (customerId % 2 == 0) {
            return SALES_REPRESENTATIVES.get((int) (customerId % SALES_REPRESENTATIVES.size()));
        }
        return null;
    }

    /**
     * 重新分配催收任务
     */
    public String reassignCollectionTask(Long taskId, CollectionStage stage, String reason) {
        logger.info("重新分配催收任务: 任务ID={}, 阶段={}, 原因={}", taskId, stage, reason);
        
        // 根据重新分配的原因选择不同的分配策略
        switch (reason) {
            case "WORKLOAD_BALANCE":
                return assignByWorkload(stage);
            case "EXPERTISE_REQUIRED":
                return assignByExpertise(stage);
            case "ESCALATION":
                return assignByEscalation(stage);
            default:
                return assignByDefault(stage);
        }
    }

    /**
     * 根据工作负载分配
     */
    private String assignByWorkload(CollectionStage stage) {
        // 实际实现中应该查询每个人员的当前工作负载
        // 这里简化为随机分配
        switch (stage) {
            case SALES_FOLLOW_UP:
                return SALES_REPRESENTATIVES.get(random.nextInt(SALES_REPRESENTATIVES.size()));
            case AUTOMATED_NOTIFICATION:
            case AI_VOICE_CALL:
                return COLLECTION_SPECIALISTS.get(random.nextInt(COLLECTION_SPECIALISTS.size()));
            case LEGAL_ESCALATION:
                return LEGAL_STAFF.get(random.nextInt(LEGAL_STAFF.size()));
            default:
                return "SYSTEM";
        }
    }

    /**
     * 根据专业技能分配
     */
    private String assignByExpertise(CollectionStage stage) {
        // 分配给最有经验的人员
        switch (stage) {
            case SALES_FOLLOW_UP:
                return SALES_REPRESENTATIVES.get(0); // 假设第一个是最有经验的
            case AUTOMATED_NOTIFICATION:
            case AI_VOICE_CALL:
                return SENIOR_COLLECTION_SPECIALISTS.get(0);
            case LEGAL_ESCALATION:
                return LEGAL_STAFF.get(0);
            default:
                return "SYSTEM";
        }
    }

    /**
     * 根据升级情况分配
     */
    private String assignByEscalation(CollectionStage stage) {
        // 升级情况下分配给高级人员
        switch (stage) {
            case SALES_FOLLOW_UP:
                return SALES_REPRESENTATIVES.get(0);
            case AUTOMATED_NOTIFICATION:
            case AI_VOICE_CALL:
                return SENIOR_COLLECTION_SPECIALISTS.get(0);
            case LEGAL_ESCALATION:
                return LEGAL_STAFF.get(0);
            default:
                return "SYSTEM";
        }
    }

    /**
     * 默认分配策略
     */
    private String assignByDefault(CollectionStage stage) {
        return assignByWorkload(stage);
    }

    /**
     * 获取人员的当前工作负载
     * 实际实现中应该查询数据库统计
     */
    public int getCurrentWorkload(String assignee) {
        // 模拟实现，返回随机工作负载
        return random.nextInt(20) + 1;
    }

    /**
     * 检查人员是否可用
     */
    public boolean isAssigneeAvailable(String assignee) {
        // 实际实现中应该检查人员的状态、休假情况等
        return getCurrentWorkload(assignee) < 15; // 假设工作负载小于15为可用
    }

    /**
     * 获取推荐的分配人员列表
     */
    public List<String> getRecommendedAssignees(CollectionStage stage) {
        switch (stage) {
            case SALES_FOLLOW_UP:
                return SALES_REPRESENTATIVES;
            case AUTOMATED_NOTIFICATION:
            case AI_VOICE_CALL:
                return COLLECTION_SPECIALISTS;
            case LEGAL_ESCALATION:
                return LEGAL_STAFF;
            default:
                return Arrays.asList("SYSTEM");
        }
    }
}