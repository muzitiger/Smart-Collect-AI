package com.ai.collection.customer.repository;

import com.ai.collection.common.entity.QualityDeposit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * 质保金数据访问接口
 */
@Repository
public interface QualityDepositRepository extends JpaRepository<QualityDeposit, Long> {
    
    /**
     * 根据客户ID查找质保金记录
     */
    List<QualityDeposit> findByCustomerId(Long customerId);
    
    /**
     * 根据客户ID查找活跃的质保金记录
     */
    List<QualityDeposit> findByCustomerIdAndIsActiveTrue(Long customerId);
    
    /**
     * 根据合同号查找质保金记录
     */
    List<QualityDeposit> findByContractNumber(String contractNumber);
    
    /**
     * 查找即将到期的质保金（指定天数内到期）
     */
    @Query("SELECT qd FROM QualityDeposit qd WHERE qd.isActive = true AND qd.dueDate BETWEEN :startDate AND :endDate")
    List<QualityDeposit> findExpiringDeposits(@Param("startDate") LocalDate startDate, 
                                            @Param("endDate") LocalDate endDate);
    
    /**
     * 查找已过期但仍标记为活跃的质保金
     */
    @Query("SELECT qd FROM QualityDeposit qd WHERE qd.isActive = true AND qd.dueDate < :currentDate")
    List<QualityDeposit> findExpiredActiveDeposits(@Param("currentDate") LocalDate currentDate);
    
    /**
     * 根据金额范围查找质保金
     */
    List<QualityDeposit> findByDepositAmountBetween(BigDecimal minAmount, BigDecimal maxAmount);
    
    /**
     * 查找大于指定金额的质保金
     */
    List<QualityDeposit> findByDepositAmountGreaterThan(BigDecimal amount);
    
    /**
     * 根据项目名称查找质保金
     */
    List<QualityDeposit> findByProjectNameContaining(String projectName);
    
    /**
     * 查找指定日期范围内创建的质保金
     */
    @Query("SELECT qd FROM QualityDeposit qd WHERE qd.depositDate BETWEEN :startDate AND :endDate")
    List<QualityDeposit> findByDepositDateBetween(@Param("startDate") LocalDate startDate, 
                                                @Param("endDate") LocalDate endDate);
    
    /**
     * 查找指定日期范围内到期的质保金
     */
    List<QualityDeposit> findByDueDateBetween(LocalDate startDate, LocalDate endDate);
    
    /**
     * 计算客户的总质保金金额
     */
    @Query("SELECT COALESCE(SUM(qd.depositAmount), 0) FROM QualityDeposit qd WHERE qd.customer.id = :customerId AND qd.isActive = true")
    BigDecimal calculateTotalActiveDepositByCustomerId(@Param("customerId") Long customerId);
    
    /**
     * 计算客户在指定日期前到期的质保金总额
     */
    @Query("SELECT COALESCE(SUM(qd.depositAmount), 0) FROM QualityDeposit qd WHERE qd.customer.id = :customerId AND qd.isActive = true AND qd.dueDate <= :date")
    BigDecimal calculateExpiredDepositByCustomerIdAndDate(@Param("customerId") Long customerId, 
                                                        @Param("date") LocalDate date);
    
    /**
     * 统计活跃质保金数量
     */
    @Query("SELECT COUNT(qd) FROM QualityDeposit qd WHERE qd.isActive = true")
    Long countActiveDeposits();
    
    /**
     * 统计总的活跃质保金金额
     */
    @Query("SELECT COALESCE(SUM(qd.depositAmount), 0) FROM QualityDeposit qd WHERE qd.isActive = true")
    BigDecimal sumActiveDepositAmounts();
    
    /**
     * 查找需要提醒的即将到期质保金（30天内到期）
     */
    @Query("SELECT qd FROM QualityDeposit qd WHERE qd.isActive = true AND qd.dueDate BETWEEN :currentDate AND :reminderDate")
    List<QualityDeposit> findDepositsNeedingReminder(@Param("currentDate") LocalDate currentDate, 
                                                    @Param("reminderDate") LocalDate reminderDate);
}