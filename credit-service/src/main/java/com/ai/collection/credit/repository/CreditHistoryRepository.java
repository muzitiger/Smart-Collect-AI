package com.ai.collection.credit.repository;

import com.ai.collection.common.entity.CreditHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 信用历史数据访问接口
 */
@Repository
public interface CreditHistoryRepository extends JpaRepository<CreditHistory, Long> {

    /**
     * 查找客户的信用变更历史
     */
    @Query("SELECT ch FROM CreditHistory ch WHERE ch.customer.id = :customerId ORDER BY ch.changeDate DESC")
    List<CreditHistory> findByCustomerIdOrderByChangeDateDesc(@Param("customerId") Long customerId);

    /**
     * 查找指定时间段内的信用变更记录
     */
    @Query("SELECT ch FROM CreditHistory ch WHERE ch.changeDate BETWEEN :startDate AND :endDate ORDER BY ch.changeDate DESC")
    List<CreditHistory> findByChangeDateBetween(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    /**
     * 查找指定变更类型的历史记录
     */
    @Query("SELECT ch FROM CreditHistory ch WHERE ch.changeType = :changeType ORDER BY ch.changeDate DESC")
    List<CreditHistory> findByChangeType(@Param("changeType") CreditHistory.CreditChangeType changeType);

    /**
     * 查找指定操作人员的变更记录
     */
    @Query("SELECT ch FROM CreditHistory ch WHERE ch.changedBy = :changedBy ORDER BY ch.changeDate DESC")
    List<CreditHistory> findByChangedBy(@Param("changedBy") String changedBy);

    /**
     * 查找客户最近的信用变更记录
     */
    @Query("SELECT ch FROM CreditHistory ch WHERE ch.customer.id = :customerId ORDER BY ch.changeDate DESC LIMIT 1")
    CreditHistory findLatestByCustomerId(@Param("customerId") Long customerId);

    /**
     * 统计客户信用变更次数
     */
    @Query("SELECT COUNT(ch) FROM CreditHistory ch WHERE ch.customer.id = :customerId")
    Long countByCustomerId(@Param("customerId") Long customerId);

    /**
     * 查找信用等级发生变化的记录
     */
    @Query("SELECT ch FROM CreditHistory ch WHERE ch.oldCreditLevel != ch.newCreditLevel ORDER BY ch.changeDate DESC")
    List<CreditHistory> findCreditLevelChanges();

    /**
     * 查找信用分提升的记录
     */
    @Query("SELECT ch FROM CreditHistory ch WHERE ch.newCreditScore > ch.oldCreditScore ORDER BY ch.changeDate DESC")
    List<CreditHistory> findCreditScoreImprovements();

    /**
     * 查找信用分下降的记录
     */
    @Query("SELECT ch FROM CreditHistory ch WHERE ch.newCreditScore < ch.oldCreditScore ORDER BY ch.changeDate DESC")
    List<CreditHistory> findCreditScoreDeclines();

    /**
     * 统计各变更类型的数量
     */
    @Query("SELECT ch.changeType, COUNT(ch) FROM CreditHistory ch GROUP BY ch.changeType")
    List<Object[]> getChangeTypeStatistics();

    /**
     * 查找客户在指定时间段内的信用变更记录
     */
    @Query("SELECT ch FROM CreditHistory ch WHERE ch.customer.id = :customerId AND ch.changeDate BETWEEN :startDate AND :endDate ORDER BY ch.changeDate DESC")
    List<CreditHistory> findByCustomerIdAndChangeDateBetween(@Param("customerId") Long customerId, 
                                                            @Param("startDate") LocalDateTime startDate, 
                                                            @Param("endDate") LocalDateTime endDate);

    /**
     * 查找手动调整的信用记录
     */
    @Query("SELECT ch FROM CreditHistory ch WHERE ch.changeType = 'MANUAL_ADJUSTMENT' ORDER BY ch.changeDate DESC")
    List<CreditHistory> findManualAdjustments();

    /**
     * 查找系统自动计算的信用记录
     */
    @Query("SELECT ch FROM CreditHistory ch WHERE ch.changeType = 'AUTOMATIC_CALCULATION' ORDER BY ch.changeDate DESC")
    List<CreditHistory> findAutomaticCalculations();
    
    /**
     * 统计客户在指定时间后的特定变更类型次数
     */
    @Query("SELECT COUNT(ch) FROM CreditHistory ch WHERE ch.customer = :customer AND ch.changeType = :changeType AND ch.changeDate > :afterDate")
    Long countByCustomerAndChangeTypeAndChangeDateAfter(@Param("customer") com.ai.collection.common.entity.Customer customer, 
                                                       @Param("changeType") CreditHistory.CreditChangeType changeType, 
                                                       @Param("afterDate") LocalDateTime afterDate);
}