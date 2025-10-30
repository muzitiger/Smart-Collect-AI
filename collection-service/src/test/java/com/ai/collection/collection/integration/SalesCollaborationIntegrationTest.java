package com.ai.collection.collection.integration;

import com.ai.collection.collection.dto.DailyFollowUpListResponse;
import com.ai.collection.collection.dto.SalesFollowUpRequest;
import com.ai.collection.collection.service.SalesCollaborationService;
import com.ai.collection.collection.repository.CollectionTaskRepository;
import com.ai.collection.collection.repository.CollectionActivityRepository;
import com.ai.collection.common.entity.CollectionTask;
import com.ai.collection.common.entity.Customer;
import com.ai.collection.common.entity.OverdueAccount;
import com.ai.collection.common.enums.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 销售协同催收集成测试
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class SalesCollaborationIntegrationTest {

    @Autowired
    private SalesCollaborationService salesCollaborationService;

    @Autowired
    private CollectionTaskRepository collectionTaskRepository;

    @Autowired
    private CollectionActivityRepository collectionActivityRepository;

    private Customer testCustomer;
    private OverdueAccount testOverdueAccount;
    private CollectionTask testCollectionTask;

    @BeforeEach
    void setUp() {
        // 创建测试客户
        testCustomer = new Customer("CUST001", "集成测试客户", CustomerType.REGULAR_CUSTOMER);
        testCustomer.setContactPhone("13800138001");
        testCustomer.setContactEmail("integration@test.com");
        testCustomer.setCreditLevel(CreditLevel.C);

        // 创建测试逾期账户
        testOverdueAccount = new OverdueAccount();
        testOverdueAccount.setCustomer(testCustomer);
        testOverdueAccount.setOrderNumber("INT_ORDER001");
        testOverdueAccount.setOrderAmount(new BigDecimal("20000.00"));
        testOverdueAccount.setOverdueAmount(new BigDecimal("8000.00"));
        testOverdueAccount.setOverdueDays(8);
        testOverdueAccount.setDueDate(LocalDate.now().minusDays(8));
        testOverdueAccount.setIsActive(true);

        // 创建测试催收任务
        testCollectionTask = new CollectionTask(testCustomer, testOverdueAccount, 
                                              CollectionStage.SALES_FOLLOW_UP, "SALES_INT001");
        testCollectionTask.setStatus(CollectionStatus.PENDING);
        testCollectionTask.setDescription("集成测试催收任务");
        testCollectionTask.setCreatedBy("SYSTEM");
    }

    @Test
    void testCompleteWorkflow_DailyFollowUpGeneration() {
        // 保存测试数据
        CollectionTask savedTask = collectionTaskRepository.save(testCollectionTask);
        assertNotNull(savedTask.getId());

        // 生成每日跟进清单
        LocalDate today = LocalDate.now();
        List<DailyFollowUpListResponse> followUpLists = 
                salesCollaborationService.generateDailyFollowUpList(today);

        // 验证生成结果
        assertNotNull(followUpLists);
        assertTrue(followUpLists.size() > 0);

        // 查找我们的测试任务
        DailyFollowUpListResponse targetList = followUpLists.stream()
                .filter(list -> "SALES_INT001".equals(list.getSalesRepId()))
                .findFirst()
                .orElse(null);

        assertNotNull(targetList, "应该找到销售代表SALES_INT001的跟进清单");
        assertEquals(today, targetList.getFollowUpDate());
        assertEquals("SALES_INT001", targetList.getSalesRepId());
        assertTrue(targetList.getTotalTasks() >= 1);
        assertTrue(targetList.getTotalOverdueAmount().compareTo(BigDecimal.ZERO) > 0);

        // 验证任务项详情
        assertNotNull(targetList.getTasks());
        DailyFollowUpListResponse.FollowUpTaskItem taskItem = targetList.getTasks().stream()
                .filter(item -> savedTask.getId().equals(item.getTaskId()))
                .findFirst()
                .orElse(null);

        assertNotNull(taskItem, "应该找到对应的任务项");
        assertEquals(testCustomer.getCustomerCode(), taskItem.getCustomerCode());
        assertEquals(testCustomer.getCustomerName(), taskItem.getCustomerName());
        assertEquals(testOverdueAccount.getOrderNumber(), taskItem.getOrderNumber());
        assertEquals(testOverdueAccount.getOverdueAmount(), taskItem.getOverdueAmount());
        assertEquals(testOverdueAccount.getOverdueDays(), taskItem.getOverdueDays());
    }

    @Test
    void testCompleteWorkflow_SalesFollowUpProcess() {
        // 保存测试数据
        CollectionTask savedTask = collectionTaskRepository.save(testCollectionTask);

        // 模拟销售跟进反馈
        SalesFollowUpRequest followUpRequest = new SalesFollowUpRequest();
        followUpRequest.setTaskId(savedTask.getId());
        followUpRequest.setSalesRepId("SALES_INT001");
        followUpRequest.setFollowUpResult("已联系客户，客户承诺本周内付款");
        followUpRequest.setNotes("客户财务部门正在处理付款流程");
        followUpRequest.setCustomerResponse("客户表示理解，会尽快安排付款");
        followUpRequest.setIsResolved(false);
        followUpRequest.setNextFollowUpDate(LocalDateTime.now().plusDays(2));

        // 处理跟进反馈
        assertDoesNotThrow(() -> salesCollaborationService.processSalesFollowUp(followUpRequest));

        // 验证任务状态更新
        CollectionTask updatedTask = collectionTaskRepository.findById(savedTask.getId()).orElse(null);
        assertNotNull(updatedTask);
        assertEquals(CollectionStatus.IN_PROGRESS, updatedTask.getStatus());
        assertEquals(followUpRequest.getNotes(), updatedTask.getNotes());
        assertEquals("SALES_INT001", updatedTask.getUpdatedBy());
        assertTrue(updatedTask.getIsActive());

        // 验证活动记录
        List<com.ai.collection.common.entity.CollectionActivity> activities = 
                collectionActivityRepository.findByCollectionTaskId(savedTask.getId());
        
        assertTrue(activities.size() > 0);
        
        com.ai.collection.common.entity.CollectionActivity followUpActivity = activities.stream()
                .filter(activity -> CollectionActivityType.SALES_FOLLOW_UP.equals(activity.getActivityType()))
                .findFirst()
                .orElse(null);

        assertNotNull(followUpActivity, "应该有销售跟进活动记录");
        assertEquals("SALES_INT001", followUpActivity.getPerformedBy());
        assertEquals(followUpRequest.getFollowUpResult(), followUpActivity.getDescription());
        assertEquals(followUpRequest.getNotes(), followUpActivity.getNotes());
        assertEquals(followUpRequest.getCustomerResponse(), followUpActivity.getCustomerResponse());
        assertEquals("SUCCESS", followUpActivity.getResult());
    }

    @Test
    void testCompleteWorkflow_TaskResolution() {
        // 保存测试数据
        CollectionTask savedTask = collectionTaskRepository.save(testCollectionTask);

        // 模拟问题解决的跟进反馈
        SalesFollowUpRequest resolveRequest = new SalesFollowUpRequest();
        resolveRequest.setTaskId(savedTask.getId());
        resolveRequest.setSalesRepId("SALES_INT001");
        resolveRequest.setFollowUpResult("客户已全额付款，问题解决");
        resolveRequest.setNotes("收到银行转账凭证，金额核实无误");
        resolveRequest.setIsResolved(true);

        // 处理跟进反馈
        assertDoesNotThrow(() -> salesCollaborationService.processSalesFollowUp(resolveRequest));

        // 验证任务完成
        CollectionTask resolvedTask = collectionTaskRepository.findById(savedTask.getId()).orElse(null);
        assertNotNull(resolvedTask);
        assertEquals(CollectionStatus.COMPLETED, resolvedTask.getStatus());
        assertFalse(resolvedTask.getIsActive());

        // 验证活动记录包含解决标识
        List<com.ai.collection.common.entity.CollectionActivity> activities = 
                collectionActivityRepository.findByCollectionTaskId(savedTask.getId());
        
        com.ai.collection.common.entity.CollectionActivity resolveActivity = activities.stream()
                .filter(activity -> CollectionActivityType.SALES_FOLLOW_UP.equals(activity.getActivityType()))
                .findFirst()
                .orElse(null);

        assertNotNull(resolveActivity);
        assertTrue(resolveActivity.getDescription().contains("问题已解决"));
    }

    @Test
    void testGetSalesRepFollowUpList() {
        // 保存测试数据
        collectionTaskRepository.save(testCollectionTask);

        // 获取指定销售代表的跟进清单
        LocalDate today = LocalDate.now();
        DailyFollowUpListResponse followUpList = 
                salesCollaborationService.getFollowUpListBySalesRep("SALES_INT001", today);

        // 验证结果
        assertNotNull(followUpList);
        assertEquals(today, followUpList.getFollowUpDate());
        assertEquals("SALES_INT001", followUpList.getSalesRepId());
        assertTrue(followUpList.getTotalTasks() >= 1);
        assertTrue(followUpList.getPendingTasks() >= 1);
        assertTrue(followUpList.getTotalOverdueAmount().compareTo(BigDecimal.ZERO) > 0);

        // 验证任务列表
        assertNotNull(followUpList.getTasks());
        assertTrue(followUpList.getTasks().size() >= 1);
    }

    @Test
    void testMultipleSalesRepsWorkflow() {
        // 创建多个销售代表的任务
        CollectionTask task1 = new CollectionTask(testCustomer, testOverdueAccount, 
                                                 CollectionStage.SALES_FOLLOW_UP, "SALES_A");
        task1.setStatus(CollectionStatus.PENDING);

        Customer customer2 = new Customer("CUST002", "客户2", CustomerType.REGULAR_CUSTOMER);
        OverdueAccount account2 = new OverdueAccount();
        account2.setCustomer(customer2);
        account2.setOrderNumber("ORDER002");
        account2.setOverdueAmount(new BigDecimal("5000.00"));
        account2.setOverdueDays(5);

        CollectionTask task2 = new CollectionTask(customer2, account2, 
                                                 CollectionStage.SALES_FOLLOW_UP, "SALES_B");
        task2.setStatus(CollectionStatus.PENDING);

        // 保存任务
        collectionTaskRepository.save(task1);
        collectionTaskRepository.save(task2);

        // 生成每日跟进清单
        LocalDate today = LocalDate.now();
        List<DailyFollowUpListResponse> followUpLists = 
                salesCollaborationService.generateDailyFollowUpList(today);

        // 验证多个销售代表都有清单
        assertNotNull(followUpLists);
        assertTrue(followUpLists.size() >= 2);

        // 验证每个销售代表的清单
        boolean foundSalesA = followUpLists.stream()
                .anyMatch(list -> "SALES_A".equals(list.getSalesRepId()));
        boolean foundSalesB = followUpLists.stream()
                .anyMatch(list -> "SALES_B".equals(list.getSalesRepId()));

        assertTrue(foundSalesA, "应该找到SALES_A的跟进清单");
        assertTrue(foundSalesB, "应该找到SALES_B的跟进清单");
    }

    @Test
    void testOverdueFollowUpDetection() {
        // 创建一个较早创建的任务（模拟超时未跟进）
        CollectionTask overdueTask = new CollectionTask(testCustomer, testOverdueAccount, 
                                                       CollectionStage.SALES_FOLLOW_UP, "SALES_OVERDUE");
        overdueTask.setStatus(CollectionStatus.PENDING);
        overdueTask.setCreatedAt(LocalDateTime.now().minusHours(30)); // 30小时前创建
        
        collectionTaskRepository.save(overdueTask);

        // 执行超时检查
        assertDoesNotThrow(() -> salesCollaborationService.checkOverdueFollowUps());

        // 注意：由于这是集成测试，微信通知可能不会真正发送
        // 但方法应该能正常执行而不抛出异常
    }

    @Test
    void testTaskPriorityAndUrgency() {
        // 创建高金额任务（应该标记为紧急）
        OverdueAccount highAmountAccount = new OverdueAccount();
        highAmountAccount.setCustomer(testCustomer);
        highAmountAccount.setOrderNumber("HIGH_AMOUNT_ORDER");
        highAmountAccount.setOverdueAmount(new BigDecimal("50000.00"));
        highAmountAccount.setOverdueDays(5);

        CollectionTask highAmountTask = new CollectionTask(testCustomer, highAmountAccount, 
                                                          CollectionStage.SALES_FOLLOW_UP, "SALES_HIGH");
        collectionTaskRepository.save(highAmountTask);

        // 获取跟进清单
        LocalDate today = LocalDate.now();
        DailyFollowUpListResponse followUpList = 
                salesCollaborationService.getFollowUpListBySalesRep("SALES_HIGH", today);

        // 验证紧急标识
        assertNotNull(followUpList.getTasks());
        DailyFollowUpListResponse.FollowUpTaskItem taskItem = followUpList.getTasks().get(0);
        assertTrue(taskItem.getIsUrgent(), "高金额任务应该标记为紧急");
    }
}