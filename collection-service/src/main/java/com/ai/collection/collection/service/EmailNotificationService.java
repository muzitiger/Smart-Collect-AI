package com.ai.collection.collection.service;

import com.ai.collection.common.entity.NotificationLog;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import jakarta.mail.internet.MimeMessage;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * 邮件通知服务
 */
@Service
public class EmailNotificationService {
    
    private static final Logger logger = LoggerFactory.getLogger(EmailNotificationService.class);
    
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
        "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$");
    
    @Value("${spring.mail.username:}")
    private String fromEmail;
    
    @Value("${mail.enabled:false}")
    private boolean mailEnabled;
    
    @Value("${mail.company.name:AI智能催收系统}")
    private String companyName;
    
    private final JavaMailSender mailSender;
    
    public EmailNotificationService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }
    
    /**
     * 发送邮件通知
     */
    public boolean sendEmail(NotificationLog notification) {
        try {
            logger.info("发送邮件通知，客户: {}, 邮箱: {}", 
                notification.getCustomer().getCustomerName(), 
                maskEmail(notification.getRecipient()));
            
            // 验证邮箱格式
            if (!isValidEmail(notification.getRecipient())) {
                logger.warn("无效的邮箱格式: {}", maskEmail(notification.getRecipient()));
                return false;
            }
            
            // 检查邮件内容
            if (notification.getContent() == null || notification.getContent().trim().isEmpty()) {
                logger.warn("邮件内容为空");
                return false;
            }
            
            if (!mailEnabled) {
                logger.info("邮件服务未启用，模拟发送成功");
                return true;
            }
            
            return sendEmailMessage(notification);
            
        } catch (Exception e) {
            logger.error("发送邮件时发生错误", e);
            return false;
        }
    }
    
    /**
     * 发送邮件消息
     */
    private boolean sendEmailMessage(NotificationLog notification) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            
            // 设置发件人
            helper.setFrom(fromEmail, companyName);
            
            // 设置收件人
            helper.setTo(notification.getRecipient());
            
            // 设置主题
            String subject = notification.getSubject();
            if (subject == null || subject.trim().isEmpty()) {
                subject = "逾期付款提醒";
            }
            helper.setSubject(subject);
            
            // 设置邮件内容
            String htmlContent = buildHtmlContent(notification);
            helper.setText(htmlContent, true);
            
            // 发送邮件
            mailSender.send(message);
            
            logger.info("邮件发送成功，收件人: {}", maskEmail(notification.getRecipient()));
            return true;
            
        } catch (Exception e) {
            logger.error("发送邮件消息时发生错误", e);
            return false;
        }
    }
    
    /**
     * 构建HTML邮件内容
     */
    private String buildHtmlContent(NotificationLog notification) {
        StringBuilder html = new StringBuilder();
        
        html.append("<!DOCTYPE html>");
        html.append("<html>");
        html.append("<head>");
        html.append("<meta charset='UTF-8'>");
        html.append("<title>逾期付款提醒</title>");
        html.append("<style>");
        html.append("body { font-family: Arial, sans-serif; line-height: 1.6; color: #333; }");
        html.append(".container { max-width: 600px; margin: 0 auto; padding: 20px; }");
        html.append(".header { background-color: #f8f9fa; padding: 20px; text-align: center; }");
        html.append(".content { padding: 20px; }");
        html.append(".footer { background-color: #f8f9fa; padding: 15px; text-align: center; font-size: 12px; }");
        html.append(".highlight { color: #dc3545; font-weight: bold; }");
        html.append(".info-table { width: 100%; border-collapse: collapse; margin: 15px 0; }");
        html.append(".info-table th, .info-table td { border: 1px solid #ddd; padding: 8px; text-align: left; }");
        html.append(".info-table th { background-color: #f2f2f2; }");
        html.append("</style>");
        html.append("</head>");
        html.append("<body>");
        
        html.append("<div class='container'>");
        
        // 邮件头部
        html.append("<div class='header'>");
        html.append("<h2>").append(companyName).append("</h2>");
        html.append("<h3>逾期付款提醒</h3>");
        html.append("</div>");
        
        // 邮件内容
        html.append("<div class='content'>");
        html.append("<p>尊敬的 ").append(notification.getCustomer().getCustomerName()).append("，</p>");
        
        // 逾期信息表格
        html.append("<table class='info-table'>");
        html.append("<tr><th>订单号</th><td>").append(notification.getOrderNumbers()).append("</td></tr>");
        html.append("<tr><th>逾期天数</th><td class='highlight'>").append(notification.getOverdueDays()).append(" 天</td></tr>");
        html.append("<tr><th>逾期金额</th><td class='highlight'>￥").append(notification.getOverdueAmount()).append("</td></tr>");
        html.append("</table>");
        
        // 邮件正文
        String[] contentLines = notification.getContent().split("\n");
        for (String line : contentLines) {
            if (!line.trim().isEmpty()) {
                html.append("<p>").append(line.trim()).append("</p>");
            }
        }
        
        html.append("<p><strong>请尽快处理逾期款项，避免影响您的信用记录。</strong></p>");
        html.append("<p>如有任何疑问，请及时与我们联系。</p>");
        html.append("</div>");
        
        // 邮件尾部
        html.append("<div class='footer'>");
        html.append("<p>此邮件由系统自动发送，请勿直接回复。</p>");
        html.append("<p>").append(companyName).append(" | 智能催收系统</p>");
        html.append("</div>");
        
        html.append("</div>");
        html.append("</body>");
        html.append("</html>");
        
        return html.toString();
    }
    
    /**
     * 发送简单文本邮件
     */
    public boolean sendSimpleEmail(String to, String subject, String content) {
        try {
            if (!isValidEmail(to)) {
                logger.warn("无效的邮箱格式: {}", maskEmail(to));
                return false;
            }
            
            if (!mailEnabled) {
                logger.info("邮件服务未启用，模拟发送成功");
                return true;
            }
            
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(to);
            message.setSubject(subject);
            message.setText(content);
            
            mailSender.send(message);
            
            logger.info("简单邮件发送成功，收件人: {}", maskEmail(to));
            return true;
            
        } catch (Exception e) {
            logger.error("发送简单邮件时发生错误", e);
            return false;
        }
    }
    
    /**
     * 验证邮箱格式
     */
    private boolean isValidEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        
        return EMAIL_PATTERN.matcher(email.trim().toLowerCase()).matches();
    }
    
    /**
     * 掩码邮箱（用于日志记录）
     */
    private String maskEmail(String email) {
        if (email == null || !email.contains("@")) {
            return "***";
        }
        
        String[] parts = email.split("@");
        if (parts[0].length() <= 3) {
            return "***@" + parts[1];
        } else {
            return parts[0].substring(0, 3) + "***@" + parts[1];
        }
    }
    
    /**
     * 批量发送邮件
     */
    public Map<String, Boolean> sendBatchEmails(java.util.List<NotificationLog> notifications) {
        Map<String, Boolean> results = new HashMap<>();
        
        for (NotificationLog notification : notifications) {
            String key = notification.getCustomer().getId() + "_" + notification.getId();
            boolean success = sendEmail(notification);
            results.put(key, success);
            
            // 批量发送时添加延迟，避免被识别为垃圾邮件
            try {
                Thread.sleep(200); // 200ms延迟
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        
        return results;
    }
}