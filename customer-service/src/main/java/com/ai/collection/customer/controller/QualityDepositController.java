package com.ai.collection.customer.controller;

import com.ai.collection.customer.dto.QualityDepositRequest;
import com.ai.collection.customer.dto.QualityDepositResponse;
import com.ai.collection.customer.dto.QualityDepositReleaseRequest;
import com.ai.collection.customer.service.QualityDepositManagementService;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * 质保金管理控制器
 */
@RestController
@RequestMapping("/api/quality-deposits")

public class QualityDepositController {
    
    @Autowired
    private QualityDepositManagementService qualityDepositManagementService;

    /**
     * 创建质保金记录
     */
    @PostMapping

    public ResponseEntity<QualityDepositResponse> createQualityDeposit(
            @Valid @RequestBody QualityDepositRequest request) {
        try {
            QualityDepositResponse response = qualityDepositManagementService.createQualityDeposit(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * 更新质保金记录
     */
    @PutMapping("/{depositId}")
    public ResponseEntity<QualityDepositResponse> updateQualityDeposit(
            @PathVariable Long depositId,
            @Valid @RequestBody QualityDepositRequest request) {
        try {
            QualityDepositResponse response = qualityDepositManagementService.updateQualityDeposit(depositId, request);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * 释放质保金
     */
    @PostMapping("/{depositId}/release")
    public ResponseEntity<QualityDepositResponse> releaseQualityDeposit(
            @PathVariable Long depositId,
            @Valid @RequestBody QualityDepositReleaseRequest request) {
        try {
            QualityDepositResponse response = qualityDepositManagementService.releaseQualityDeposit(depositId, request);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * 获取质保金详情
     */
    @GetMapping("/{depositId}")
    public ResponseEntity<QualityDepositResponse> getQualityDeposit(
            @PathVariable Long depositId) {
        Optional<QualityDepositResponse> response = qualityDepositManagementService.getQualityDepositById(depositId);
        return response.map(ResponseEntity::ok)
                      .orElse(ResponseEntity.notFound().build());
    }

    /**
     * 获取客户的质保金记录
     */
    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<QualityDepositResponse>> getCustomerQualityDeposits(
            @PathVariable Long customerId,
            @RequestParam(defaultValue = "false") boolean activeOnly) {
        
        List<QualityDepositResponse> responses;
        if (activeOnly) {
            responses = qualityDepositManagementService.getCustomerActiveQualityDeposits(customerId);
        } else {
            responses = qualityDepositManagementService.getCustomerQualityDeposits(customerId);
        }
        
        return ResponseEntity.ok(responses);
    }

    /**
     * 根据合同号查找质保金
     */
    @GetMapping("/contract/{contractNumber}")
    public ResponseEntity<List<QualityDepositResponse>> getQualityDepositsByContract(
            @PathVariable String contractNumber) {
        List<QualityDepositResponse> responses = qualityDepositManagementService.getQualityDepositsByContract(contractNumber);
        return ResponseEntity.ok(responses);
    }

    /**
     * 获取即将到期的质保金
     */
    @GetMapping("/expiring")

    public ResponseEntity<List<QualityDepositResponse>> getExpiringQualityDeposits() {
        List<QualityDepositResponse> responses = qualityDepositManagementService.getExpiringQualityDeposits();
        return ResponseEntity.ok(responses);
    }

    /**
     * 获取需要提醒的质保金
     */
    @GetMapping("/reminders")

    public ResponseEntity<List<QualityDepositResponse>> getDepositsNeedingReminder() {
        List<QualityDepositResponse> responses = qualityDepositManagementService.getDepositsNeedingReminder();
        return ResponseEntity.ok(responses);
    }

    /**
     * 处理过期质保金
     */
    @PostMapping("/process-expired")

    public ResponseEntity<Void> processExpiredQualityDeposits() {
        qualityDepositManagementService.processExpiredQualityDeposits();
        return ResponseEntity.ok().build();
    }

    /**
     * 计算客户总质保金金额
     */
    @GetMapping("/customer/{customerId}/total")
    public ResponseEntity<BigDecimal> getCustomerTotalDeposit(
            @PathVariable Long customerId) {
        BigDecimal totalAmount = qualityDepositManagementService.calculateCustomerTotalDeposit(customerId);
        return ResponseEntity.ok(totalAmount);
    }

    /**
     * 计算客户在指定日期的有效质保金金额
     */
    @GetMapping("/customer/{customerId}/effective")
    public ResponseEntity<BigDecimal> getEffectiveDepositAmount(
            @PathVariable Long customerId,
            @RequestParam LocalDate asOfDate) {
        BigDecimal effectiveAmount = qualityDepositManagementService.calculateEffectiveDepositAmount(customerId, asOfDate);
        return ResponseEntity.ok(effectiveAmount);
    }
}