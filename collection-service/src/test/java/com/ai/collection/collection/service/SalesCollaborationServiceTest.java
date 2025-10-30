package com.ai.collection.collection.service;

import com.ai.collection.collection.dto.DailyFollowUpListResponse;
import com.ai.collection.collection.dto.SalesFollowUpRequest;
import com.ai.collection.collection.repository.CollectionActivityRepository;
import com.ai.collection.collection.repository.CollectionTaskRepository;
import com.ai.collection.common.entity.CollectionActivity;
import com.ai.collection.common.entity.CollectionTask;
import com.ai.collection.common.entity.Customer;
import com.ai.collection.common.entity.OverdueAccount;
import com.ai.collection.common.enums.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.eq;

/**
 * 销售协同催收服务测试类
 */
@ExtendWith(MockitoExtension.class)
class SalesCollaborationServiceTest {

    @Mock
    private CollectionTaskRepository collectionTaskRepository;

    @Mock
    private CollectionActivityRepository collectionActivityRepository;

    @Mock
    private WeChatNotificationService weChatNotificationService;

    @InjectMocks
    private SalesCollaborationService salesCollaborationService;

    private Customer testCustomer;
    private OverdueAccount testOverdueAccount;
    private CollectionTask testCollectionTask;

    @BeforeEach
    void setUp() {
        // 创建测试客户
        testCustomer = new Customer("CUST001", "测试客户", CustomerType.REGULAR_CUSTOMER);
        testCustomer.setId(1L);
        testCustomer.setContactPhone("13800138000");
        testCustomer.setContactEmail("test@example.com");
        testCustomer.setCreditLevel(CreditLevel.C);

        // 创建测试逾期账户
        testOverdueAccount = new OverdueAccount();
        testOverdueAccount.setId(1L);
        testOverdueAccount.setCustomer(testCustomer);
        testOverdueAccount.setOrderNumber("ORDER001");
        testOverdueAccount.setOrderAmount(new BigDecimal("10000.00"));
        testOverdueAccount.setOverdueAmount(new BigDecimal("5000.00"));
        testOverdueAccount.setOverdueDays(10);
        testOverdueAccount.setDueDate(LocalDate.now().minusDays(10));

        // 创建测试催收任务
        testCollectionTask = new CollectionTask(testCustomer, testOverdueAccount, 
                                              CollectionStage.SALES_FOLLOW_UP, "SALES001");
        testCollectionTask.setId(1L);
        testCollectionTask.setStatus(CollectionStatus.PENDING);
        testCollectionTask.setCreatedAt(LocalDateTime.now().minusHours(1)); // 设置创建时间
    }

    @Test
    void testGenerateDailyFollowUpList() {
        // 准备测试数据
        LocalDate testDate = LocalDate.now();
        List<CollectionTask> mockTasks = Arrays.asList(testCollectionTask);

        when(collectionTaskRepository.findByStageAndStatusAndDate(
                CollectionStage.SALES_FOLLOW_UP, CollectionStatus.PENDING, testDate))
                .thenReturn(mockTasks);
        when(weChatNotificationService.sendNotification(any())).thenReturn(true);

        // 执行测试
        List<DailyFollowUpListResponse> result = salesCollaborationService.generateDailyFollowUpList(testDate);

        // 验证结果
        assertNotNull(result);
        assertEquals(1, result.size());

        DailyFollowUpListResponse followUpList = result.get(0);
        assertEquals(testDate, followUpList.getFollowUpDate());
        assertEquals("SALES001", followUpList.getSalesRepId());
        assertEquals(1, followUpList.getTotalTasks());
        assertEquals(1, followUpList.getPendingTasks());
        assertEquals(new BigDecimal("5000.00"), followUpList.getTotalOverdueAmount());

        // 验证任务项
        assertNotNull(followUpList.getTasks());
        assertEquals(1, followUpList.getTasks().size());

        DailyFollowUpListResponse.FollowUpTaskItem taskItem = followUpList.getTasks().get(0);
        assertEquals(testCollectionTask.getId(), taskItem.getTaskId());
        assertEquals(testCustomer.getId(), taskItem.getCustomerId());
        assertEquals(testCustomer.getCustomerCode(), taskItem.getCustomerCode());
        assertEquals(testCustomer.getCustomerName(), taskItem.getCustomerName());
        assertEquals(testOverdueAccount.getOrderNumber(), taskItem.getOrderNumber());
        assertEquals(testOverdueAccount.getOverdueAmount(), taskItem.getOverdueAmount());
        assertEquals(testOverdueAccount.getOverdueDays(), taskItem.getOverdueDays());

        // 验证微信通知发送
        verify(weChatNotificationService, times(1)).sendNotification(any());
    }

