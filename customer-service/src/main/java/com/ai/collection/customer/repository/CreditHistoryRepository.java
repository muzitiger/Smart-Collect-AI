package com.ai.collection.customer.repository;

import com.ai.collection.common.entity.CreditHistory;
import com.ai.collection.common.enums.CreditLevel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 信用历史记录数据访问接口
 */
@Repository
public interface CreditHistoryRepository extends JpaRepository<CreditHistory, Long> {
    
    /**
     * 根据客户ID查找信用历史记录
     */
    List<CreditHistory> findByCustomerId(Long customerId);
    
    /**
     * 根据客户ID分页查找信用历史记录（按时间倒序）
     */
    Page<CreditHistory> findByCustomerIdOrderByChangeDateDesc(Long customerId, Pageable pageable);
    
    /**
     * 根据变更类型查找信用历史记录
     */
    List<CreditHistory> findByChangeType(CreditHistory.CreditChangeType changeType);
    
    /**
     * 根据变更人查找信用历史记录
     */
    List<CreditHistory> findByChangedBy(String changedBy);
    
    /**
     * 查找指定时间范围内的信用变更记录
     */
    List<CreditHistory> findByChangeDateBetween(LocalDateTime startDate, LocalDateTime endDate);
    
    /**
     * 查找信用等级发生变更的记录
     */
    @Query("SELECT ch FROM CreditHistory ch WHERE ch.oldCreditLevel != ch.newCreditLevel")
    List<CreditHistory> findCreditLevelChanges();
    
    /**
     * 查找信用分提升的记录
     */
    @Query("SELECT ch FROM CreditHistory ch WHERE ch.newCreditScore > ch.oldCreditScore")
    List<CreditHistory> findCreditScoreImprovements();
    
    /**
     * 查找信用分下降的记录
     */
    @Query("SELECT ch FROM CreditHistory ch WHERE ch.newCreditScore < ch.oldCreditScore")
    List<CreditHistory> findCreditScoreDeclines();
    
    /**
     * 查找客户最近的信用变更记录
     */
    @Query("SELECT ch FROM CreditHistory ch WHERE ch.customer.id = :customerId ORDER BY ch.changeDate DESC")
    List<CreditHistory> findLatestByCustomerId(@Param("customerId") Long customerId, Pageable pageable);
    
    /**
     * 查找客户最近一次信用变更记录
     */
    @Query("SELECT ch FROM CreditHistory ch WHERE ch.customer.id = :customerId ORDER BY ch.changeDate DESC LIMIT 1")
    CreditHistory findLatestByCustomerId(@Param("customerId") Long customerId);
    
    /**
     * 统计客户信用变更次数
     */
    @Query("SELECT COUNT(ch) FROM CreditHistory ch WHERE ch.customer.id = :customerId")
    Long countByCustomerId(@Param("customerId") Long customerId);
    
    /**
     * 统计各变更类型的记录数量
     */
    @Query("SELECT ch.changeType, COUNT(ch) FROM CreditHistory ch GROUP BY ch.changeType")
    List<Object[]> countByChangeType();
    
    /**
     * 查找信用等级升级记录
     */
    @Query("SELECT ch FROM CreditHistory ch WHERE ch.oldCreditLevel IS NOT NULL AND ch.newCreditLevel IS NOT NULL AND " +
           "CASE ch.oldCreditLevel " +
           "WHEN 'E' THEN 1 " +
           "WHEN 'D' THEN 2 " +
           "WHEN 'C' THEN 3 " +
           "WHEN 'B' THEN 4 " +
           "WHEN 'A' THEN 5 " +
           "END < " +
           "CASE ch.newCreditLevel " +
           "WHEN 'E' THEN 1 " +
           "WHEN 'D' THEN 2 " +
           "WHEN 'C' THEN 3 " +
           "WHEN 'B' THEN 4 " +
           "WHEN 'A' THEN 5 " +
           "END")
    List<CreditHistory> findCreditLevelUpgrades();
    
    /**
     * 查找信用等级降级记录
     */
    @Query("SELECT ch FROM CreditHistory ch WHERE ch.oldCreditLevel IS NOT NULL AND ch.newCreditLevel IS NOT NULL AND " +
           "CASE ch.oldCreditLevel " +
           "WHEN 'E' THEN 1 " +
           "WHEN 'D' THEN 2 " +
           "WHEN 'C' THEN 3 " +
           "WHEN 'B' THEN 4 " +
           "WHEN 'A' THEN 5 " +
           "END > " +
           "CASE ch.newCreditLevel " +
           "WHEN 'E' THEN 1 " +
           "WHEN 'D' THEN 2 " +
           "WHEN 'C' THEN 3 " +
           "WHEN 'B' THEN 4 " +
           "WHEN 'A' THEN 5 " +
           "END")
    List<CreditHistory> findCreditLevelDowngrades();
    
    /**
     * 查找指定时间段内客户的信用变更记录
     */
    @Query("SELECT ch FROM CreditHistory ch WHERE ch.customer.id = :customerId AND ch.changeDate BETWEEN :startDate AND :endDate ORDER BY ch.changeDate DESC")
    List<CreditHistory> findByCustomerIdAndDateRange(@Param("customerId") Long customerId, 
                                                    @Param("startDate") LocalDateTime startDate, 
                                                    @Param("endDate") LocalDateTime endDate);
    
    /**
     * 查找大幅信用分变动记录（变动超过指定阈值）
     */
    @Query("SELECT ch FROM CreditHistory ch WHERE ABS(ch.newCreditScore - ch.oldCreditScore) >= :threshold")
    List<CreditHistory> findSignificantScoreChanges(@Param("threshold") Integer threshold);
}