package com.ai.collection.collection.service;

import com.ai.collection.collection.dto.WeChatNotificationRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 企业微信通知服务测试类
 */
@ExtendWith(MockitoExtension.class)
class WeChatNotificationServiceTest {

    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    private WeChatNotificationService weChatNotificationService;

    @BeforeEach
    void setUp() {
        // 设置测试配置
        ReflectionTestUtils.setField(weChatNotificationService, "corpId", "test_corp_id");
        ReflectionTestUtils.setField(weChatNotificationService, "corpSecret", "test_corp_secret");
        ReflectionTestUtils.setField(weChatNotificationService, "agentId", "test_agent_id");
        ReflectionTestUtils.setField(weChatNotificationService, "apiBaseUrl", "https://qyapi.weixin.qq.com");
        ReflectionTestUtils.setField(weChatNotificationService, "restTemplate", restTemplate);
    }

    @Test
    void testSendTextMessage_Success() {
        // 准备测试数据
        Map<String, Object> tokenResponse = new HashMap<>();
        tokenResponse.put("errcode", "0");
        tokenResponse.put("access_token", "test_access_token");
        tokenResponse.put("expires_in", 7200);

        Map<String, Object> sendResponse = new HashMap<>();
        sendResponse.put("errcode", "0");
        sendResponse.put("errmsg", "ok");

        when(restTemplate.getForEntity(anyString(), eq(Map.class)))
                .thenReturn(new ResponseEntity<>(tokenResponse, HttpStatus.OK));
        when(restTemplate.postForEntity(anyString(), any(), eq(Map.class)))
                .thenReturn(new ResponseEntity<>(sendResponse, HttpStatus.OK));

        // 执行测试
        boolean result = weChatNotificationService.sendTextMessage("SALES001", "测试消息", false);

        // 验证结果
        assertTrue(result);
        verify(restTemplate, times(1)).getForEntity(anyString(), eq(Map.class));
        verify(restTemplate, times(1)).postForEntity(anyString(), any(), eq(Map.class));
    }

    @Test
    void testSendTextMessage_TokenFailure() {
        // 准备测试数据 - 获取token失败
        Map<String, Object> tokenResponse = new HashMap<>();
        tokenResponse.put("errcode", "40013");
        tokenResponse.put("errmsg", "invalid appid");

        when(restTemplate.getForEntity(anyString(), eq(Map.class)))
                .thenReturn(new ResponseEntity<>(tokenResponse, HttpStatus.OK));

        // 执行测试
        boolean result = weChatNotificationService.sendTextMessage("SALES001", "测试消息", false);

        // 验证结果
        assertFalse(result);
        verify(restTemplate, times(1)).getForEntity(anyString(), eq(Map.class));
        verify(restTemplate, never()).postForEntity(anyString(), any(), eq(Map.class));
    }

    @Test
    void testSendTextMessage_SendFailure() {
        // 准备测试数据 - 发送消息失败
        Map<String, Object> tokenResponse = new HashMap<>();
        tokenResponse.put("errcode", "0");
        tokenResponse.put("access_token", "test_access_token");
        tokenResponse.put("expires_in", 7200);

        Map<String, Object> sendResponse = new HashMap<>();
        sendResponse.put("errcode", "40001");
        sendResponse.put("errmsg", "invalid user");

        when(restTemplate.getForEntity(anyString(), eq(Map.class)))
                .thenReturn(new ResponseEntity<>(tokenResponse, HttpStatus.OK));
        when(restTemplate.postForEntity(anyString(), any(), eq(Map.class)))
                .thenReturn(new ResponseEntity<>(sendResponse, HttpStatus.OK));

        // 执行测试
        boolean result = weChatNotificationService.sendTextMessage("INVALID_USER", "测试消息", false);

        // 验证结果
        assertFalse(result);
    }

    @Test
    void testSendCardMessage() {
        // 准备测试数据
        Map<String, Object> tokenResponse = new HashMap<>();
        tokenResponse.put("errcode", "0");
        tokenResponse.put("access_token", "test_access_token");
        tokenResponse.put("expires_in", 7200);

        Map<String, Object> sendResponse = new HashMap<>();
        sendResponse.put("errcode", "0");
        sendResponse.put("errmsg", "ok");

        when(restTemplate.getForEntity(anyString(), eq(Map.class)))
                .thenReturn(new ResponseEntity<>(tokenResponse, HttpStatus.OK));
        when(restTemplate.postForEntity(anyString(), any(), eq(Map.class)))
                .thenReturn(new ResponseEntity<>(sendResponse, HttpStatus.OK));

        // 执行测试
        boolean result = weChatNotificationService.sendCardMessage(
                "SALES001", 
                "催收提醒", 
                "您有新的催收任务需要处理", 
                "http://example.com/task/123"
        );

        // 验证结果
        assertTrue(result);
    }

