package com.ai.collection.collection.repository;

import com.ai.collection.common.entity.CollectionActivity;
import com.ai.collection.common.enums.CollectionActivityType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 催收活动数据访问层
 */
@Repository
public interface CollectionActivityRepository extends JpaRepository<CollectionActivity, Long> {

    /**
     * 根据催收任务ID查找所有活动记录
     */
    @Query("SELECT ca FROM CollectionActivity ca WHERE ca.collectionTask.id = :taskId " +
           "ORDER BY ca.activityDate DESC")
    List<CollectionActivity> findByCollectionTaskId(@Param("taskId") Long taskId);

    /**
     * 根据客户ID查找所有催收活动
     */
    @Query("SELECT ca FROM CollectionActivity ca " +
           "JOIN ca.collectionTask ct " +
           "WHERE ct.customer.id = :customerId " +
           "ORDER BY ca.activityDate DESC")
    List<CollectionActivity> findByCustomerId(@Param("customerId") Long customerId);

    /**
     * 根据活动类型查找记录
     */
    @Query("SELECT ca FROM CollectionActivity ca WHERE ca.activityType = :activityType " +
           "ORDER BY ca.activityDate DESC")
    List<CollectionActivity> findByActivityType(@Param("activityType") CollectionActivityType activityType);

    /**
     * 根据执行人查找活动记录
     */
    @Query("SELECT ca FROM CollectionActivity ca WHERE ca.performedBy = :performedBy " +
           "AND ca.activityDate >= :startDate " +
           "ORDER BY ca.activityDate DESC")
    List<CollectionActivity> findByPerformedByAndDateAfter(
            @Param("performedBy") String performedBy,
            @Param("startDate") LocalDateTime startDate);

    /**
     * 查找指定时间范围内的活动记录
     */
    @Query("SELECT ca FROM CollectionActivity ca WHERE ca.activityDate >= :startDate " +
           "AND ca.activityDate <= :endDate " +
           "ORDER BY ca.activityDate DESC")
    List<CollectionActivity> findByActivityDateBetween(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);

    /**
     * 查找成功的催收活动
     */
    @Query("SELECT ca FROM CollectionActivity ca WHERE ca.isSuccessful = true " +
           "ORDER BY ca.activityDate DESC")
    List<CollectionActivity> findSuccessfulActivities();

    /**
     * 查找失败的催收活动
     */
    @Query("SELECT ca FROM CollectionActivity ca WHERE ca.isSuccessful = false " +
           "ORDER BY ca.activityDate DESC")
    List<CollectionActivity> findFailedActivities();

    /**
     * 统计各活动类型的数量
     */
    @Query("SELECT ca.activityType, COUNT(ca) FROM CollectionActivity ca " +
           "WHERE ca.activityDate >= :startDate " +
           "GROUP BY ca.activityType")
    List<Object[]> countActivitiesByType(@Param("startDate") LocalDateTime startDate);

    /**
     * 统计执行人的活动数量
     */
    @Query("SELECT ca.performedBy, COUNT(ca) FROM CollectionActivity ca " +
           "WHERE ca.activityDate >= :startDate " +
           "AND ca.performedBy IS NOT NULL " +
           "GROUP BY ca.performedBy " +
           "ORDER BY COUNT(ca) DESC")
    List<Object[]> countActivitiesByPerformer(@Param("startDate") LocalDateTime startDate);

    /**
     * 查找需要跟进的活动（有下次跟进时间且时间已到）
     */
    @Query("SELECT ca FROM CollectionActivity ca WHERE ca.nextFollowUpDate IS NOT NULL " +
           "AND ca.nextFollowUpDate <= :currentTime " +
           "ORDER BY ca.nextFollowUpDate ASC")
    List<CollectionActivity> findActivitiesNeedingFollowUp(@Param("currentTime") LocalDateTime currentTime);

    /**
     * 查找最近的催收活动
     */
    @Query("SELECT ca FROM CollectionActivity ca " +
           "JOIN ca.collectionTask ct " +
           "WHERE ct.customer.id = :customerId " +
           "AND ca.activityType IN :activityTypes " +
           "ORDER BY ca.activityDate DESC")
    List<CollectionActivity> findRecentActivitiesByCustomerAndTypes(
            @Param("customerId") Long customerId,
            @Param("activityTypes") List<CollectionActivityType> activityTypes,
            org.springframework.data.domain.Pageable pageable);

    /**
     * 查找今日的催收活动
     */
    @Query("SELECT ca FROM CollectionActivity ca WHERE DATE(ca.activityDate) = CURRENT_DATE " +
           "ORDER BY ca.activityDate DESC")
    List<CollectionActivity> findTodaysActivities();

    /**
     * 查找指定任务的最后一次活动
     */
    @Query("SELECT ca FROM CollectionActivity ca WHERE ca.collectionTask.id = :taskId " +
           "ORDER BY ca.activityDate DESC")
    List<CollectionActivity> findLastActivityByTaskId(
            @Param("taskId") Long taskId,
            org.springframework.data.domain.Pageable pageable);

    /**
     * 统计成功率
     */
    @Query("SELECT " +
           "COUNT(CASE WHEN ca.isSuccessful = true THEN 1 END) as successCount, " +
           "COUNT(CASE WHEN ca.isSuccessful = false THEN 1 END) as failureCount, " +
           "COUNT(ca) as totalCount " +
           "FROM CollectionActivity ca " +
           "WHERE ca.activityDate >= :startDate " +
           "AND ca.activityType = :activityType")
    Object[] getSuccessRateByActivityType(
            @Param("startDate") LocalDateTime startDate,
            @Param("activityType") CollectionActivityType activityType);

    /**
     * 根据任务ID和活动类型查找最新的活动记录
     */
    @Query("SELECT ca FROM CollectionActivity ca WHERE ca.collectionTask.id = :taskId " +
           "AND ca.activityType = :activityType " +
           "ORDER BY ca.createdAt DESC")
    java.util.Optional<CollectionActivity> findTopByCollectionTaskIdAndActivityTypeOrderByCreatedAtDesc(
            @Param("taskId") Long taskId,
            @Param("activityType") CollectionActivityType activityType);
}