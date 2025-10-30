package com.ai.collection.collection.integration;

import com.ai.collection.collection.CollectionTestConfiguration;
import com.ai.collection.collection.service.CollectionTaskGenerationService;
import com.ai.collection.collection.service.OverdueDetectionService;
import com.ai.collection.collection.repository.CollectionTaskRepository;
import com.ai.collection.collection.repository.OverdueAccountRepository;
import com.ai.collection.common.entity.CollectionTask;
import com.ai.collection.common.entity.Customer;
import com.ai.collection.common.entity.OverdueAccount;
import com.ai.collection.common.enums.CollectionStage;
import com.ai.collection.common.enums.CreditLevel;
import com.ai.collection.common.enums.CustomerType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 催收触发条件集成测试
 * 验证需求3和需求4中定义的催收触发条件
 */
@DataJpaTest
@Import(CollectionTestConfiguration.class)
@ActiveProfiles("test")
class CollectionTriggerConditionsTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private OverdueAccountRepository overdueAccountRepository;

    @Autowired
    private CollectionTaskRepository collectionTaskRepository;

    private OverdueDetectionService overdueDetectionService;
    private CollectionTaskGenerationService taskGenerationService;

    private Customer testCustomer;

    @BeforeEach
    void setUp() {
        // 创建测试客户
        testCustomer = new Customer("CUST001", "测试客户", CustomerType.REGULAR_CUSTOMER);
        testCustomer.setCreditLevel(CreditLevel.C);
        testCustomer = entityManager.persistAndFlush(testCustomer);

        // 初始化服务（在实际应用中会通过依赖注入）
        overdueDetectionService = new OverdueDetectionService();
        taskGenerationService = new CollectionTaskGenerationService();
    }

    @Test
    void testCollectionTriggerCondition_Stage1_1to15Days_1000Yuan() {
        // 需求3: 当客户付款逾期1-15天且金额≥1000元时，系统应向指定销售代表发送每日跟进提醒
        
        // 创建符合第一阶段条件的逾期账户
        OverdueAccount overdueAccount = new OverdueAccount(
                testCustomer,
                "ORDER001",
                new BigDecimal("5000"),
                new BigDecimal("1500"), // 逾期金额1500元，≥1000元
                LocalDate.now().minusDays(10), // 逾期10天，在1-15天范围内
                10
        );
        overdueAccount = entityManager.persistAndFlush(overdueAccount);

        // 验证账户需要催收
        assertTrue(overdueAccount.needsCollection(), "逾期10天、金额1500元的账户应该需要催收");

        // 查找需要催收的账户
        List<OverdueAccount> needsCollection = overdueAccountRepository.findAccountsNeedingCollection(
                new BigDecimal("1000"),
                new BigDecimal("5000"),
                new BigDecimal("10000"),
                new BigDecimal("50000")
        );

        // 验证结果
        assertFalse(needsCollection.isEmpty(), "应该找到需要催收的账户");
        assertTrue(needsCollection.contains(overdueAccount), "应该包含测试的逾期账户");
    }

    @Test
    void testCollectionTriggerCondition_Stage2_16to30Days_5000Yuan() {
        // 需求3: 当客户逾期16-30天且金额≥5000元时，系统应自动发送短信和邮件通知
        
        // 创建符合第二阶段条件的逾期账户
        OverdueAccount overdueAccount = new OverdueAccount(
                testCustomer,
                "ORDER002",
                new BigDecimal("10000"),
                new BigDecimal("6000"), // 逾期金额6000元，≥5000元
                LocalDate.now().minusDays(25), // 逾期25天，在16-30天范围内
                25
        );
        overdueAccount = entityManager.persistAndFlush(overdueAccount);

        // 验证账户需要催收
        assertTrue(overdueAccount.needsCollection(), "逾期25天、金额6000元的账户应该需要催收");

        // 查找指定天数范围内的账户
        List<OverdueAccount> stage2Accounts = overdueAccountRepository.findByOverdueDaysRangeAndMinAmount(
                16, 30, new BigDecimal("5000")
        );

        // 验证结果
        assertFalse(stage2Accounts.isEmpty(), "应该找到第二阶段的催收账户");
        assertTrue(stage2Accounts.contains(overdueAccount), "应该包含测试的逾期账户");
    }

    @Test
    void testCollectionTriggerCondition_Stage3_31to60Days_10000Yuan() {
        // 需求3: 当客户逾期31-60天且金额≥10000元时，系统应启动AI语音外呼催收
        
        // 创建符合第三阶段条件的逾期账户
        OverdueAccount overdueAccount = new OverdueAccount(
                testCustomer,
                "ORDER003",
                new BigDecimal("20000"),
                new BigDecimal("15000"), // 逾期金额15000元，≥10000元
                LocalDate.now().minusDays(45), // 逾期45天，在31-60天范围内
                45
        );
        overdueAccount = entityManager.persistAndFlush(overdueAccount);

        // 验证账户需要催收
        assertTrue(overdueAccount.needsCollection(), "逾期45天、金额15000元的账户应该需要催收");

        // 查找指定天数范围内的账户
        List<OverdueAccount> stage3Accounts = overdueAccountRepository.findByOverdueDaysRangeAndMinAmount(
                31, 60, new BigDecimal("10000")
        );

        // 验证结果
        assertFalse(stage3Accounts.isEmpty(), "应该找到第三阶段的催收账户");
        assertTrue(stage3Accounts.contains(overdueAccount), "应该包含测试的逾期账户");
    }

    @Test
    void testCollectionTriggerCondition_Stage4_Over60Days_50000Yuan() {
        // 需求4: 当客户逾期>60天且金额≥50000元时，系统应自动生成律师函模板
        
        // 创建符合第四阶段条件的逾期账户
        OverdueAccount overdueAccount = new OverdueAccount(
                testCustomer,
                "ORDER004",
                new BigDecimal("80000"),
                new BigDecimal("60000"), // 逾期金额60000元，≥50000元
                LocalDate.now().minusDays(75), // 逾期75天，>60天
                75
        );
        overdueAccount = entityManager.persistAndFlush(overdueAccount);

        // 验证账户需要催收
        assertTrue(overdueAccount.needsCollection(), "逾期75天、金额60000元的账户应该需要催收");

        // 查找逾期超过60天的账户
        List<OverdueAccount> longOverdueAccounts = overdueAccountRepository.findAccountsOverdueLongerThan(60);

        // 验证结果
        assertFalse(longOverdueAccounts.isEmpty(), "应该找到长期逾期的账户");
        assertTrue(longOverdueAccounts.contains(overdueAccount), "应该包含测试的逾期账户");
    }

    @Test
    void testCollectionTriggerCondition_BelowThreshold_NoCollection() {
        // 测试不满足催收条件的情况
        
        // 创建金额不足的逾期账户
        OverdueAccount lowAmountAccount = new OverdueAccount(
                testCustomer,
                "ORDER005",
                new BigDecimal("2000"),
                new BigDecimal("500"), // 逾期金额500元，<1000元
                LocalDate.now().minusDays(10), // 逾期10天
                10
        );
        lowAmountAccount = entityManager.persistAndFlush(lowAmountAccount);

        // 验证账户不需要催收
        assertFalse(lowAmountAccount.needsCollection(), "逾期10天、金额500元的账户不应该需要催收");

        // 创建逾期天数不足的账户
        OverdueAccount shortOverdueAccount = new OverdueAccount(
                testCustomer,
                "ORDER006",
                new BigDecimal("10000"),
                new BigDecimal("3000"), // 逾期金额3000元，但逾期天数不足
                LocalDate.now(), // 今天到期，逾期0天
                0
        );
        shortOverdueAccount = entityManager.persistAndFlush(shortOverdueAccount);

        // 验证账户不需要催收
        assertFalse(shortOverdueAccount.needsCollection(), "逾期0天的账户不应该需要催收");
    }

    @Test
    void testQualityDepositImpactOnCollection() {
        // 测试质保金对催收的影响
        
        // 创建有质保金的逾期账户
        OverdueAccount accountWithDeposit = new OverdueAccount(
                testCustomer,
                "ORDER007",
                new BigDecimal("10000"),
                new BigDecimal("8000"), // 逾期金额8000元
                LocalDate.now().minusDays(20), // 逾期20天
                20
        );
        
        // 设置质保金（质保金未到期）
        accountWithDeposit.setQualityDepositAmount(new BigDecimal("5000"));
        accountWithDeposit.setQualityDepositDueDate(LocalDate.now().plusDays(30)); // 质保金30天后到期
        accountWithDeposit.calculateEffectiveOverdueAmount(); // 重新计算有效逾期金额
        
        accountWithDeposit = entityManager.persistAndFlush(accountWithDeposit);

        // 验证有效逾期金额计算正确
        assertEquals(new BigDecimal("3000"), accountWithDeposit.getEffectiveOverdueAmount(),
                "有效逾期金额应该是8000-5000=3000元");

        // 验证账户仍需要催收（有效金额3000元≥1000元且逾期20天在16-30天范围内，满足第二阶段条件）
        assertTrue(accountWithDeposit.needsCollection(), "扣除质保金后仍有3000元逾期，应该需要催收");
    }

    @Test
    void testOverdueDaysCalculation() {
        // 测试逾期天数计算
        
        LocalDate dueDate = LocalDate.now().minusDays(15);
        OverdueAccount overdueAccount = new OverdueAccount(
                testCustomer,
                "ORDER008",
                new BigDecimal("5000"),
                new BigDecimal("2000"),
                dueDate,
                0 // 初始逾期天数为0
        );
        
        // 更新逾期天数
        overdueAccount.updateOverdueDays();
        
        // 验证逾期天数计算正确
        assertEquals(15, overdueAccount.getOverdueDays(), "逾期天数应该是15天");
        
        // 验证账户需要催收
        assertTrue(overdueAccount.needsCollection(), "逾期15天、金额2000元的账户应该需要催收");
    }
}