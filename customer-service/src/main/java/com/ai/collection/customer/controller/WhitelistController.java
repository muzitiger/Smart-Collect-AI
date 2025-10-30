package com.ai.collection.customer.controller;

import com.ai.collection.common.enums.WhitelistType;
import com.ai.collection.customer.dto.WhitelistRequest;
import com.ai.collection.customer.dto.WhitelistResponse;
import com.ai.collection.customer.service.WhitelistManagementService;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

/**
 * 白名单管理控制器
 */
@RestController
@RequestMapping("/api/whitelist")

public class WhitelistController {
    
    @Autowired
    private WhitelistManagementService whitelistManagementService;

    /**
     * 申请白名单
     */
    @PostMapping("/apply")

    public ResponseEntity<WhitelistResponse> applyWhitelist(
            @Valid @RequestBody WhitelistRequest request) {
        try {
            WhitelistResponse response = whitelistManagementService.applyWhitelist(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * 更新白名单
     */
    @PutMapping("/{whitelistId}")
    public ResponseEntity<WhitelistResponse> updateWhitelist(
            @PathVariable Long whitelistId,
            @Valid @RequestBody WhitelistRequest request) {
        try {
            WhitelistResponse response = whitelistManagementService.updateWhitelist(whitelistId, request);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * 停用白名单
     */
    @DeleteMapping("/{whitelistId}")
    public ResponseEntity<Void> deactivateWhitelist(
            @PathVariable Long whitelistId,
            @RequestParam(required = false) String reason) {
        try {
            whitelistManagementService.deactivateWhitelist(whitelistId, reason);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * 获取客户白名单状态
     */
    @GetMapping("/customer/{customerId}")
    public ResponseEntity<WhitelistResponse> getCustomerWhitelist(
            @PathVariable Long customerId) {
        Optional<WhitelistResponse> response = whitelistManagementService.getCustomerWhitelist(customerId);
        return response.map(ResponseEntity::ok)
                      .orElse(ResponseEntity.notFound().build());
    }

    /**
     * 获取所有活跃白名单
     */
    @GetMapping("/active")

    public ResponseEntity<List<WhitelistResponse>> getActiveWhitelists() {
        List<WhitelistResponse> responses = whitelistManagementService.getActiveWhitelists();
        return ResponseEntity.ok(responses);
    }

    /**
     * 获取即将到期的白名单
     */
    @GetMapping("/expiring")

    public ResponseEntity<List<WhitelistResponse>> getExpiringWhitelists() {
        List<WhitelistResponse> responses = whitelistManagementService.getExpiringWhitelists();
        return ResponseEntity.ok(responses);
    }

    /**
     * 处理过期白名单
     */
    @PostMapping("/process-expired")

    public ResponseEntity<Void> processExpiredWhitelists() {
        whitelistManagementService.processExpiredWhitelists();
        return ResponseEntity.ok().build();
    }

    /**
     * 检查客户豁免状态
     */
    @GetMapping("/customer/{customerId}/exemption/{exemptionType}")
    public ResponseEntity<Boolean> checkCustomerExemption(
            @PathVariable Long customerId,
            @PathVariable WhitelistType exemptionType) {
        boolean hasExemption = whitelistManagementService.hasExemption(customerId, exemptionType);
        return ResponseEntity.ok(hasExemption);
    }
}