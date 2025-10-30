package com.ai.collection.collection.repository;

import com.ai.collection.common.entity.NotificationLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 通知日志数据访问层
 */
@Repository
public interface NotificationLogRepository extends JpaRepository<NotificationLog, Long> {
    
    /**
     * 根据客户ID查找通知日志
     */
    Page<NotificationLog> findByCustomerIdOrderByCreatedAtDesc(Long customerId, Pageable pageable);
    
    /**
     * 根据状态查找通知日志
     */
    List<NotificationLog> findByStatus(String status);
    
    /**
     * 查找需要重试的失败通知
     */
    @Query("SELECT nl FROM NotificationLog nl WHERE nl.status = 'FAILED' " +
           "AND nl.retryCount < 3 AND nl.nextRetryTime <= :now")
    List<NotificationLog> findFailedNotificationsForRetry(@Param("now") LocalDateTime now);
    
    /**
     * 查找待发送的通知
     */
    @Query("SELECT nl FROM NotificationLog nl WHERE nl.status = 'PENDING' " +
           "AND nl.scheduledTime <= :now ORDER BY nl.scheduledTime ASC")
    List<NotificationLog> findPendingNotifications(@Param("now") LocalDateTime now);
    
    /**
     * 统计客户在指定时间段内的通知次数
     */
    @Query("SELECT COUNT(nl) FROM NotificationLog nl WHERE nl.customer.id = :customerId " +
           "AND nl.notificationType = :type AND nl.createdAt >= :startTime")
    Long countNotificationsByCustomerAndTypeAfter(
        @Param("customerId") Long customerId,
        @Param("type") String notificationType,
        @Param("startTime") LocalDateTime startTime);
    
    /**
     * 查找客户最近的通知记录
     */
    @Query("SELECT nl FROM NotificationLog nl WHERE nl.customer.id = :customerId " +
           "AND nl.notificationType = :type ORDER BY nl.createdAt DESC")
    List<NotificationLog> findRecentNotificationsByCustomerAndType(
        @Param("customerId") Long customerId,
        @Param("type") String notificationType,
        Pageable pageable);
    
    /**
     * 根据催收任务ID查找通知日志
     */
    List<NotificationLog> findByCollectionTaskIdOrderByCreatedAtDesc(Long collectionTaskId);
    
    /**
     * 统计指定时间段内的通知发送统计
     */
    @Query("SELECT nl.status, COUNT(nl) FROM NotificationLog nl " +
           "WHERE nl.createdAt >= :startTime AND nl.createdAt <= :endTime " +
           "GROUP BY nl.status")
    List<Object[]> getNotificationStatistics(
        @Param("startTime") LocalDateTime startTime,
        @Param("endTime") LocalDateTime endTime);
}