package com.ai.collection.collection.service;

import com.ai.collection.common.entity.OverdueAccount;
import com.ai.collection.common.enums.CollectionStage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * 催收阶段评估服务
 * 负责根据逾期账户信息确定合适的催收阶段
 */
@Service
public class CollectionStageEvaluationService {

    private static final Logger logger = LoggerFactory.getLogger(CollectionStageEvaluationService.class);

    // 催收金额阈值
    private static final BigDecimal THRESHOLD_1_15_DAYS = new BigDecimal("1000");   // 1-15天: ≥1000元
    private static final BigDecimal THRESHOLD_16_30_DAYS = new BigDecimal("5000");  // 16-30天: ≥5000元
    private static final BigDecimal THRESHOLD_31_60_DAYS = new BigDecimal("10000"); // 31-60天: ≥10000元
    private static final BigDecimal THRESHOLD_60_PLUS_DAYS = new BigDecimal("50000"); // >60天: ≥50000元

    /**
     * 根据逾期账户确定催收阶段
     */
    public CollectionStage determineCollectionStage(OverdueAccount overdueAccount) {
        int overdueDays = overdueAccount.getOverdueDays();
        BigDecimal effectiveAmount = overdueAccount.getEffectiveOverdueAmount();

        logger.debug("评估催收阶段: 逾期天数={}, 有效逾期金额={}", overdueDays, effectiveAmount);

        // 根据逾期天数和金额阈值确定阶段
        if (overdueDays >= 1 && overdueDays <= 15) {
            if (effectiveAmount.compareTo(THRESHOLD_1_15_DAYS) >= 0) {
                return CollectionStage.SALES_FOLLOW_UP;
            }
        } else if (overdueDays >= 16 && overdueDays <= 30) {
            if (effectiveAmount.compareTo(THRESHOLD_16_30_DAYS) >= 0) {
                return CollectionStage.AUTOMATED_NOTIFICATION;
            }
        } else if (overdueDays >= 31 && overdueDays <= 60) {
            if (effectiveAmount.compareTo(THRESHOLD_31_60_DAYS) >= 0) {
                return CollectionStage.AI_VOICE_CALL;
            }
        } else if (overdueDays > 60) {
            if (effectiveAmount.compareTo(THRESHOLD_60_PLUS_DAYS) >= 0) {
                return CollectionStage.LEGAL_ESCALATION;
            }
        }

        // 如果不满足任何阶段的条件，返回最低阶段
        return CollectionStage.SALES_FOLLOW_UP;
    }

    /**
     * 检查是否满足指定阶段的条件
     */
    public boolean meetsStageRequirements(OverdueAccount overdueAccount, CollectionStage stage) {
        int overdueDays = overdueAccount.getOverdueDays();
        BigDecimal effectiveAmount = overdueAccount.getEffectiveOverdueAmount();

        switch (stage) {
            case SALES_FOLLOW_UP:
                return overdueDays >= 1 && overdueDays <= 15 && 
                       effectiveAmount.compareTo(THRESHOLD_1_15_DAYS) >= 0;
                       
            case AUTOMATED_NOTIFICATION:
                return overdueDays >= 16 && overdueDays <= 30 && 
                       effectiveAmount.compareTo(THRESHOLD_16_30_DAYS) >= 0;
                       
            case AI_VOICE_CALL:
                return overdueDays >= 31 && overdueDays <= 60 && 
                       effectiveAmount.compareTo(THRESHOLD_31_60_DAYS) >= 0;
                       
            case LEGAL_ESCALATION:
                return overdueDays > 60 && 
                       effectiveAmount.compareTo(THRESHOLD_60_PLUS_DAYS) >= 0;
                       
            default:
                return false;
        }
    }