    @Test
    void testSendNotification_WithRequest() {
        // 准备测试数据
        WeChatNotificationRequest request = new WeChatNotificationRequest("SALES001", "text", "测试通知");
        request.setIsUrgent(true);

        Map<String, Object> tokenResponse = new HashMap<>();
        tokenResponse.put("errcode", "0");
        tokenResponse.put("access_token", "test_access_token");
        tokenResponse.put("expires_in", 7200);

        Map<String, Object> sendResponse = new HashMap<>();
        sendResponse.put("errcode", "0");
        sendResponse.put("errmsg", "ok");

        when(restTemplate.getForEntity(anyString(), eq(Map.class)))
                .thenReturn(new ResponseEntity<>(tokenResponse, HttpStatus.OK));
        when(restTemplate.postForEntity(anyString(), any(), eq(Map.class)))
                .thenReturn(new ResponseEntity<>(sendResponse, HttpStatus.OK));

        // 执行测试
        boolean result = weChatNotificationService.sendNotification(request);

        // 验证结果
        assertTrue(result);
    }

    @Test
    void testSendBatchNotifications() {
        // 准备测试数据
        String[] toUsers = {"SALES001", "SALES002", "SALES003"};
        
        Map<String, Object> tokenResponse = new HashMap<>();
        tokenResponse.put("errcode", "0");
        tokenResponse.put("access_token", "test_access_token");
        tokenResponse.put("expires_in", 7200);

        Map<String, Object> sendResponse = new HashMap<>();
        sendResponse.put("errcode", "0");
        sendResponse.put("errmsg", "ok");

        when(restTemplate.getForEntity(anyString(), eq(Map.class)))
                .thenReturn(new ResponseEntity<>(tokenResponse, HttpStatus.OK));
        when(restTemplate.postForEntity(anyString(), any(), eq(Map.class)))
                .thenReturn(new ResponseEntity<>(sendResponse, HttpStatus.OK));

        // 执行测试
        assertDoesNotThrow(() -> weChatNotificationService.sendBatchNotifications(
                toUsers, "批量通知测试", true));
    }

    @Test
    void testSendCollectionTaskReminder() {
        // 准备测试数据
        Map<String, Object> tokenResponse = new HashMap<>();
        tokenResponse.put("errcode", "0");
        tokenResponse.put("access_token", "test_access_token");
        tokenResponse.put("expires_in", 7200);

        Map<String, Object> sendResponse = new HashMap<>();
        sendResponse.put("errcode", "0");
        sendResponse.put("errmsg", "ok");

        when(restTemplate.getForEntity(anyString(), eq(Map.class)))
                .thenReturn(new ResponseEntity<>(tokenResponse, HttpStatus.OK));
        when(restTemplate.postForEntity(anyString(), any(), eq(Map.class)))
                .thenReturn(new ResponseEntity<>(sendResponse, HttpStatus.OK));

        // 执行测试
        boolean result = weChatNotificationService.sendCollectionTaskReminder(
                "SALES001", "测试客户", "ORDER001", "5000.00", 10);

        // 验证结果
        assertTrue(result);
    }

    @Test
    void testSendFollowUpTimeoutReminder() {
        // 准备测试数据
        Map<String, Object> tokenResponse = new HashMap<>();
        tokenResponse.put("errcode", "0");
        tokenResponse.put("access_token", "test_access_token");
        tokenResponse.put("expires_in", 7200);

        Map<String, Object> sendResponse = new HashMap<>();
        sendResponse.put("errcode", "0");
        sendResponse.put("errmsg", "ok");

        when(restTemplate.getForEntity(anyString(), eq(Map.class)))
                .thenReturn(new ResponseEntity<>(tokenResponse, HttpStatus.OK));
        when(restTemplate.postForEntity(anyString(), any(), eq(Map.class)))
                .thenReturn(new ResponseEntity<>(sendResponse, HttpStatus.OK));

        // 执行测试
        boolean result = weChatNotificationService.sendFollowUpTimeoutReminder(
                "SALES001", 3, "15000.00");

        // 验证结果
        assertTrue(result);
    }

