package com.ai.collection.customer.repository;

import com.ai.collection.common.entity.Customer;
import com.ai.collection.common.enums.CreditLevel;
import com.ai.collection.common.enums.CustomerType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * 客户数据访问接口
 */
@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {
    
    /**
     * 根据客户编码查找客户
     */
    Optional<Customer> findByCustomerCode(String customerCode);
    
    /**
     * 根据客户名称查找客户
     */
    List<Customer> findByCustomerNameContaining(String customerName);
    
    /**
     * 根据信用等级查找客户
     */
    List<Customer> findByCreditLevel(CreditLevel creditLevel);
    
    /**
     * 根据客户类型查找客户
     */
    List<Customer> findByCustomerType(CustomerType customerType);
    
    /**
     * 查找活跃客户
     */
    List<Customer> findByIsActiveTrue();
    
    /**
     * 根据信用分范围查找客户
     */
    @Query("SELECT c FROM Customer c WHERE c.creditScore BETWEEN :minScore AND :maxScore")
    List<Customer> findByCreditScoreBetween(@Param("minScore") Integer minScore, 
                                          @Param("minScore") Integer maxScore);
    
    /**
     * 查找信用分低于指定值的客户
     */
    List<Customer> findByCreditScoreLessThan(Integer creditScore);
    
    /**
     * 查找年采购金额大于指定值的客户
     */
    List<Customer> findByAnnualPurchaseAmountGreaterThan(BigDecimal amount);
    
    /**
     * 查找合作时间超过指定天数的客户
     */
    @Query("SELECT c FROM Customer c WHERE c.cooperationStartDate <= :date")
    List<Customer> findByCooperationStartDateBefore(@Param("date") LocalDate date);
    
    /**
     * 查找白名单客户
     */
    @Query("SELECT c FROM Customer c WHERE c.whitelistStatus IS NOT NULL AND c.whitelistStatus.isActive = true")
    List<Customer> findWhitelistedCustomers();
    
    /**
     * 查找有质保金的客户
     */
    @Query("SELECT DISTINCT c FROM Customer c JOIN c.qualityDeposits qd WHERE qd.isActive = true")
    List<Customer> findCustomersWithActiveQualityDeposits();
    
    /**
     * 根据联系人信息查找客户
     */
    List<Customer> findByContactPersonContainingOrContactPhoneContainingOrContactEmailContaining(
            String contactPerson, String contactPhone, String contactEmail);
    
    /**
     * 分页查询客户
     */
    Page<Customer> findByIsActiveTrue(Pageable pageable);
    
    /**
     * 根据多个条件查询客户
     */
    @Query("SELECT c FROM Customer c WHERE " +
           "(:customerType IS NULL OR c.customerType = :customerType) AND " +
           "(:creditLevel IS NULL OR c.creditLevel = :creditLevel) AND " +
           "(:minScore IS NULL OR c.creditScore >= :minScore) AND " +
           "(:maxScore IS NULL OR c.creditScore <= :maxScore) AND " +
           "(:isActive IS NULL OR c.isActive = :isActive)")
    Page<Customer> findByMultipleConditions(
            @Param("customerType") CustomerType customerType,
            @Param("creditLevel") CreditLevel creditLevel,
            @Param("minScore") Integer minScore,
            @Param("maxScore") Integer maxScore,
            @Param("isActive") Boolean isActive,
            Pageable pageable);
    
    /**
     * 统计各信用等级的客户数量
     */
    @Query("SELECT c.creditLevel, COUNT(c) FROM Customer c WHERE c.isActive = true GROUP BY c.creditLevel")
    List<Object[]> countCustomersByCreditLevel();
    
    /**
     * 统计各客户类型的数量
     */
    @Query("SELECT c.customerType, COUNT(c) FROM Customer c WHERE c.isActive = true GROUP BY c.customerType")
    List<Object[]> countCustomersByType();
    
    /**
     * 查找需要信用分重新计算的客户
     */
    @Query("SELECT c FROM Customer c WHERE c.updatedAt < :lastCalculationTime OR c.creditScore IS NULL")
    List<Customer> findCustomersNeedingCreditRecalculation(@Param("lastCalculationTime") LocalDate lastCalculationTime);
}