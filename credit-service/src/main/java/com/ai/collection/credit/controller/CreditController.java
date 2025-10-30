package com.ai.collection.credit.controller;

import com.ai.collection.common.entity.CreditHistory;
import com.ai.collection.common.entity.CreditScore;
import com.ai.collection.common.entity.Customer;
import com.ai.collection.common.enums.CreditLevel;
import com.ai.collection.credit.dto.CreditCalculationRequest;
import com.ai.collection.credit.dto.CreditCalculationResult;
import com.ai.collection.credit.dto.CreditRepairRequest;
import com.ai.collection.credit.dto.CreditRepairResult;
import com.ai.collection.credit.service.CreditScoreCalculationService;
import com.ai.collection.credit.service.CustomerLevelManagementService;
import com.ai.collection.credit.repository.CreditScoreRepository;
import com.ai.collection.credit.repository.CreditHistoryRepository;
import com.ai.collection.credit.repository.CustomerRepository;

import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

/**
 * 信用管理控制器
 */
@RestController
@RequestMapping("/api/credit")

public class CreditController {
    
    private static final Logger logger = LoggerFactory.getLogger(CreditController.class);
    
    @Autowired
    private CreditScoreCalculationService creditScoreCalculationService;
    
    @Autowired
    private CustomerLevelManagementService customerLevelManagementService;
    
    @Autowired
    private CreditScoreRepository creditScoreRepository;
    
    @Autowired
    private CreditHistoryRepository creditHistoryRepository;
    
    @Autowired
    private CustomerRepository customerRepository;

