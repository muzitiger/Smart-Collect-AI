package com.ai.collection.collection.repository;

import com.ai.collection.common.entity.NotificationTemplate;
import com.ai.collection.common.enums.CollectionStage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 通知模板数据访问层
 */
@Repository
public interface NotificationTemplateRepository extends JpaRepository<NotificationTemplate, Long> {
    
    /**
     * 根据催收阶段和通知类型查找活跃模板
     */
    @Query("SELECT nt FROM NotificationTemplate nt WHERE nt.collectionStage = :stage " +
           "AND nt.notificationType = :type AND nt.active = true")
    List<NotificationTemplate> findActiveTemplatesByStageAndType(
        @Param("stage") CollectionStage stage, 
        @Param("type") String notificationType);
    
    /**
     * 根据模板名称查找模板
     */
    Optional<NotificationTemplate> findByTemplateNameAndActiveTrue(String templateName);
    
    /**
     * 根据催收阶段查找所有活跃模板
     */
    List<NotificationTemplate> findByCollectionStageAndActiveTrue(CollectionStage collectionStage);
    
    /**
     * 根据通知类型查找所有活跃模板
     */
    List<NotificationTemplate> findByNotificationTypeAndActiveTrue(String notificationType);
    
    /**
     * 查找所有活跃模板
     */
    List<NotificationTemplate> findByActiveTrue();
    
    /**
     * 检查模板名称是否已存在
     */
    boolean existsByTemplateNameAndActiveTrue(String templateName);
}