    @Test
    void testProcessSalesFollowUp_Success() {
        // 准备测试数据
        SalesFollowUpRequest request = new SalesFollowUpRequest();
        request.setTaskId(1L);
        request.setSalesRepId("SALES001");
        request.setFollowUpResult("客户承诺3天内付款");
        request.setNotes("客户态度良好，有付款意愿");
        request.setIsResolved(false);
        request.setNextFollowUpDate(LocalDateTime.now().plusDays(3));

        when(collectionTaskRepository.findById(1L)).thenReturn(Optional.of(testCollectionTask));
        when(collectionTaskRepository.save(any(CollectionTask.class))).thenReturn(testCollectionTask);

        // 执行测试
        assertDoesNotThrow(() -> salesCollaborationService.processSalesFollowUp(request));

        // 验证任务状态更新
        assertEquals(CollectionStatus.IN_PROGRESS, testCollectionTask.getStatus());
        assertEquals(request.getNotes(), testCollectionTask.getNotes());
        assertEquals("SALES001", testCollectionTask.getUpdatedBy());

        // 验证活动记录添加
        verify(collectionTaskRepository, times(1)).save(testCollectionTask);
    }

    @Test
    void testProcessSalesFollowUp_TaskResolved() {
        // 准备测试数据
        SalesFollowUpRequest request = new SalesFollowUpRequest();
        request.setTaskId(1L);
        request.setSalesRepId("SALES001");
        request.setFollowUpResult("客户已付款");
        request.setIsResolved(true);

        when(collectionTaskRepository.findById(1L)).thenReturn(Optional.of(testCollectionTask));
        when(collectionTaskRepository.save(any(CollectionTask.class))).thenReturn(testCollectionTask);

        // 执行测试
        assertDoesNotThrow(() -> salesCollaborationService.processSalesFollowUp(request));

        // 验证任务完成
        assertEquals(CollectionStatus.COMPLETED, testCollectionTask.getStatus());
        assertFalse(testCollectionTask.getIsActive());
    }

    @Test
    void testProcessSalesFollowUp_TaskNotFound() {
        // 准备测试数据
        SalesFollowUpRequest request = new SalesFollowUpRequest();
        request.setTaskId(999L);
        request.setSalesRepId("SALES001");
        request.setFollowUpResult("测试结果");

        when(collectionTaskRepository.findById(999L)).thenReturn(Optional.empty());

        // 执行测试并验证异常
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> salesCollaborationService.processSalesFollowUp(request)
        );

