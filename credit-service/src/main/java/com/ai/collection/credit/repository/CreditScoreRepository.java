package com.ai.collection.credit.repository;

import com.ai.collection.common.entity.CreditScore;
import com.ai.collection.common.enums.CreditLevel;
import org.springframework.data.jpa.repository.JpaRepository;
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
     * 查找客户当前有效的信用分
     */
    @Query("SELECT cs FROM CreditScore cs WHERE cs.customer.id = :customerId AND cs.isCurrent = true")
    Optional<CreditScore> findCurrentByCustomerId(@Param("customerId") Long customerId);

    /**
     * 查找客户所有信用分历史记录
     */
    @Query("SELECT cs FROM CreditScore cs WHERE cs.customer.id = :customerId ORDER BY cs.calculatedAt DESC")
    List<CreditScore> findAllByCustomerIdOrderByCalculatedAtDesc(@Param("customerId") Long customerId);

    /**
     * 查找指定信用等级的客户数量
     */
    @Query("SELECT COUNT(cs) FROM CreditScore cs WHERE cs.creditLevel = :creditLevel AND cs.isCurrent = true")
    Long countByCurrentCreditLevel(@Param("creditLevel") CreditLevel creditLevel);

    /**
     * 查找信用分在指定范围内的当前客户
     */
    @Query("SELECT cs FROM CreditScore cs WHERE cs.score BETWEEN :minScore AND :maxScore AND cs.isCurrent = true")
    List<CreditScore> findCurrentByScoreRange(@Param("minScore") Integer minScore, @Param("maxScore") Integer maxScore);

    /**
     * 查找指定时间段内计算的信用分
     */
    @Query("SELECT cs FROM CreditScore cs WHERE cs.calculatedAt BETWEEN :startDate AND :endDate ORDER BY cs.calculatedAt DESC")
    List<CreditScore> findByCalculatedAtBetween(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    /**
     * 查找需要重新计算的客户（超过指定天数未更新）
     */
    @Query("SELECT cs FROM CreditScore cs WHERE cs.isCurrent = true AND cs.calculatedAt < :beforeDate")
    List<CreditScore> findCurrentScoresOlderThan(@Param("beforeDate") LocalDateTime beforeDate);

    /**
     * 统计各信用等级的客户分布
     */
    @Query("SELECT cs.creditLevel, COUNT(cs) FROM CreditScore cs WHERE cs.isCurrent = true GROUP BY cs.creditLevel")
    List<Object[]> getCreditLevelDistribution();

    /**
     * 查找指定计算人员计算的信用分
     */
    @Query("SELECT cs FROM CreditScore cs WHERE cs.calculatedBy = :calculatedBy ORDER BY cs.calculatedAt DESC")
    List<CreditScore> findByCalculatedBy(@Param("calculatedBy") String calculatedBy);

    /**
     * 查找平均信用分
     */
    @Query("SELECT AVG(cs.score) FROM CreditScore cs WHERE cs.isCurrent = true")
    Double getAverageCreditScore();

    /**
     * 查找信用分最高的客户
     */
    @Query("SELECT cs FROM CreditScore cs WHERE cs.isCurrent = true ORDER BY cs.score DESC")
    List<CreditScore> findTopCreditScores();

    /**
     * 查找信用分最低的客户
     */
    @Query("SELECT cs FROM CreditScore cs WHERE cs.isCurrent = true ORDER BY cs.score ASC")
    List<CreditScore> findLowestCreditScores();
}