    @Test
    void testSendEscalationNotification() {
        // 准备测试数据
        Map<String, Object> tokenResponse = new HashMap<>();
        tokenResponse.put("errcode", "0");
        tokenResponse.put("access_token", "test_access_token");
        tokenResponse.put("expires_in", 7200);

        Map<String, Object> sendResponse = new HashMap<>();
        sendResponse.put("errcode", "0");
        sendResponse.put("errmsg", "ok");

        when(restTemplate.getForEntity(anyString(), eq(Map.class)))
                .thenReturn(new ResponseEntity<>(tokenResponse, HttpStatus.OK));
        when(restTemplate.postForEntity(anyString(), any(), eq(Map.class)))
                .thenReturn(new ResponseEntity<>(sendResponse, HttpStatus.OK));

        // 执行测试
        boolean result = weChatNotificationService.sendEscalationNotification(
                "MANAGER001", "张三", 2, "25000.00");

        // 验证结果
        assertTrue(result);
    }

    @Test
    void testIsConfigured() {
        // 测试配置完整性检查
        assertTrue(weChatNotificationService.isConfigured());

        // 测试配置不完整的情况
        ReflectionTestUtils.setField(weChatNotificationService, "corpId", "");
        assertFalse(weChatNotificationService.isConfigured());
    }

    @Test
    void testTestConnection_Success() {
        // 准备测试数据
        Map<String, Object> tokenResponse = new HashMap<>();
        tokenResponse.put("errcode", "0");
        tokenResponse.put("access_token", "test_access_token");
        tokenResponse.put("expires_in", 7200);

        when(restTemplate.getForEntity(anyString(), eq(Map.class)))
                .thenReturn(new ResponseEntity<>(tokenResponse, HttpStatus.OK));

        // 执行测试
        boolean result = weChatNotificationService.testConnection();

        // 验证结果
        assertTrue(result);
    }

    @Test
    void testTestConnection_Failure() {
        // 准备测试数据 - 连接失败
        when(restTemplate.getForEntity(anyString(), eq(Map.class)))
                .thenThrow(new RuntimeException("Connection failed"));

        // 执行测试
        boolean result = weChatNotificationService.testConnection();

        // 验证结果
        assertFalse(result);
    }

    @Test
    void testUnsupportedMessageType() {
        // 准备测试数据
        WeChatNotificationRequest request = new WeChatNotificationRequest("SALES001", "unsupported", "测试");

        Map<String, Object> tokenResponse = new HashMap<>();
        tokenResponse.put("errcode", "0");
        tokenResponse.put("access_token", "test_access_token");
        tokenResponse.put("expires_in", 7200);

        when(restTemplate.getForEntity(anyString(), eq(Map.class)))
                .thenReturn(new ResponseEntity<>(tokenResponse, HttpStatus.OK));

        // 执行测试并验证异常
        assertFalse(weChatNotificationService.sendNotification(request));
    }

    @Test
    void testTokenCaching() {
        // 准备测试数据
        Map<String, Object> tokenResponse = new HashMap<>();
        tokenResponse.put("errcode", "0");
        tokenResponse.put("access_token", "test_access_token");
        tokenResponse.put("expires_in", 7200);

        Map<String, Object> sendResponse = new HashMap<>();
        sendResponse.put("errcode", "0");
        sendResponse.put("errmsg", "ok");

        when(restTemplate.getForEntity(anyString(), eq(Map.class)))
                .thenReturn(new ResponseEntity<>(tokenResponse, HttpStatus.OK));
        when(restTemplate.postForEntity(anyString(), any(), eq(Map.class)))
                .thenReturn(new ResponseEntity<>(sendResponse, HttpStatus.OK));

        // 第一次调用
        weChatNotificationService.sendTextMessage("SALES001", "消息1", false);
        
        // 第二次调用 - 应该使用缓存的token
        weChatNotificationService.sendTextMessage("SALES001", "消息2", false);

        // 验证只获取了一次token
        verify(restTemplate, times(1)).getForEntity(anyString(), eq(Map.class));
        verify(restTemplate, times(2)).postForEntity(anyString(), any(), eq(Map.class));
    }
}