        assertEquals("催收任务不存在: 999", exception.getMessage());
    }

    @Test
    void testProcessSalesFollowUp_UnauthorizedSalesRep() {
        // 准备测试数据
        SalesFollowUpRequest request = new SalesFollowUpRequest();
        request.setTaskId(1L);
        request.setSalesRepId("SALES002"); // 不同的销售代表
        request.setFollowUpResult("测试结果");

        when(collectionTaskRepository.findById(1L)).thenReturn(Optional.of(testCollectionTask));

        // 执行测试并验证异常
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> salesCollaborationService.processSalesFollowUp(request)
        );

        assertEquals("无权限处理此任务", exception.getMessage());
    }

    @Test
    void testGetFollowUpListBySalesRep() {
        // 准备测试数据
        LocalDate testDate = LocalDate.now();
        String salesRepId = "SALES001";
        List<CollectionTask> mockTasks = Arrays.asList(testCollectionTask);

        when(collectionTaskRepository.findByAssignedToAndStageAndDate(
                salesRepId, CollectionStage.SALES_FOLLOW_UP, testDate))
                .thenReturn(mockTasks);

        // 执行测试
        DailyFollowUpListResponse result = salesCollaborationService.getFollowUpListBySalesRep(salesRepId, testDate);

        // 验证结果
        assertNotNull(result);
        assertEquals(testDate, result.getFollowUpDate());
        assertEquals(salesRepId, result.getSalesRepId());
        assertEquals(1, result.getTotalTasks());
        assertEquals(1, result.getPendingTasks());
        assertEquals(new BigDecimal("5000.00"), result.getTotalOverdueAmount());
    }

    @Test
    void testCheckOverdueFollowUps() {
        // 准备测试数据
        List<CollectionTask> overdueTasks = Arrays.asList(testCollectionTask);

        when(collectionTaskRepository.findSalesTasksWithoutRecentActivity(
                eq(CollectionStage.SALES_FOLLOW_UP), any(LocalDateTime.class)))
                .thenReturn(overdueTasks);
        when(weChatNotificationService.sendNotification(any())).thenReturn(true);

        // 执行测试
        assertDoesNotThrow(() -> salesCollaborationService.checkOverdueFollowUps());

        // 验证微信通知发送
        verify(weChatNotificationService, atLeastOnce()).sendNotification(any());
    }

    @Test
    void testCreateFollowUpTaskItem() {
        // 测试跟进任务项创建
        DailyFollowUpListResponse.FollowUpTaskItem item = 
                new DailyFollowUpListResponse.FollowUpTaskItem(
                        1L, 1L, "CUST001", "测试客户", "ORDER001", 
                        new BigDecimal("15000.00"), 12
                );

        // 验证紧急标识
        assertTrue(item.getIsUrgent()); // 逾期天数>10或金额>10000

        // 测试非紧急情况
        DailyFollowUpListResponse.FollowUpTaskItem normalItem = 
                new DailyFollowUpListResponse.FollowUpTaskItem(
                        2L, 2L, "CUST002", "普通客户", "ORDER002", 
                        new BigDecimal("5000.00"), 5
                );

        assertFalse(normalItem.getIsUrgent());
    }

    @Test
    void testFollowUpListStatistics() {
        // 创建多个测试任务
        CollectionTask task2 = new CollectionTask(testCustomer, testOverdueAccount, 
                                                 CollectionStage.SALES_FOLLOW_UP, "SALES001");
        task2.setId(2L);
        task2.setStatus(CollectionStatus.IN_PROGRESS);
        task2.setOverdueAmount(new BigDecimal("3000.00"));
        task2.setCreatedAt(LocalDateTime.now().minusHours(2)); // 设置创建时间

        List<CollectionTask> tasks = Arrays.asList(testCollectionTask, task2);
        LocalDate testDate = LocalDate.now();

        when(collectionTaskRepository.findByStageAndStatusAndDate(
                CollectionStage.SALES_FOLLOW_UP, CollectionStatus.PENDING, testDate))
                .thenReturn(tasks);
        when(weChatNotificationService.sendNotification(any())).thenReturn(true);

        // 执行测试
        List<DailyFollowUpListResponse> result = salesCollaborationService.generateDailyFollowUpList(testDate);

        // 验证统计信息
        assertNotNull(result);
        assertEquals(1, result.size());

        DailyFollowUpListResponse followUpList = result.get(0);
        assertEquals(2, followUpList.getTotalTasks());
        assertEquals(new BigDecimal("8000.00"), followUpList.getTotalOverdueAmount());
    }

    @Test
    void testWeChatNotificationIntegration() {
        // 测试企业微信通知集成
        LocalDate testDate = LocalDate.now();
        List<CollectionTask> mockTasks = Arrays.asList(testCollectionTask);

        when(collectionTaskRepository.findByStageAndStatusAndDate(
                CollectionStage.SALES_FOLLOW_UP, CollectionStatus.PENDING, testDate))
                .thenReturn(mockTasks);
        when(weChatNotificationService.sendNotification(any())).thenReturn(true);

        // 执行测试
        salesCollaborationService.generateDailyFollowUpList(testDate);

        // 验证通知发送
        verify(weChatNotificationService, times(1)).sendNotification(argThat(request -> 
                request.getToUser().equals("SALES001") && 
                request.getMsgType().equals("text") &&
                request.getContent().contains("每日催收跟进清单")
        ));
    }
}