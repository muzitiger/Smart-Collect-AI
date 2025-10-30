package com.ai.collection.collection.repository;

import com.ai.collection.common.entity.CollectionTask;
import com.ai.collection.common.enums.CollectionStage;
import com.ai.collection.common.enums.CollectionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 催收任务数据访问层
 */
@Repository
public interface CollectionTaskRepository extends JpaRepository<CollectionTask, Long> {

    /**
     * 根据逾期账户ID查找活跃的催收任务
     */
    @Query("SELECT ct FROM CollectionTask ct WHERE ct.overdueAccount.id = :overdueAccountId " +
           "AND ct.isActive = true AND ct.status NOT IN ('COMPLETED', 'ESCALATED')")
    Optional<CollectionTask> findActiveByOverdueAccountId(@Param("overdueAccountId") Long overdueAccountId);

    /**
     * 根据客户ID查找所有活跃的催收任务
     */
    @Query("SELECT ct FROM CollectionTask ct WHERE ct.customer.id = :customerId " +
           "AND ct.isActive = true")
    List<CollectionTask> findActiveByCustomerId(@Param("customerId") Long customerId);

    /**
     * 查找需要执行的催收任务
     */
    @Query("SELECT ct FROM CollectionTask ct WHERE ct.isActive = true " +
           "AND ct.status IN ('PENDING', 'IN_PROGRESS') " +
           "AND ct.nextActionDate <= :currentTime")
    List<CollectionTask> findTasksNeedingAction(@Param("currentTime") LocalDateTime currentTime);

    /**
     * 查找已暂停但需要恢复的任务
     */
    @Query("SELECT ct FROM CollectionTask ct WHERE ct.isActive = true " +
           "AND ct.status = 'PAUSED' " +
           "AND ct.pauseUntil IS NOT NULL " +
           "AND ct.pauseUntil <= :currentTime")
    List<CollectionTask> findTasksNeedingResume(@Param("currentTime") LocalDateTime currentTime);

    /**
     * 根据催收阶段查找任务
     */
    @Query("SELECT ct FROM CollectionTask ct WHERE ct.isActive = true " +
           "AND ct.stage = :stage " +
           "AND ct.status NOT IN ('COMPLETED', 'ESCALATED')")
    List<CollectionTask> findByStage(@Param("stage") CollectionStage stage);

    /**
     * 根据分配人查找任务
     */
    @Query("SELECT ct FROM CollectionTask ct WHERE ct.isActive = true " +
           "AND ct.assignedTo = :assignedTo " +
           "AND ct.status NOT IN ('COMPLETED', 'ESCALATED') " +
           "ORDER BY ct.priority DESC, ct.nextActionDate ASC")
    List<CollectionTask> findByAssignedTo(@Param("assignedTo") String assignedTo);

    /**
     * 查找高优先级任务
     */
    @Query("SELECT ct FROM CollectionTask ct WHERE ct.isActive = true " +
           "AND ct.priority >= :minPriority " +
           "AND ct.status NOT IN ('COMPLETED', 'ESCALATED') " +
           "ORDER BY ct.priority DESC, ct.nextActionDate ASC")
    List<CollectionTask> findHighPriorityTasks(@Param("minPriority") Integer minPriority);

    /**
     * 查找超时未处理的销售协同任务
     */
    @Query("SELECT ct FROM CollectionTask ct WHERE ct.isActive = true " +
           "AND ct.stage = 'SALES_FOLLOW_UP' " +
           "AND ct.status = 'PENDING' " +
           "AND ct.nextActionDate < :timeoutThreshold")
    List<CollectionTask> findOverdueSalesFollowUpTasks(@Param("timeoutThreshold") LocalDateTime timeoutThreshold);

    /**
     * 统计各阶段任务数量
     */
    @Query("SELECT ct.stage, COUNT(ct) FROM CollectionTask ct " +
           "WHERE ct.isActive = true " +
           "AND ct.status NOT IN ('COMPLETED', 'ESCALATED') " +
           "GROUP BY ct.stage")
    List<Object[]> countTasksByStage();

    /**
     * 统计各状态任务数量
     */
    @Query("SELECT ct.status, COUNT(ct) FROM CollectionTask ct " +
           "WHERE ct.isActive = true " +
           "GROUP BY ct.status")
    List<Object[]> countTasksByStatus();