    /**
     * 获取阶段的金额阈值
     */
    public BigDecimal getStageAmountThreshold(CollectionStage stage) {
        switch (stage) {
            case SALES_FOLLOW_UP:
                return THRESHOLD_1_15_DAYS;
            case AUTOMATED_NOTIFICATION:
                return THRESHOLD_16_30_DAYS;
            case AI_VOICE_CALL:
                return THRESHOLD_31_60_DAYS;
            case LEGAL_ESCALATION:
                return THRESHOLD_60_PLUS_DAYS;
            default:
                return BigDecimal.ZERO;
        }
    }

    /**
     * 评估是否需要紧急处理
     */
    public boolean requiresUrgentHandling(OverdueAccount overdueAccount) {
        BigDecimal effectiveAmount = overdueAccount.getEffectiveOverdueAmount();
        int overdueDays = overdueAccount.getOverdueDays();

        // 超大金额或超长逾期时间需要紧急处理
        return effectiveAmount.compareTo(new BigDecimal("100000")) >= 0 || overdueDays > 90;
    }

    /**
     * 计算催收紧急程度评分（1-10分，10分最紧急）
     */
    public int calculateUrgencyScore(OverdueAccount overdueAccount) {
        BigDecimal effectiveAmount = overdueAccount.getEffectiveOverdueAmount();
        int overdueDays = overdueAccount.getOverdueDays();

        int score = 1;

        // 根据逾期天数评分
        if (overdueDays > 90) {
            score += 4;
        } else if (overdueDays > 60) {
            score += 3;
        } else if (overdueDays > 30) {
            score += 2;
        } else if (overdueDays > 15) {
            score += 1;
        }

        // 根据逾期金额评分
        if (effectiveAmount.compareTo(new BigDecimal("100000")) >= 0) {
            score += 4;
        } else if (effectiveAmount.compareTo(new BigDecimal("50000")) >= 0) {
            score += 3;
        } else if (effectiveAmount.compareTo(new BigDecimal("20000")) >= 0) {
            score += 2;
        } else if (effectiveAmount.compareTo(new BigDecimal("10000")) >= 0) {
            score += 1;
        }

        // 客户信用等级影响
        switch (overdueAccount.getCustomer().getCreditLevel()) {
            case E:
                score += 1;
                break;
            case D:
                // 不加分
                break;
            case C:
            case B:
            case A:
                score = Math.max(1, score - 1); // 高信用等级客户降低紧急程度
                break;
        }

        return Math.min(10, score); // 最高10分
    }

    /**
     * 推荐下一步催收行动
     */
    public String recommendNextAction(OverdueAccount overdueAccount, CollectionStage currentStage) {
        switch (currentStage) {
            case SALES_FOLLOW_UP:
                return "安排销售人员联系客户，了解付款计划";
                
            case AUTOMATED_NOTIFICATION:
                return "发送短信和邮件催收通知，提醒客户尽快付款";
                
            case AI_VOICE_CALL:
                return "启动AI语音外呼，与客户沟通还款事宜";
                
            case LEGAL_ESCALATION:
                return "准备律师函，考虑法律途径追讨欠款";
                
            default:
                return "评估客户情况，制定个性化催收策略";
        }
    }

    /**
     * 检查是否可以跳过某个阶段
     */
    public boolean canSkipStage(OverdueAccount overdueAccount, CollectionStage stage) {
        // 如果客户信用等级很低且逾期金额很大，可以跳过初级阶段
        if (overdueAccount.getCustomer().getCreditLevel().ordinal() >= 3 && // D级或E级
            overdueAccount.getEffectiveOverdueAmount().compareTo(new BigDecimal("50000")) >= 0) {
            
            return stage == CollectionStage.SALES_FOLLOW_UP;
        }

        // 如果逾期时间很长，可以跳过前面的阶段
        if (overdueAccount.getOverdueDays() > 45) {
            return stage == CollectionStage.SALES_FOLLOW_UP || stage == CollectionStage.AUTOMATED_NOTIFICATION;
        }

        return false;
    }
}