package com.ai.collection.customer.service;

import com.ai.collection.customer.dto.QualityDepositResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

/**
 * 质保金通知服务
 */
@Service
public class QualityDepositNotificationService {
    
    private static final Logger logger = LoggerFactory.getLogger(QualityDepositNotificationService.class);

    /**
     * 发送质保金到期提醒
     */
    public void sendExpiryNotification(QualityDepositResponse deposit) {
        logger.info("发送质保金到期提醒，客户: {} ({}), 合同号: {}, 剩余天数: {}", 
                deposit.getCustomerName(), 
                deposit.getCustomerCode(), 
                deposit.getContractNumber(),
                deposit.getDaysUntilExpiry());
        
        // TODO: 集成实际的通知服务（邮件、短信、企业微信等）
        
        String message = String.format(
                "质保金到期提醒：客户 %s (%s) 的质保金将在 %d 天后到期。" +
                "合同号: %s, 项目: %s, 金额: %s, 到期日期: %s",
                deposit.getCustomerName(),
                deposit.getCustomerCode(),
                deposit.getDaysUntilExpiry(),
                deposit.getContractNumber(),
                deposit.getProjectName(),
                deposit.getDepositAmount(),
                deposit.getDueDate()
        );
        
        logger.warn("质保金到期提醒: {}", message);
    }

    /**
     * 发送质保金释放通知
     */
    public void sendReleaseNotification(QualityDepositResponse deposit) {
        logger.info("发送质保金释放通知，客户: {} ({}), 合同号: {}", 
                deposit.getCustomerName(), 
                deposit.getCustomerCode(), 
                deposit.getContractNumber());
        
        String message = String.format(
                "质保金释放通知：客户 %s (%s) 的质保金已释放。" +
                "合同号: %s, 项目: %s, 释放金额: %s, 释放日期: %s",
                deposit.getCustomerName(),
                deposit.getCustomerCode(),
                deposit.getContractNumber(),
                deposit.getProjectName(),
                deposit.getReleaseAmount(),
                deposit.getReleaseDate()
        );
        
        logger.info("质保金释放通知: {}", message);
        
        // TODO: 发送给相关业务人员和客户
    }

    /**
     * 发送质保金创建通知
     */
    public void sendCreationNotification(QualityDepositResponse deposit) {
        logger.info("发送质保金创建通知，客户: {} ({}), 合同号: {}", 
                deposit.getCustomerName(), 
                deposit.getCustomerCode(), 
                deposit.getContractNumber());
        
        String message = String.format(
                "新质保金记录：客户 %s (%s) 创建了新的质保金记录。" +
                "合同号: %s, 项目: %s, 金额: %s, 到期日期: %s",
                deposit.getCustomerName(),
                deposit.getCustomerCode(),
                deposit.getContractNumber(),
                deposit.getProjectName(),
                deposit.getDepositAmount(),
                deposit.getDueDate()
        );
        
        logger.info("质保金创建通知: {}", message);
        
        // TODO: 发送给财务部门
    }

    /**
     * 发送质保金周报
     */
    public void sendWeeklyReport(List<QualityDepositResponse> expiringDeposits, 
                                List<QualityDepositResponse> reminderDeposits) {
        logger.info("生成质保金周报，即将到期: {}, 需要提醒: {}", 
                expiringDeposits.size(), reminderDeposits.size());
        
        StringBuilder report = new StringBuilder();
        report.append("=== 质保金周报 ===\n");
        report.append(String.format("即将到期质保金: %d 个\n", expiringDeposits.size()));
        report.append(String.format("需要提醒质保金: %d 个\n", reminderDeposits.size()));
        
        if (!expiringDeposits.isEmpty()) {
            report.append("\n即将到期的质保金详情:\n");
            BigDecimal totalExpiringAmount = BigDecimal.ZERO;
            
            for (QualityDepositResponse deposit : expiringDeposits) {
                report.append(String.format("- %s (%s): 合同号 %s, 金额 %s, %d天后到期\n",
                        deposit.getCustomerName(),
                        deposit.getCustomerCode(),
                        deposit.getContractNumber(),
                        deposit.getDepositAmount(),
                        deposit.getDaysUntilExpiry()));
                totalExpiringAmount = totalExpiringAmount.add(deposit.getDepositAmount());
            }
            
            report.append(String.format("\n即将到期质保金总额: %s\n", totalExpiringAmount));
        }
        
        logger.info("质保金周报内容:\n{}", report.toString());
        
        // TODO: 发送到管理员邮箱或企业微信群
    }

    /**
     * 发送质保金月度统计
     */
    public void sendMonthlyStatistics() {
        logger.info("生成质保金月度统计");
        
        // TODO: 实现月度统计逻辑
        // 1. 统计本月新增质保金数量和金额
        // 2. 统计本月释放质保金数量和金额
        // 3. 统计本月到期质保金数量和金额
        // 4. 统计当前活跃质保金总数和总金额
        
        StringBuilder statistics = new StringBuilder();
        statistics.append("=== 质保金月度统计 ===\n");
        statistics.append("本月新增质保金: 待实现\n");
        statistics.append("本月释放质保金: 待实现\n");
        statistics.append("本月到期质保金: 待实现\n");
        statistics.append("当前活跃质保金: 待实现\n");
        
        logger.info("质保金月度统计:\n{}", statistics.toString());
        
        // TODO: 发送给财务部门和管理层
    }

    /**
     * 发送质保金异常通知
     */
    public void sendAbnormalNotification(String message, Exception exception) {
        logger.error("质保金异常通知: {}", message, exception);
        
        // TODO: 发送系统异常通知给运维人员
    }
}