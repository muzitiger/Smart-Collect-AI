package com.ai.collection.customer.repository;

import com.ai.collection.common.entity.WhitelistStatus;
import com.ai.collection.common.enums.WhitelistType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * 白名单状态数据访问接口
 */
@Repository
public interface WhitelistStatusRepository extends JpaRepository<WhitelistStatus, Long> {
    
    /**
     * 根据客户ID查找白名单状态
     */
    Optional<WhitelistStatus> findByCustomerId(Long customerId);
    
    /**
     * 查找所有活跃的白名单
     */
    List<WhitelistStatus> findByIsActiveTrue();
    
    /**
     * 查找即将到期的白名单（指定天数内到期）
     */
    @Query("SELECT ws FROM WhitelistStatus ws WHERE ws.isActive = true AND ws.endDate BETWEEN :startDate AND :endDate")
    List<WhitelistStatus> findExpiringWhitelists(@Param("startDate") LocalDate startDate, 
                                                @Param("endDate") LocalDate endDate);
    
    /**
     * 查找已过期但仍标记为活跃的白名单
     */
    @Query("SELECT ws FROM WhitelistStatus ws WHERE ws.isActive = true AND ws.endDate < :currentDate")
    List<WhitelistStatus> findExpiredActiveWhitelists(@Param("currentDate") LocalDate currentDate);
    
    /**
     * 根据审批人查找白名单
     */
    List<WhitelistStatus> findByApprovedBy(String approvedBy);
    
    /**
     * 根据豁免类型查找白名单
     */
    @Query("SELECT ws FROM WhitelistStatus ws JOIN ws.exemptionTypes et WHERE et = :exemptionType AND ws.isActive = true")
    List<WhitelistStatus> findByExemptionType(@Param("exemptionType") WhitelistType exemptionType);
    
    /**
     * 查找特定日期范围内创建的白名单
     */
    @Query("SELECT ws FROM WhitelistStatus ws WHERE ws.approvalDate BETWEEN :startDate AND :endDate")
    List<WhitelistStatus> findByApprovalDateBetween(@Param("startDate") LocalDate startDate, 
                                                   @Param("endDate") LocalDate endDate);
    
    /**
     * 统计活跃白名单数量
     */
    @Query("SELECT COUNT(ws) FROM WhitelistStatus ws WHERE ws.isActive = true")
    Long countActiveWhitelists();
    
    /**
     * 统计各豁免类型的白名单数量
     */
    @Query("SELECT et, COUNT(ws) FROM WhitelistStatus ws JOIN ws.exemptionTypes et WHERE ws.isActive = true GROUP BY et")
    List<Object[]> countWhitelistsByExemptionType();
}