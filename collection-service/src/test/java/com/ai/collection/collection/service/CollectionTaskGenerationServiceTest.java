package com.ai.collection.collection.service;

import com.ai.collection.collection.repository.CollectionTaskRepository;
import com.ai.collection.common.entity.CollectionTask;
import com.ai.collection.common.entity.Customer;
import com.ai.collection.common.entity.OverdueAccount;
import com.ai.collection.common.enums.CollectionStage;
import com.ai.collection.common.enums.CollectionStatus;
import com.ai.collection.common.enums.CreditLevel;
import com.ai.collection.common.enums.CustomerType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 催收任务生成服务测试类
 */
@ExtendWith(MockitoExtension.class)
class CollectionTaskGenerationServiceTest {

    @Mock
    private CollectionTaskRepository collectionTaskRepository;

    @Mock
    private CollectionStageEvaluationService stageEvaluationService;

    @Mock
    private CollectionTaskAssignmentService assignmentService;

    @InjectMocks
    private CollectionTaskGenerationService taskGenerationService;

    private Customer testCustomer;
    private OverdueAccount testOverdueAccount;
    private CollectionTask testCollectionTask;

    @BeforeEach
    void setUp() {
        // 创建测试客户
        testCustomer = new Customer("CUST001", "测试客户", CustomerType.REGULAR_CUSTOMER);
        testCustomer.setId(1L);
        testCustomer.setCreditLevel(CreditLevel.C);

        // 创建测试逾期账户
        testOverdueAccount = new OverdueAccount(
                testCustomer,
                "ORDER001",
                new BigDecimal("10000"),
                new BigDecimal("8000"),
                LocalDate.now().minusDays(20),
                20
        );
        testOverdueAccount.setId(1L);

        // 创建测试催收任务
        testCollectionTask = new CollectionTask(
                testCustomer,
                testOverdueAccount,
                CollectionStage.AUTOMATED_NOTIFICATION,
                "张催收"
        );
        testCollectionTask.setId(1L);
        testCollectionTask.setCreatedAt(LocalDateTime.now().minusHours(1)); // 设置创建时间
    }

    @Test
    void testGenerateCollectionTaskIfNeeded_NewTask() {
        // 准备测试数据
        when(collectionTaskRepository.findActiveByOverdueAccountId(testOverdueAccount.getId()))
                .thenReturn(Optional.empty());
        when(stageEvaluationService.determineCollectionStage(testOverdueAccount))
                .thenReturn(CollectionStage.AUTOMATED_NOTIFICATION);
        when(assignmentService.assignCollectionTask(testOverdueAccount, CollectionStage.AUTOMATED_NOTIFICATION))
                .thenReturn("张催收");
        when(collectionTaskRepository.save(any(CollectionTask.class)))
                .thenReturn(testCollectionTask);

        // 执行测试
        CollectionTask result = taskGenerationService.generateCollectionTaskIfNeeded(testOverdueAccount);

        // 验证结果
        assertNotNull(result);
        assertEquals(testCollectionTask.getId(), result.getId());
        verify(collectionTaskRepository).findActiveByOverdueAccountId(testOverdueAccount.getId());
        verify(stageEvaluationService).determineCollectionStage(testOverdueAccount);
        verify(assignmentService).assignCollectionTask(testOverdueAccount, CollectionStage.AUTOMATED_NOTIFICATION);
        verify(collectionTaskRepository).save(any(CollectionTask.class));
    }

    @Test
    void testGenerateCollectionTaskIfNeeded_ExistingTask() {
        // 准备测试数据
        when(collectionTaskRepository.findActiveByOverdueAccountId(testOverdueAccount.getId()))
                .thenReturn(Optional.of(testCollectionTask));
        when(stageEvaluationService.determineCollectionStage(testOverdueAccount))
                .thenReturn(CollectionStage.AUTOMATED_NOTIFICATION);
        when(collectionTaskRepository.save(any(CollectionTask.class)))
                .thenReturn(testCollectionTask);

        // 执行测试
        CollectionTask result = taskGenerationService.generateCollectionTaskIfNeeded(testOverdueAccount);

        // 验证结果
        assertNotNull(result);
        verify(collectionTaskRepository).findActiveByOverdueAccountId(testOverdueAccount.getId());
        verify(collectionTaskRepository).save(any(CollectionTask.class));
    }

    @Test
    void testGenerateCollectionTaskIfNeeded_WhitelistedCustomer() {
        // 设置客户为白名单
        testCustomer.setWhitelistStatus(mock(com.ai.collection.common.entity.WhitelistStatus.class));
        when(testCustomer.isWhitelisted()).thenReturn(true);

        when(collectionTaskRepository.findActiveByOverdueAccountId(testOverdueAccount.getId()))
                .thenReturn(Optional.empty());

        // 执行测试
        CollectionTask result = taskGenerationService.generateCollectionTaskIfNeeded(testOverdueAccount);

        // 验证结果
        assertNull(result);
        verify(collectionTaskRepository).findActiveByOverdueAccountId(testOverdueAccount.getId());
        verify(collectionTaskRepository, never()).save(any(CollectionTask.class));
    }

