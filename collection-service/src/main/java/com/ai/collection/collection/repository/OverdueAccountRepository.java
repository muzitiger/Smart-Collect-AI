package com.ai.collection.collection.repository;

import com.ai.collection.common.entity.OverdueAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * 逾期账户数据访问层
 */
@Repository
public interface OverdueAccountRepository extends JpaRepository<OverdueAccount, Long> {

    /**
     * 根据客户ID查找活跃的逾期账户
     */
    @Query("SELECT oa FROM OverdueAccount oa WHERE oa.customer.id = :customerId AND oa.isActive = true")
    List<OverdueAccount> findActiveByCustomerId(@Param("customerId") Long customerId);

    /**
     * 根据订单号查找逾期账户
     */
    Optional<OverdueAccount> findByOrderNumberAndIsActive(String orderNumber, Boolean isActive);

    /**
     * 查找需要催收的逾期账户（根据逾期天数和金额阈值）
     */
    @Query("SELECT oa FROM OverdueAccount oa WHERE oa.isActive = true " +
           "AND ((oa.overdueDays >= 1 AND oa.overdueDays <= 15 AND oa.effectiveOverdueAmount >= :threshold1) " +
           "OR (oa.overdueDays >= 16 AND oa.overdueDays <= 30 AND oa.effectiveOverdueAmount >= :threshold2) " +
           "OR (oa.overdueDays >= 31 AND oa.overdueDays <= 60 AND oa.effectiveOverdueAmount >= :threshold3) " +
           "OR (oa.overdueDays > 60 AND oa.effectiveOverdueAmount >= :threshold4))")
    List<OverdueAccount> findAccountsNeedingCollection(
            @Param("threshold1") BigDecimal threshold1,
            @Param("threshold2") BigDecimal threshold2,
            @Param("threshold3") BigDecimal threshold3,
            @Param("threshold4") BigDecimal threshold4);

    /**
     * 查找指定逾期天数范围内的账户
     */
    @Query("SELECT oa FROM OverdueAccount oa WHERE oa.isActive = true " +
           "AND oa.overdueDays >= :minDays AND oa.overdueDays <= :maxDays " +
           "AND oa.effectiveOverdueAmount >= :minAmount")
    List<OverdueAccount> findByOverdueDaysRangeAndMinAmount(
            @Param("minDays") Integer minDays,
            @Param("maxDays") Integer maxDays,
            @Param("minAmount") BigDecimal minAmount);

    /**
     * 查找白名单客户的逾期账户
     */
    @Query("SELECT oa FROM OverdueAccount oa " +
           "JOIN oa.customer c " +
           "LEFT JOIN c.whitelistStatus ws " +
           "WHERE oa.isActive = true " +
           "AND ws IS NOT NULL AND ws.isActive = true")
    List<OverdueAccount> findWhitelistedOverdueAccounts();

    /**
     * 查找有质保金的逾期账户
     */
    @Query("SELECT oa FROM OverdueAccount oa WHERE oa.isActive = true " +
           "AND oa.qualityDepositAmount > 0 " +
           "AND oa.qualityDepositDueDate IS NOT NULL")
    List<OverdueAccount> findAccountsWithQualityDeposit();

    /**
     * 统计客户的总逾期金额
     */
    @Query("SELECT COALESCE(SUM(oa.effectiveOverdueAmount), 0) FROM OverdueAccount oa " +
           "WHERE oa.customer.id = :customerId AND oa.isActive = true")
    BigDecimal getTotalOverdueAmountByCustomerId(@Param("customerId") Long customerId);

    /**
     * 查找逾期天数超过指定天数的账户
     */
    @Query("SELECT oa FROM OverdueAccount oa WHERE oa.isActive = true " +
           "AND oa.overdueDays > :days " +
           "ORDER BY oa.overdueDays DESC, oa.effectiveOverdueAmount DESC")
    List<OverdueAccount> findAccountsOverdueLongerThan(@Param("days") Integer days);

    /**
     * 查找今日到期的账户
     */
    @Query("SELECT oa FROM OverdueAccount oa WHERE oa.isActive = true " +
           "AND oa.dueDate = :date")
    List<OverdueAccount> findAccountsDueToday(@Param("date") LocalDate date);

    /**
     * 查找逾期金额最大的前N个账户
     */
    @Query("SELECT oa FROM OverdueAccount oa WHERE oa.isActive = true " +
           "ORDER BY oa.effectiveOverdueAmount DESC")
    List<OverdueAccount> findTopOverdueAccountsByAmount(org.springframework.data.domain.Pageable pageable);

    /**
     * 根据客户信用等级查找逾期账户
     */
    @Query("SELECT oa FROM OverdueAccount oa " +
           "JOIN oa.customer c " +
           "WHERE oa.isActive = true AND c.creditLevel = :creditLevel")
    List<OverdueAccount> findByCreditLevel(@Param("creditLevel") com.ai.collection.common.enums.CreditLevel creditLevel);

    /**
     * 查找需要更新逾期天数的账户
     */
    @Query("SELECT oa FROM OverdueAccount oa WHERE oa.isActive = true " +
           "AND oa.dueDate < CURRENT_DATE")
    List<OverdueAccount> findAccountsNeedingOverdueDaysUpdate();
}