package com.ai.collection.credit.repository;

import com.ai.collection.common.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 客户数据访问接口 (Credit Service)
 */
@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {
    
    /**
     * 根据客户编码查找客户
     */
    Customer findByCustomerCode(String customerCode);
    
    /**
     * 查找所有活跃客户
     */
    @Query("SELECT c FROM Customer c WHERE c.isActive = true")
    List<Customer> findAllActiveCustomers();
}