    /**
     * 查找指定时间范围内创建的任务
     */
    @Query("SELECT ct FROM CollectionTask ct WHERE ct.isActive = true " +
           "AND ct.createdAt >= :startTime AND ct.createdAt <= :endTime " +
           "ORDER BY ct.createdAt DESC")
    List<CollectionTask> findTasksCreatedBetween(
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);

    /**
     * 查找需要升级的任务
     */
    @Query("SELECT ct FROM CollectionTask ct WHERE ct.isActive = true " +
           "AND ct.status = 'IN_PROGRESS' " +
           "AND ct.nextActionDate < :escalationThreshold " +
           "AND ct.stage != 'LEGAL_ESCALATION'")
    List<CollectionTask> findTasksNeedingEscalation(@Param("escalationThreshold") LocalDateTime escalationThreshold);

    /**
     * 根据客户和催收阶段查找任务
     */
    @Query("SELECT ct FROM CollectionTask ct WHERE ct.customer.id = :customerId " +
           "AND ct.stage = :stage " +
           "AND ct.isActive = true")
    List<CollectionTask> findByCustomerIdAndStage(
            @Param("customerId") Long customerId,
            @Param("stage") CollectionStage stage);

    /**
     * 查找今日需要处理的任务
     */
    @Query("SELECT ct FROM CollectionTask ct WHERE ct.isActive = true " +
           "AND ct.status IN ('PENDING', 'IN_PROGRESS') " +
           "AND DATE(ct.nextActionDate) = CURRENT_DATE " +
           "ORDER BY ct.priority DESC, ct.nextActionDate ASC")
    List<CollectionTask> findTodaysTasks();

    /**
     * 查找逾期未处理的任务
     */
    @Query("SELECT ct FROM CollectionTask ct WHERE ct.isActive = true " +
           "AND ct.status = 'PENDING' " +
           "AND ct.nextActionDate < :currentTime " +
           "ORDER BY ct.priority DESC, ct.nextActionDate ASC")
    List<CollectionTask> findOverdueTasks(@Param("currentTime") LocalDateTime currentTime);

    /**
     * 根据催收阶段、状态和日期查找任务
     */
    @Query("SELECT ct FROM CollectionTask ct WHERE ct.isActive = true " +
           "AND ct.stage = :stage " +
           "AND ct.status = :status " +
           "AND DATE(ct.nextActionDate) = :date " +
           "ORDER BY ct.priority DESC, ct.overdueAmount DESC")
    List<CollectionTask> findByStageAndStatusAndDate(
            @Param("stage") CollectionStage stage,
            @Param("status") CollectionStatus status,
            @Param("date") java.time.LocalDate date);

    /**
     * 根据分配人、催收阶段和日期查找任务
     */
    @Query("SELECT ct FROM CollectionTask ct WHERE ct.isActive = true " +
           "AND ct.assignedTo = :assignedTo " +
           "AND ct.stage = :stage " +
           "AND DATE(ct.nextActionDate) = :date " +
           "ORDER BY ct.priority DESC, ct.overdueAmount DESC")
    List<CollectionTask> findByAssignedToAndStageAndDate(
            @Param("assignedTo") String assignedTo,
            @Param("stage") CollectionStage stage,
            @Param("date") java.time.LocalDate date);

    /**
     * 查找销售协同任务中没有最近活动的任务
     */
    @Query("SELECT ct FROM CollectionTask ct WHERE ct.isActive = true " +
           "AND ct.stage = :stage " +
           "AND ct.status IN ('PENDING', 'IN_PROGRESS') " +
           "AND NOT EXISTS (" +
           "    SELECT 1 FROM CollectionActivity ca " +
           "    WHERE ca.collectionTask.id = ct.id " +
           "    AND ca.activityType = 'SALES_FOLLOW_UP' " +
           "    AND ca.createdAt > :cutoffTime" +
           ") " +
           "ORDER BY ct.createdAt ASC")
    List<CollectionTask> findSalesTasksWithoutRecentActivity(
            @Param("stage") CollectionStage stage,
            @Param("cutoffTime") LocalDateTime cutoffTime);
}