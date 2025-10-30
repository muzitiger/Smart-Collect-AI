package com.ai.collection.collection.service;

import com.ai.collection.collection.dto.WeChatNotificationRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 企业微信通知服务
 * 负责发送企业微信消息通知
 */
@Service
public class WeChatNotificationService {

    private static final Logger logger = LoggerFactory.getLogger(WeChatNotificationService.class);

    @Value("${wechat.corp.id:}")
    private String corpId;

    @Value("${wechat.corp.secret:}")
    private String corpSecret;

    @Value("${wechat.agent.id:}")
    private String agentId;

    @Value("${wechat.api.base.url:https://qyapi.weixin.qq.com}")
    private String apiBaseUrl;

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    // 访问令牌缓存
    private String accessToken;
    private LocalDateTime tokenExpireTime;

    public WeChatNotificationService() {
        this.restTemplate = new RestTemplate();
        this.objectMapper = new ObjectMapper();
    }

    /**
     * 发送企业微信通知
     */
    public boolean sendNotification(WeChatNotificationRequest request) {
        logger.info("发送企业微信通知: 接收人={}, 消息类型={}", request.getToUser(), request.getMsgType());

        try {
            // 获取访问令牌
            String token = getAccessToken();
            if (token == null) {
                logger.error("获取企业微信访问令牌失败");
                return false;
            }

            // 构建消息体
            Map<String, Object> message = buildMessage(request);

            // 发送消息
            String url = apiBaseUrl + "/cgi-bin/message/send?access_token=" + token;
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(message, headers);
            
            ResponseEntity<Map> response = restTemplate.postForEntity(url, entity, Map.class);
            
            if (response.getStatusCode() == HttpStatus.OK) {
                Map<String, Object> responseBody = response.getBody();
                if (responseBody != null && "0".equals(responseBody.get("errcode").toString())) {
                    logger.info("企业微信通知发送成功: 接收人={}", request.getToUser());
                    return true;
                } else {
                    logger.error("企业微信通知发送失败: {}", responseBody);
                    return false;
                }
            } else {
                logger.error("企业微信通知发送失败: HTTP状态码={}", response.getStatusCode());
                return false;
            }

        } catch (Exception e) {
            logger.error("发送企业微信通知异常: 接收人={}", request.getToUser(), e);
            return false;
        }
    }

    /**
     * 发送文本消息
     */
    public boolean sendTextMessage(String toUser, String content, boolean isUrgent) {
        WeChatNotificationRequest request = new WeChatNotificationRequest(toUser, "text", content);
        request.setIsUrgent(isUrgent);
        return sendNotification(request);
    }

    /**
     * 发送卡片消息
     */
    public boolean sendCardMessage(String toUser, String title, String description, String url) {
        WeChatNotificationRequest request = new WeChatNotificationRequest(toUser, "textcard", "");
        request.setTitle(title);
        request.setDescription(description);
        request.setUrl(url);
        return sendNotification(request);
    }

    /**
     * 批量发送通知
     */
    public void sendBatchNotifications(String[] toUsers, String content, boolean isUrgent) {
        String userList = String.join("|", toUsers);
        WeChatNotificationRequest request = new WeChatNotificationRequest(userList, "text", content);
        request.setIsUrgent(isUrgent);
        sendNotification(request);
    }

    /**
     * 获取访问令牌
     */
    private String getAccessToken() {
        // 检查令牌是否过期
        if (accessToken != null && tokenExpireTime != null && 
            LocalDateTime.now().isBefore(tokenExpireTime)) {
            return accessToken;
        }

        try {
            String url = apiBaseUrl + "/cgi-bin/gettoken?corpid=" + corpId + "&corpsecret=" + corpSecret;
            
            ResponseEntity<Map> response = restTemplate.getForEntity(url, Map.class);
            
            if (response.getStatusCode() == HttpStatus.OK) {
                Map<String, Object> responseBody = response.getBody();
                if (responseBody != null && "0".equals(responseBody.get("errcode").toString())) {
                    accessToken = responseBody.get("access_token").toString();
                    int expiresIn = Integer.parseInt(responseBody.get("expires_in").toString());
                    
                    // 提前5分钟过期，避免边界情况
                    tokenExpireTime = LocalDateTime.now().plusSeconds(expiresIn - 300);
                    
                    logger.info("企业微信访问令牌获取成功，有效期至: {}", tokenExpireTime);
                    return accessToken;
                } else {
                    logger.error("获取企业微信访问令牌失败: {}", responseBody);
                }
            }
        } catch (Exception e) {
            logger.error("获取企业微信访问令牌异常", e);
        }

        return null;
    }