    /**
     * 计算客户信用分
     */
    @PostMapping("/calculate/{customerId}")
    public ResponseEntity<CreditCalculationResult> calculateCreditScore(
            @PathVariable Long customerId,
            @RequestParam(required = false, defaultValue = "SYSTEM") String calculatedBy) {
        
        logger.info("收到信用分计算请求, customerId: {}, calculatedBy: {}", customerId, calculatedBy);
        
        try {
            CreditCalculationResult result = creditScoreCalculationService.calculateCreditScore(customerId, calculatedBy);
            return ResponseEntity.ok(result);
        } catch (IllegalArgumentException e) {
            logger.warn("信用分计算参数错误: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            logger.error("信用分计算失败", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * 手动调整客户信用分
     */
    @PutMapping("/{customerId}/manual-adjustment")
    public ResponseEntity<CreditCalculationResult> manualAdjustCreditScore(
            @PathVariable Long customerId,
            @RequestParam Integer newScore,
            @RequestParam String reason,
            @RequestParam String adjustedBy) {
        
        logger.info("收到手动调整信用分请求, customerId: {}, newScore: {}, reason: {}", 
                   customerId, newScore, reason);
        
        try {
            CreditCalculationResult result = creditScoreCalculationService.manualAdjustCreditScore(
                customerId, newScore, reason, adjustedBy);
            return ResponseEntity.ok(result);
        } catch (IllegalArgumentException e) {
            logger.warn("手动调整信用分参数错误: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            logger.error("手动调整信用分失败", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * 获取客户当前信用分
     */
    @GetMapping("/{customerId}/current")
    public ResponseEntity<CreditScore> getCurrentCreditScore(
            @PathVariable Long customerId) {
        
        Optional<CreditScore> creditScore = creditScoreRepository.findCurrentByCustomerId(customerId);
        return creditScore.map(ResponseEntity::ok)
                         .orElse(ResponseEntity.notFound().build());
    }

    /**
     * 获取客户信用分历史
     */
    @GetMapping("/{customerId}/history")
    public ResponseEntity<List<CreditScore>> getCreditScoreHistory(
            @PathVariable Long customerId) {
        
        List<CreditScore> history = creditScoreRepository.findAllByCustomerIdOrderByCalculatedAtDesc(customerId);
        return ResponseEntity.ok(history);
    }

    /**
     * 获取客户信用变更历史
     */
    @GetMapping("/{customerId}/change-history")
    public ResponseEntity<List<CreditHistory>> getCreditChangeHistory(
            @PathVariable Long customerId) {
        
        List<CreditHistory> history = creditHistoryRepository.findByCustomerIdOrderByChangeDateDesc(customerId);
        return ResponseEntity.ok(history);
    }

    /**
     * 获取信用等级分布统计
     */
    @GetMapping("/statistics/level-distribution")
    public ResponseEntity<List<Object[]>> getCreditLevelDistribution() {
        List<Object[]> distribution = creditScoreRepository.getCreditLevelDistribution();
        return ResponseEntity.ok(distribution);
    }

    /**
     * 获取平均信用分
     */
    @GetMapping("/statistics/average-score")
    public ResponseEntity<Double> getAverageCreditScore() {
        Double averageScore = creditScoreRepository.getAverageCreditScore();
        return ResponseEntity.ok(averageScore != null ? averageScore : 0.0);
    }

    /**
     * 获取信用分排名前列的客户
     */
    @GetMapping("/top-scores")
    public ResponseEntity<List<CreditScore>> getTopCreditScores(
            @RequestParam(defaultValue = "10") int limit) {
        
        Pageable pageable = PageRequest.of(0, limit);
        List<CreditScore> topScores = creditScoreRepository.findTopCreditScores();
        
        // 限制返回数量
        if (topScores.size() > limit) {
            topScores = topScores.subList(0, limit);
        }
        
        return ResponseEntity.ok(topScores);
    }

    /**
     * 获取需要关注的低信用分客户
     */
    @GetMapping("/low-scores")
    public ResponseEntity<List<CreditScore>> getLowCreditScores(
            @RequestParam(defaultValue = "10") int limit) {
        
        List<CreditScore> lowScores = creditScoreRepository.findLowestCreditScores();
        
        // 限制返回数量
        if (lowScores.size() > limit) {
            lowScores = lowScores.subList(0, limit);
        }
        
        return ResponseEntity.ok(lowScores);
    }

    /**
     * 批量计算信用分
     */
    @PostMapping("/batch-calculate")
    public ResponseEntity<String> batchCalculateCreditScores(
            @RequestBody List<Long> customerIds,
            @RequestParam(required = false, defaultValue = "SYSTEM") String calculatedBy) {
        
        logger.info("收到批量计算信用分请求, 客户数量: {}, calculatedBy: {}", customerIds.size(), calculatedBy);
        
        try {
            int successCount = 0;
            int failCount = 0;
            
            for (Long customerId : customerIds) {
                try {
                    creditScoreCalculationService.calculateCreditScore(customerId, calculatedBy);
                    successCount++;
                } catch (Exception e) {
                    logger.warn("客户{}信用分计算失败: {}", customerId, e.getMessage());
                    failCount++;
                }
            }
            
            String message = String.format("批量计算完成，成功: %d, 失败: %d", successCount, failCount);
            logger.info(message);
            
            return ResponseEntity.ok(message);
        } catch (Exception e) {
            logger.error("批量计算信用分失败", e);
            return ResponseEntity.internalServerError().body("批量计算失败: " + e.getMessage());
        }
    }

    // ==================== 客户等级管理相关接口 ====================

    /**
     * 为新客户分配初始信用等级
     */
    @PostMapping("/level/assign-initial/{customerId}")
    public ResponseEntity<CreditLevel> assignInitialCreditLevel(@PathVariable Long customerId) {
        logger.info("为客户分配初始信用等级: customerId={}", customerId);
        
        try {
            Optional<Customer> customerOpt = customerRepository.findById(customerId);
            if (customerOpt.isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            
            CreditLevel level = customerLevelManagementService.assignInitialCreditLevel(customerOpt.get());
            return ResponseEntity.ok(level);
        } catch (Exception e) {
            logger.error("分配初始信用等级失败", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * 根据信用分更新客户等级
     */
    @PutMapping("/level/update-by-score/{customerId}")
    public ResponseEntity<String> updateCustomerLevelByScore(
            @PathVariable Long customerId,
            @RequestParam Integer newScore,
            @RequestParam(required = false, defaultValue = "SYSTEM") String updatedBy) {
        
        logger.info("根据信用分更新客户等级: customerId={}, newScore={}", customerId, newScore);
        
        try {
            boolean updated = customerLevelManagementService.updateCustomerLevelByScore(customerId, newScore, updatedBy);
            if (updated) {
                return ResponseEntity.ok("客户等级更新成功");
            } else {
                return ResponseEntity.ok("客户等级无需更新");
            }
        } catch (Exception e) {
            logger.error("更新客户等级失败", e);
            return ResponseEntity.internalServerError().body("更新失败: " + e.getMessage());
        }
    }

    /**
     * 执行信用分修复
     */
    @PostMapping("/repair")
    public ResponseEntity<CreditRepairResult> repairCreditScore(@Valid @RequestBody CreditRepairRequest request) {
        logger.info("执行信用分修复: {}", request);
        
        try {
            CreditRepairResult result = customerLevelManagementService.repairCreditScore(request);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            logger.error("信用分修复失败", e);
            return ResponseEntity.internalServerError().body(CreditRepairResult.failure("系统错误: " + e.getMessage()));
        }
    }

    /**
     * 批量更新客户等级
     */
    @PostMapping("/level/batch-update")
    public ResponseEntity<String> batchUpdateCustomerLevels() {
        logger.info("开始批量更新客户等级");
        
        try {
            customerLevelManagementService.batchUpdateCustomerLevels();
            return ResponseEntity.ok("批量更新客户等级任务已启动");
        } catch (Exception e) {
            logger.error("批量更新客户等级失败", e);
            return ResponseEntity.internalServerError().body("批量更新失败: " + e.getMessage());
        }
    }

    /**
     * 获取客户当前等级信息
     */
    @GetMapping("/level/{customerId}")
    public ResponseEntity<Object> getCustomerLevelInfo(@PathVariable Long customerId) {
        try {
            Optional<Customer> customerOpt = customerRepository.findById(customerId);
            if (customerOpt.isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            
            Customer customer = customerOpt.get();
            
            // 构建等级信息响应
            var levelInfo = new Object() {
                public final Long customerId = customer.getId();
                public final String customerCode = customer.getCustomerCode();
                public final String customerName = customer.getCustomerName();
                public final CreditLevel creditLevel = customer.getCreditLevel();
                public final Integer creditScore = customer.getCreditScore();
                public final Integer paymentTermDays = customer.getPaymentTermDays();
                public final String levelDescription = customer.getCreditLevel().getDescription();
            };
            
            return ResponseEntity.ok(levelInfo);
        } catch (Exception e) {
            logger.error("获取客户等级信息失败", e);
            return ResponseEntity.internalServerError().build();
        }
    }
}