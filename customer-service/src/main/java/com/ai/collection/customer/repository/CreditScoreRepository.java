package com.ai.collection.customer.repository;

import com.ai.collection.common.entity.CreditScore;
import com.ai.collection.common.enums.CreditLevel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 信用分数据访问接口
 */
@Repository
public interface CreditScoreRepository extends JpaRepository<CreditScore, Long> {
    
    /**
     * 根据客户ID查找当前有效的信用分
     */
    @Query("SELECT cs FROM CreditScore cs WHERE cs.customer.id = :customerId AND cs.isCurrent = true")
    Optional<CreditScore> findCurrentByCustomerId(@Param("customerId") Long customerId);
    
    /**
     * 根据客户ID查找所有信用分记录（按时间倒序）
     */
    @Query("SELECT cs FROM CreditScore cs WHERE cs.customer.id = :customerId ORDER BY cs.calculatedAt DESC")
    List<CreditScore> findAllByCustomerIdOrderByCalculatedAtDesc(@Param("customerId") Long customerId);
    
    /**
     * 根据客户ID分页查找信用分记录
     */
    Page<CreditScore> findByCustomerIdOrderByCalculatedAtDesc(Long customerId, Pageable pageable);
    
    /**
     * 根据信用等级查找信用分记录
     */
    List<CreditScore> findByCreditLevelAndIsCurrentTrue(CreditLevel creditLevel);
    
    /**
     * 根据信用分范围查找记录
     */
    @Query("SELECT cs FROM CreditScore cs WHERE cs.score BETWEEN :minScore AND :maxScore AND cs.isCurrent = true")
    List<CreditScore> findByScoreBetweenAndIsCurrentTrue(@Param("minScore") Integer minScore, 
                                                        @Param("maxScore") Integer maxScore);
    
    /**
     * 查找信用分低于指定值的当前记录
     */
    List<CreditScore> findByScoreLessThanAndIsCurrentTrue(Integer score);
    
    /**
     * 查找信用分高于指定值的当前记录
     */
    List<CreditScore> findByScoreGreaterThanAndIsCurrentTrue(Integer score);
    
    /**
     * 根据计算人查找信用分记录
     */
    List<CreditScore> findByCalculatedBy(String calculatedBy);
    
    /**
     * 查找指定时间范围内的信用分记录
     */
    List<CreditScore> findByCalculatedAtBetween(LocalDateTime startDate, LocalDateTime endDate);
    
    /**
     * 统计各信用等级的当前记录数量
     */
    @Query("SELECT cs.creditLevel, COUNT(cs) FROM CreditScore cs WHERE cs.isCurrent = true GROUP BY cs.creditLevel")
    List<Object[]> countCurrentScoresByCreditLevel();
    
    /**
     * 查找最近计算的信用分记录
     */
    @Query("SELECT cs FROM CreditScore cs WHERE cs.isCurrent = true ORDER BY cs.calculatedAt DESC")
    List<CreditScore> findRecentCurrentScores(Pageable pageable);
    
    /**
     * 查找需要重新计算的客户信用分（超过指定天数未更新）
     */
    @Query("SELECT cs FROM CreditScore cs WHERE cs.isCurrent = true AND cs.updatedAt < :cutoffDate")
    List<CreditScore> findScoresNeedingRecalculation(@Param("cutoffDate") LocalDateTime cutoffDate);
    
    /**
     * 批量标记客户的旧信用分为非当前状态
     */
    @Modifying
    @Query("UPDATE CreditScore cs SET cs.isCurrent = false WHERE cs.customer.id = :customerId AND cs.isCurrent = true")
    int markPreviousScoresAsNotCurrent(@Param("customerId") Long customerId);
    
    /**
     * 查找客户最新的信用分记录
     */
    @Query("SELECT cs FROM CreditScore cs WHERE cs.customer.id = :customerId ORDER BY cs.calculatedAt DESC LIMIT 1")
    Optional<CreditScore> findLatestByCustomerId(@Param("customerId") Long customerId);
    
    /**
     * 统计客户信用分记录总数
     */
    @Query("SELECT COUNT(cs) FROM CreditScore cs WHERE cs.customer.id = :customerId")
    Long countByCustomerId(@Param("customerId") Long customerId);
    
    /**
     * 查找信用分提升的记录（与上一次相比）
     */
    @Query("SELECT cs1 FROM CreditScore cs1 WHERE cs1.isCurrent = true AND EXISTS (" +
           "SELECT cs2 FROM CreditScore cs2 WHERE cs2.customer.id = cs1.customer.id AND " +
           "cs2.calculatedAt < cs1.calculatedAt AND cs2.score < cs1.score)")
    List<CreditScore> findScoreImprovements();
    
    /**
     * 查找信用分下降的记录（与上一次相比）
     */
    @Query("SELECT cs1 FROM CreditScore cs1 WHERE cs1.isCurrent = true AND EXISTS (" +
           "SELECT cs2 FROM CreditScore cs2 WHERE cs2.customer.id = cs1.customer.id AND " +
           "cs2.calculatedAt < cs1.calculatedAt AND cs2.score > cs1.score)")
    List<CreditScore> findScoreDeclines();
    
    /**
     * 查找信用等级发生变化的记录
     */
    @Query("SELECT cs1 FROM CreditScore cs1 WHERE cs1.isCurrent = true AND EXISTS (" +
           "SELECT cs2 FROM CreditScore cs2 WHERE cs2.customer.id = cs1.customer.id AND " +
           "cs2.calculatedAt < cs1.calculatedAt AND cs2.creditLevel != cs1.creditLevel)")
    List<CreditScore> findCreditLevelChanges();
    
    /**
     * 查找大幅信用分变动记录（变动超过指定阈值）
     */
    @Query("SELECT cs1 FROM CreditScore cs1 WHERE cs1.isCurrent = true AND EXISTS (" +
           "SELECT cs2 FROM CreditScore cs2 WHERE cs2.customer.id = cs1.customer.id AND " +
           "cs2.calculatedAt < cs1.calculatedAt AND ABS(cs1.score - cs2.score) >= :threshold)")
    List<CreditScore> findSignificantScoreChanges(@Param("threshold") Integer threshold);
    
    /**
     * 查找指定时间段内客户的信用分记录
     */
    @Query("SELECT cs FROM CreditScore cs WHERE cs.customer.id = :customerId AND " +
           "cs.calculatedAt BETWEEN :startDate AND :endDate ORDER BY cs.calculatedAt DESC")
    List<CreditScore> findByCustomerIdAndDateRange(@Param("customerId") Long customerId, 
                                                  @Param("startDate") LocalDateTime startDate, 
                                                  @Param("endDate") LocalDateTime endDate);
    
    /**
     * 删除客户的历史信用分记录（保留最新的N条）
     */
    @Modifying
    @Query("DELETE FROM CreditScore cs WHERE cs.customer.id = :customerId AND cs.isCurrent = false AND " +
           "cs.id NOT IN (SELECT cs2.id FROM CreditScore cs2 WHERE cs2.customer.id = :customerId " +
           "ORDER BY cs2.calculatedAt DESC LIMIT :keepCount)")
    int cleanupOldScores(@Param("customerId") Long customerId, @Param("keepCount") Integer keepCount);
}