    /**
     * 构建消息体
     */
    private Map<String, Object> buildMessage(WeChatNotificationRequest request) {
        Map<String, Object> message = new HashMap<>();
        message.put("touser", request.getToUser());
        message.put("msgtype", request.getMsgType());
        message.put("agentid", agentId);

        switch (request.getMsgType()) {
            case "text":
                Map<String, Object> textContent = new HashMap<>();
                textContent.put("content", request.getContent());
                message.put("text", textContent);
                break;

            case "textcard":
                Map<String, Object> cardContent = new HashMap<>();
                cardContent.put("title", request.getTitle());
                cardContent.put("description", request.getDescription());
                cardContent.put("url", request.getUrl());
                if (request.getIsUrgent() != null && request.getIsUrgent()) {
                    cardContent.put("btntxt", "立即处理");
                }
                message.put("textcard", cardContent);
                break;

            case "markdown":
                Map<String, Object> markdownContent = new HashMap<>();
                markdownContent.put("content", request.getContent());
                message.put("markdown", markdownContent);
                break;

            default:
                throw new IllegalArgumentException("不支持的消息类型: " + request.getMsgType());
        }

        // 设置紧急消息标识
        if (request.getIsUrgent() != null && request.getIsUrgent()) {
            message.put("duplicate_check_interval", 600); // 10分钟内不重复发送
        }

        return message;
    }

    /**
     * 发送催收任务提醒
     */
    public boolean sendCollectionTaskReminder(String salesRepId, String customerName, 
                                            String orderNumber, String overdueAmount, 
                                            int overdueDays) {
        String content = String.format(
                "【催收任务提醒】\n" +
                "客户：%s\n" +
                "订单：%s\n" +
                "逾期金额：%s元\n" +
                "逾期天数：%d天\n\n" +
                "请及时跟进并反馈结果。",
                customerName, orderNumber, overdueAmount, overdueDays
        );

        return sendTextMessage(salesRepId, content, overdueDays > 10);
    }

    /**
     * 发送跟进超时提醒
     */
    public boolean sendFollowUpTimeoutReminder(String salesRepId, int overdueTaskCount, 
                                             String totalAmount) {
        String content = String.format(
                "【跟进超时提醒】\n" +
                "您有%d个催收任务超过24小时未跟进\n" +
                "总逾期金额：%s元\n\n" +
                "请尽快处理并反馈跟进结果。",
                overdueTaskCount, totalAmount
        );

        return sendTextMessage(salesRepId, content, true);
    }

    /**
     * 发送给销售经理的升级通知
     */
    public boolean sendEscalationNotification(String managerId, String salesRepName, 
                                            int criticalTaskCount, String totalAmount) {
        String content = String.format(
                "【催收升级通知】\n" +
                "销售代表：%s\n" +
                "超过48小时未跟进任务：%d个\n" +
                "总逾期金额：%s元\n\n" +
                "请及时督促跟进处理。",
                salesRepName, criticalTaskCount, totalAmount
        );

        return sendTextMessage(managerId, content, true);
    }

    /**
     * 检查企业微信配置
     */
    public boolean isConfigured() {
        return corpId != null && !corpId.isEmpty() && 
               corpSecret != null && !corpSecret.isEmpty() && 
               agentId != null && !agentId.isEmpty();
    }

    /**
     * 测试企业微信连接
     */
    public boolean testConnection() {
        if (!isConfigured()) {
            logger.warn("企业微信配置不完整，无法测试连接");
            return false;
        }

        try {
            String token = getAccessToken();
            return token != null;
        } catch (Exception e) {
            logger.error("企业微信连接测试失败", e);
            return false;
        }
    }
}