    @Test
    void testGenerateCollectionTaskIfNeeded_DoesNotNeedCollection() {
        // 设置逾期账户不需要催收
        OverdueAccount smallAmountAccount = new OverdueAccount(
                testCustomer,
                "ORDER002",
                new BigDecimal("500"),
                new BigDecimal("500"),
                LocalDate.now().minusDays(5),
                5
        );

        when(collectionTaskRepository.findActiveByOverdueAccountId(smallAmountAccount.getId()))
                .thenReturn(Optional.empty());

        // 执行测试
        CollectionTask result = taskGenerationService.generateCollectionTaskIfNeeded(smallAmountAccount);

        // 验证结果
        assertNull(result);
        verify(collectionTaskRepository).findActiveByOverdueAccountId(smallAmountAccount.getId());
        verify(collectionTaskRepository, never()).save(any(CollectionTask.class));
    }

    @Test
    void testPauseCollectionTask() {
        // 准备测试数据
        Long taskId = 1L;
        String reason = "客户要求暂停";
        LocalDateTime pauseUntil = LocalDateTime.now().plusDays(7);
        String operatorId = "OPERATOR001";

        testCollectionTask.setStatus(CollectionStatus.PENDING);

        when(collectionTaskRepository.findById(taskId))
                .thenReturn(Optional.of(testCollectionTask));
        when(collectionTaskRepository.save(any(CollectionTask.class)))
                .thenReturn(testCollectionTask);

        // 执行测试
        assertDoesNotThrow(() -> taskGenerationService.pauseCollectionTask(taskId, reason, pauseUntil, operatorId));

        // 验证结果
        assertEquals(CollectionStatus.PAUSED, testCollectionTask.getStatus());
        assertEquals(reason, testCollectionTask.getPauseReason());
        assertEquals(pauseUntil, testCollectionTask.getPauseUntil());
        verify(collectionTaskRepository).findById(taskId);
        verify(collectionTaskRepository).save(testCollectionTask);
    }

    @Test
    void testPauseCollectionTask_TaskNotFound() {
        // 准备测试数据
        Long taskId = 999L;
        String reason = "测试原因";
        LocalDateTime pauseUntil = LocalDateTime.now().plusDays(7);
        String operatorId = "OPERATOR001";

        when(collectionTaskRepository.findById(taskId))
                .thenReturn(Optional.empty());

        // 执行测试并验证异常
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
                taskGenerationService.pauseCollectionTask(taskId, reason, pauseUntil, operatorId));

        assertEquals("催收任务不存在: " + taskId, exception.getMessage());
        verify(collectionTaskRepository).findById(taskId);
        verify(collectionTaskRepository, never()).save(any(CollectionTask.class));
    }

    @Test
    void testResumeCollectionTask() {
        // 准备测试数据
        Long taskId = 1L;
        String operatorId = "OPERATOR001";

        testCollectionTask.setStatus(CollectionStatus.PAUSED);

        when(collectionTaskRepository.findById(taskId))
                .thenReturn(Optional.of(testCollectionTask));
        when(collectionTaskRepository.save(any(CollectionTask.class)))
                .thenReturn(testCollectionTask);

        // 执行测试
        assertDoesNotThrow(() -> taskGenerationService.resumeCollectionTask(taskId, operatorId));

        // 验证结果
        assertEquals(CollectionStatus.PENDING, testCollectionTask.getStatus());
        assertNull(testCollectionTask.getPauseReason());
        assertNull(testCollectionTask.getPauseUntil());
        verify(collectionTaskRepository).findById(taskId);
        verify(collectionTaskRepository).save(testCollectionTask);
    }

    @Test
    void testCompleteCollectionTask() {
        // 准备测试数据
        Long taskId = 1L;
        String result = "客户已付款";
        String operatorId = "OPERATOR001";

        testCollectionTask.setStatus(CollectionStatus.IN_PROGRESS);

        when(collectionTaskRepository.findById(taskId))
                .thenReturn(Optional.of(testCollectionTask));
        when(collectionTaskRepository.save(any(CollectionTask.class)))
                .thenReturn(testCollectionTask);

        // 执行测试
        assertDoesNotThrow(() -> taskGenerationService.completeCollectionTask(taskId, result, operatorId));

        // 验证结果
        assertEquals(CollectionStatus.COMPLETED, testCollectionTask.getStatus());
        assertFalse(testCollectionTask.getIsActive());
        verify(collectionTaskRepository).findById(taskId);
        verify(collectionTaskRepository).save(testCollectionTask);
    }

    @Test
    void testBatchGenerateCollectionTasks() {
        // 准备测试数据
        java.util.List<OverdueAccount> overdueAccounts = java.util.Arrays.asList(testOverdueAccount);

        when(collectionTaskRepository.findActiveByOverdueAccountId(testOverdueAccount.getId()))
                .thenReturn(Optional.empty());
        when(stageEvaluationService.determineCollectionStage(testOverdueAccount))
                .thenReturn(CollectionStage.AUTOMATED_NOTIFICATION);
        when(assignmentService.assignCollectionTask(testOverdueAccount, CollectionStage.AUTOMATED_NOTIFICATION))
                .thenReturn("张催收");
        when(collectionTaskRepository.save(any(CollectionTask.class)))
                .thenReturn(testCollectionTask);

        // 执行测试
        assertDoesNotThrow(() -> taskGenerationService.batchGenerateCollectionTasks(overdueAccounts));

        // 验证调用
        verify(collectionTaskRepository).findActiveByOverdueAccountId(testOverdueAccount.getId());
        verify(stageEvaluationService).determineCollectionStage(testOverdueAccount);
        verify(assignmentService).assignCollectionTask(testOverdueAccount, CollectionStage.AUTOMATED_NOTIFICATION);
        verify(collectionTaskRepository).save(any(CollectionTask.class));
    }
}