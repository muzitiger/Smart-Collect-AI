package com.ai.collection.customer.integration;

import com.ai.collection.common.entity.Customer;
import com.ai.collection.common.entity.QualityDeposit;
import com.ai.collection.common.enums.CreditLevel;
import com.ai.collection.common.enums.CustomerType;
import com.ai.collection.customer.dto.QualityDepositRequest;
import com.ai.collection.customer.dto.QualityDepositResponse;
import com.ai.collection.customer.dto.QualityDepositReleaseRequest;
import com.ai.collection.customer.repository.CustomerRepository;
import com.ai.collection.customer.repository.QualityDepositRepository;
import com.ai.collection.customer.service.QualityDepositManagementService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 质保金管理集成测试
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class QualityDepositManagementIntegrationTest {

    @Autowired
    private QualityDepositManagementService qualityDepositManagementService;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private QualityDepositRepository qualityDepositRepository;

    private Customer testCustomer;

    @BeforeEach
    void setUp() {
        // 清理数据
        qualityDepositRepository.deleteAll();
        customerRepository.deleteAll();

        // 创建测试客户
        testCustomer = new Customer("TEST001", "测试客户", CustomerType.REGULAR_CUSTOMER);
        testCustomer.setCreditLevel(CreditLevel.B);
        testCustomer.setIsActive(true);
        testCustomer = customerRepository.save(testCustomer);
    }

    @Test
    void testCompleteQualityDepositWorkflow() {
        // 1. 创建质保金记录
        QualityDepositRequest request = new QualityDepositRequest();
        request.setCustomerId(testCustomer.getId());
        request.setDepositAmount(new BigDecimal("100000"));
        request.setContractNumber("CONTRACT001");
        request.setProjectName("测试项目A");
        request.setDueDate(LocalDate.now().plusYears(2));
        request.setRemarks("集成测试质保金");
        request.setCreatedBy("测试人员");

        QualityDepositResponse response = qualityDepositManagementService.createQualityDeposit(request);

        // 验证创建结果
        assertNotNull(response);
        assertNotNull(response.getId());
        assertEquals(testCustomer.getId(), response.getCustomerId());
        assertEquals("测试客户", response.getCustomerName());
        assertEquals("TEST001", response.getCustomerCode());
        assertEquals(new BigDecimal("100000"), response.getDepositAmount());
        assertEquals("CONTRACT001", response.getContractNumber());
        assertEquals("测试项目A", response.getProjectName());
        assertTrue(response.getIsActive());
        assertEquals("有效", response.getStatus());

        // 2. 验证数据库中的记录
        Optional<QualityDeposit> savedDeposit = qualityDepositRepository.findById(response.getId());
        assertTrue(savedDeposit.isPresent());
        assertEquals(testCustomer.getId(), savedDeposit.get().getCustomer().getId());

        // 3. 获取客户质保金记录
        List<QualityDepositResponse> customerDeposits = qualityDepositManagementService.getCustomerQualityDeposits(testCustomer.getId());
        assertEquals(1, customerDeposits.size());
        assertEquals(response.getId(), customerDeposits.get(0).getId());

        // 4. 获取活跃质保金记录
        List<QualityDepositResponse> activeDeposits = qualityDepositManagementService.getCustomerActiveQualityDeposits(testCustomer.getId());
        assertEquals(1, activeDeposits.size());
        assertTrue(activeDeposits.get(0).getIsActive());

        // 5. 计算客户总质保金金额
        BigDecimal totalAmount = qualityDepositManagementService.calculateCustomerTotalDeposit(testCustomer.getId());
        assertEquals(new BigDecimal("100000"), totalAmount);

        // 6. 更新质保金记录
        request.setDepositAmount(new BigDecimal("120000"));
        request.setProjectName("更新后的项目A");
        
        QualityDepositResponse updatedResponse = qualityDepositManagementService.updateQualityDeposit(response.getId(), request);
        assertEquals(new BigDecimal("120000"), updatedResponse.getDepositAmount());
        assertEquals("更新后的项目A", updatedResponse.getProjectName());

        // 7. 释放质保金
        QualityDepositReleaseRequest releaseRequest = new QualityDepositReleaseRequest();
        releaseRequest.setReleaseAmount(new BigDecimal("120000"));
        releaseRequest.setReleaseReason("项目验收完成");
        releaseRequest.setReleasedBy("财务人员");
        
        QualityDepositResponse releasedResponse = qualityDepositManagementService.releaseQualityDeposit(response.getId(), releaseRequest);
        assertFalse(releasedResponse.getIsActive());
        assertEquals(LocalDate.now(), releasedResponse.getReleaseDate());
        assertEquals(new BigDecimal("120000"), releasedResponse.getReleaseAmount());
        assertEquals("已释放", releasedResponse.getStatus());

        // 8. 验证释放后的状态
        BigDecimal totalAmountAfterRelease = qualityDepositManagementService.calculateCustomerTotalDeposit(testCustomer.getId());
        assertEquals(BigDecimal.ZERO, totalAmountAfterRelease);

        List<QualityDepositResponse> activeDepositsAfterRelease = qualityDepositManagementService.getCustomerActiveQualityDeposits(testCustomer.getId());
        assertEquals(0, activeDepositsAfterRelease.size());
    }

    @Test
    void testMultipleQualityDepositsManagement() {
        // 创建多个质保金记录
        QualityDepositRequest request1 = createQualityDepositRequest("CONTRACT001", "项目A", new BigDecimal("50000"), LocalDate.now().plusYears(1));
        QualityDepositRequest request2 = createQualityDepositRequest("CONTRACT002", "项目B", new BigDecimal("80000"), LocalDate.now().plusYears(2));
        QualityDepositRequest request3 = createQualityDepositRequest("CONTRACT003", "项目C", new BigDecimal("30000"), LocalDate.now().plusDays(15)); // 即将到期

        QualityDepositResponse deposit1 = qualityDepositManagementService.createQualityDeposit(request1);
        QualityDepositResponse deposit2 = qualityDepositManagementService.createQualityDeposit(request2);
        QualityDepositResponse deposit3 = qualityDepositManagementService.createQualityDeposit(request3);

        // 验证客户总质保金金额
        BigDecimal totalAmount = qualityDepositManagementService.calculateCustomerTotalDeposit(testCustomer.getId());
        assertEquals(new BigDecimal("160000"), totalAmount); // 50000 + 80000 + 30000

        // 验证根据合同号查找
        List<QualityDepositResponse> contract1Deposits = qualityDepositManagementService.getQualityDepositsByContract("CONTRACT001");
        assertEquals(1, contract1Deposits.size());
        assertEquals("项目A", contract1Deposits.get(0).getProjectName());

        // 验证即将到期的质保金
        List<QualityDepositResponse> expiringDeposits = qualityDepositManagementService.getExpiringQualityDeposits();
        assertEquals(1, expiringDeposits.size());
        assertEquals("CONTRACT003", expiringDeposits.get(0).getContractNumber());
        assertTrue(expiringDeposits.get(0).getIsExpiringSoon());

        // 验证有效质保金金额计算（排除即将到期的）
        LocalDate futureDate = LocalDate.now().plusDays(20);
        BigDecimal effectiveAmount = qualityDepositManagementService.calculateEffectiveDepositAmount(testCustomer.getId(), futureDate);
        assertEquals(new BigDecimal("130000"), effectiveAmount); // 50000 + 80000，排除了即将到期的30000
    }

    @Test
    void testQualityDepositExpiryProcessing() {
        // 创建已过期的质保金
        QualityDeposit expiredDeposit = new QualityDeposit(
                testCustomer,
                new BigDecimal("40000"),
                LocalDate.now().minusDays(1), // 昨天已过期
                "EXPIRED001",
                "过期项目"
        );
        expiredDeposit = qualityDepositRepository.save(expiredDeposit);

        // 创建即将到期的质保金
        QualityDeposit expiringDeposit = new QualityDeposit(
                testCustomer,
                new BigDecimal("60000"),
                LocalDate.now().plusDays(5), // 5天后到期
                "EXPIRING001",
                "即将到期项目"
        );
        expiringDeposit = qualityDepositRepository.save(expiringDeposit);

        // 创建正常的质保金
        QualityDeposit normalDeposit = new QualityDeposit(
                testCustomer,
                new BigDecimal("80000"),
                LocalDate.now().plusYears(1),
                "NORMAL001",
                "正常项目"
        );
        normalDeposit = qualityDepositRepository.save(normalDeposit);

        // 验证初始状态
        List<QualityDepositResponse> allDeposits = qualityDepositManagementService.getCustomerQualityDeposits(testCustomer.getId());
        assertEquals(3, allDeposits.size());

        // 验证即将到期的质保金
        List<QualityDepositResponse> expiringDeposits = qualityDepositManagementService.getExpiringQualityDeposits();
        assertEquals(1, expiringDeposits.size());
        assertEquals("EXPIRING001", expiringDeposits.get(0).getContractNumber());

        // 执行过期质保金处理
        qualityDepositManagementService.processExpiredQualityDeposits();

        // 验证过期质保金被自动停用
        Optional<QualityDepositResponse> processedExpiredDeposit = qualityDepositManagementService.getQualityDepositById(expiredDeposit.getId());
        assertTrue(processedExpiredDeposit.isPresent());
        assertFalse(processedExpiredDeposit.get().getIsActive());
        assertEquals("已到期", processedExpiredDeposit.get().getStatus());

        // 验证即将到期和正常的质保金仍然活跃
        Optional<QualityDepositResponse> stillActiveExpiring = qualityDepositManagementService.getQualityDepositById(expiringDeposit.getId());
        assertTrue(stillActiveExpiring.isPresent());
        assertTrue(stillActiveExpiring.get().getIsActive());

        Optional<QualityDepositResponse> stillActiveNormal = qualityDepositManagementService.getQualityDepositById(normalDeposit.getId());
        assertTrue(stillActiveNormal.isPresent());
        assertTrue(stillActiveNormal.get().getIsActive());

        // 验证活跃质保金总额
        BigDecimal totalActiveAmount = qualityDepositManagementService.calculateCustomerTotalDeposit(testCustomer.getId());
        assertEquals(new BigDecimal("140000"), totalActiveAmount); // 60000 + 80000，排除了过期的40000
    }

    @Test
    void testQualityDepositValidationRules() {
        QualityDepositRequest request = createQualityDepositRequest("CONTRACT001", "测试项目", new BigDecimal("50000"), LocalDate.now().plusYears(1));

        // 测试金额过小
        request.setDepositAmount(new BigDecimal("500"));
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, 
                () -> qualityDepositManagementService.createQualityDeposit(request));
        assertEquals("质保金金额不能少于1000元", exception.getMessage());

        // 测试金额过大
        request.setDepositAmount(new BigDecimal("20000000"));
        exception = assertThrows(IllegalArgumentException.class, 
                () -> qualityDepositManagementService.createQualityDeposit(request));
        assertEquals("质保金金额不能超过1000万元", exception.getMessage());

        // 测试到期日期过早
        request.setDepositAmount(new BigDecimal("50000"));
        request.setDueDate(LocalDate.now().minusDays(1));
        exception = assertThrows(IllegalArgumentException.class, 
                () -> qualityDepositManagementService.createQualityDeposit(request));
        assertEquals("质保金到期日不能早于当前日期", exception.getMessage());

        // 测试期限过长
        request.setDueDate(LocalDate.now().plusYears(6));
        exception = assertThrows(IllegalArgumentException.class, 
                () -> qualityDepositManagementService.createQualityDeposit(request));
        assertEquals("质保金期限不能超过5年", exception.getMessage());

        // 测试合同号重复
        request.setDueDate(LocalDate.now().plusYears(1));
        qualityDepositManagementService.createQualityDeposit(request); // 第一次创建成功

        exception = assertThrows(IllegalArgumentException.class, 
                () -> qualityDepositManagementService.createQualityDeposit(request)); // 第二次创建失败
        assertEquals("合同号已存在: CONTRACT001", exception.getMessage());
    }

    private QualityDepositRequest createQualityDepositRequest(String contractNumber, String projectName, 
                                                            BigDecimal amount, LocalDate dueDate) {
        QualityDepositRequest request = new QualityDepositRequest();
        request.setCustomerId(testCustomer.getId());
        request.setDepositAmount(amount);
        request.setContractNumber(contractNumber);
        request.setProjectName(projectName);
        request.setDueDate(dueDate);
        request.setCreatedBy("测试人员");
        return request;
    }
}