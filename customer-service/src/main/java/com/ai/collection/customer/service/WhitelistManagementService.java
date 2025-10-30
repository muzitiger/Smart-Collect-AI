package com.ai.collection.customer.service;

import com.ai.collection.common.entity.Customer;
import com.ai.collection.common.entity.WhitelistStatus;
import com.ai.collection.common.enums.WhitelistType;
import com.ai.collection.customer.dto.WhitelistRequest;
import com.ai.collection.customer.dto.WhitelistResponse;
import com.ai.collection.customer.repository.CustomerRepository;
import com.ai.collection.customer.repository.WhitelistStatusRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 白名单管理服务
 */
@Service
@Transactional
public class WhitelistManagementService {
    
    private static final Logger logger = LoggerFactory.getLogger(WhitelistManagementService.class);
    
    @Autowired
    private WhitelistStatusRepository whitelistStatusRepository;
    
    @Autowired
    private CustomerRepository customerRepository;

    /**
     * 申请白名单
     */
    public WhitelistResponse applyWhitelist(WhitelistRequest request) {
        logger.info("申请白名单，客户ID: {}", request.getCustomerId());
        
        // 验证客户存在
        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(() -> new IllegalArgumentException("客户不存在: " + request.getCustomerId()));
        
        // 验证白名单准入条件
        validateWhitelistEligibility(customer, request);
        
        // 检查是否已有活跃白名单
        Optional<WhitelistStatus> existingWhitelist = whitelistStatusRepository.findByCustomerId(customer.getId());
        if (existingWhitelist.isPresent() && existingWhitelist.get().isActive()) {
            throw new IllegalStateException("客户已有活跃的白名单状态");
        }
        
        // 创建白名单状态
        WhitelistStatus whitelistStatus = new WhitelistStatus(
                customer,
                request.getStartDate(),
                request.getEndDate(),
                request.getExemptionTypes(),
                request.getReason(),
                request.getApprovedBy()
        );
        
        if (request.getApprovalDocument() != null) {
            whitelistStatus.setApprovalDocument(request.getApprovalDocument());
        }
        
        // 保存白名单状态
        whitelistStatus = whitelistStatusRepository.save(whitelistStatus);
        
        // 更新客户的白名单关联
        customer.setWhitelistStatus(whitelistStatus);
        customerRepository.save(customer);
        
        logger.info("白名单申请成功，客户ID: {}, 白名单ID: {}", customer.getId(), whitelistStatus.getId());
        
        return convertToResponse(whitelistStatus);
    }

    /**
     * 验证白名单准入条件
     */
    private void validateWhitelistEligibility(Customer customer, WhitelistRequest request) {
        // 基本条件验证
        if (!customer.getIsActive()) {
            throw new IllegalArgumentException("非活跃客户不能申请白名单");
        }
        
        // 日期验证
        if (request.getEndDate().isBefore(request.getStartDate())) {
            throw new IllegalArgumentException("结束日期不能早于开始日期");
        }
        
        if (request.getStartDate().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("开始日期不能早于当前日期");
        }
        
        // 白名单期限验证（最长不超过1年）
        long daysBetween = ChronoUnit.DAYS.between(request.getStartDate(), request.getEndDate());
        if (daysBetween > 365) {
            throw new IllegalArgumentException("白名单期限不能超过1年");
        }
        
        // 战略客户和长期合作客户优先准入
        switch (customer.getCustomerType()) {
            case STRATEGIC_PARTNER:
            case LONG_TERM_PARTNER:
                // 战略客户和长期合作客户可以申请所有类型的豁免
                break;
            case REGULAR_CUSTOMER:
                // 普通客户需要满足额外条件
                validateRegularCustomerEligibility(customer, request);
                break;
            case NEW_CUSTOMER:
            case RISK_WARNING_CUSTOMER:
                throw new IllegalArgumentException("新客户和风险预警客户不能申请白名单");
        }
        
        // 验证年采购金额（普通客户需要年采购额≥100万）
        if (customer.getCustomerType() == com.ai.collection.common.enums.CustomerType.REGULAR_CUSTOMER) {
            if (customer.getAnnualPurchaseAmount() == null || 
                customer.getAnnualPurchaseAmount().compareTo(new BigDecimal("1000000")) < 0) {
                throw new IllegalArgumentException("普通客户年采购金额需≥100万才能申请白名单");
            }
        }
    }

    /**
     * 验证普通客户的白名单准入条件
     */
    private void validateRegularCustomerEligibility(Customer customer, WhitelistRequest request) {
        // 普通客户信用等级需要B级以上
        if (customer.getCreditLevel().ordinal() > 1) { // A=0, B=1, C=2, D=3, E=4
            throw new IllegalArgumentException("普通客户信用等级需要B级以上才能申请白名单");
        }
        
        // 普通客户合作时间需要≥1年
        if (customer.getCooperationStartDate() == null || 
            customer.getCooperationStartDate().isAfter(LocalDate.now().minusYears(1))) {
            throw new IllegalArgumentException("普通客户合作时间需要≥1年才能申请白名单");
        }
        
        // 普通客户不能申请信用分豁免
        if (request.getExemptionTypes().contains(WhitelistType.CREDIT_SCORE_EXEMPT)) {
            throw new IllegalArgumentException("普通客户不能申请信用分豁免");
        }
    }

    /**
     * 更新白名单状态
     */
    public WhitelistResponse updateWhitelist(Long whitelistId, WhitelistRequest request) {
        logger.info("更新白名单，白名单ID: {}", whitelistId);
        
        WhitelistStatus whitelistStatus = whitelistStatusRepository.findById(whitelistId)
                .orElseThrow(() -> new IllegalArgumentException("白名单不存在: " + whitelistId));
        
        // 验证更新权限
        if (!whitelistStatus.getIsActive()) {
            throw new IllegalStateException("非活跃白名单不能更新");
        }
        
        // 更新白名单信息
        whitelistStatus.setEndDate(request.getEndDate());
        whitelistStatus.setExemptionTypes(request.getExemptionTypes());
        whitelistStatus.setReason(request.getReason());
        
        if (request.getApprovalDocument() != null) {
            whitelistStatus.setApprovalDocument(request.getApprovalDocument());
        }
        
        whitelistStatus = whitelistStatusRepository.save(whitelistStatus);
        
        logger.info("白名单更新成功，白名单ID: {}", whitelistId);
        
        return convertToResponse(whitelistStatus);
    }

    /**
     * 停用白名单
     */
    public void deactivateWhitelist(Long whitelistId, String reason) {
        logger.info("停用白名单，白名单ID: {}, 原因: {}", whitelistId, reason);
        
        WhitelistStatus whitelistStatus = whitelistStatusRepository.findById(whitelistId)
                .orElseThrow(() -> new IllegalArgumentException("白名单不存在: " + whitelistId));
        
        whitelistStatus.deactivate();
        whitelistStatusRepository.save(whitelistStatus);
        
        logger.info("白名单停用成功，白名单ID: {}", whitelistId);
    }

    /**
     * 获取客户白名单状态
     */
    @Transactional(readOnly = true)
    public Optional<WhitelistResponse> getCustomerWhitelist(Long customerId) {
        return whitelistStatusRepository.findByCustomerId(customerId)
                .map(this::convertToResponse);
    }

    /**
     * 获取所有活跃白名单
     */
    @Transactional(readOnly = true)
    public List<WhitelistResponse> getActiveWhitelists() {
        return whitelistStatusRepository.findByIsActiveTrue()
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    /**
     * 获取即将到期的白名单（7天内到期）
     */
    @Transactional(readOnly = true)
    public List<WhitelistResponse> getExpiringWhitelists() {
        LocalDate now = LocalDate.now();
        LocalDate sevenDaysLater = now.plusDays(7);
        
        return whitelistStatusRepository.findExpiringWhitelists(now, sevenDaysLater)
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    /**
     * 自动处理过期白名单
     */
    @Transactional
    public void processExpiredWhitelists() {
        logger.info("开始处理过期白名单");
        
        List<WhitelistStatus> expiredWhitelists = whitelistStatusRepository
                .findExpiredActiveWhitelists(LocalDate.now());
        
        for (WhitelistStatus whitelistStatus : expiredWhitelists) {
            whitelistStatus.deactivate();
            whitelistStatusRepository.save(whitelistStatus);
            
            logger.info("自动停用过期白名单，客户ID: {}, 白名单ID: {}", 
                    whitelistStatus.getCustomer().getId(), whitelistStatus.getId());
        }
        
        logger.info("过期白名单处理完成，共处理 {} 条记录", expiredWhitelists.size());
    }

    /**
     * 检查客户是否有特定豁免
     */
    @Transactional(readOnly = true)
    public boolean hasExemption(Long customerId, WhitelistType exemptionType) {
        return whitelistStatusRepository.findByCustomerId(customerId)
                .map(whitelist -> whitelist.hasExemption(exemptionType))
                .orElse(false);
    }

    /**
     * 转换为响应DTO
     */
    private WhitelistResponse convertToResponse(WhitelistStatus whitelistStatus) {
        Customer customer = whitelistStatus.getCustomer();
        
        WhitelistResponse response = new WhitelistResponse(
                whitelistStatus.getId(),
                customer.getId(),
                customer.getCustomerName(),
                customer.getCustomerCode(),
                whitelistStatus.getIsActive(),
                whitelistStatus.getStartDate(),
                whitelistStatus.getEndDate(),
                whitelistStatus.getExemptionTypes(),
                whitelistStatus.getReason(),
                whitelistStatus.getApprovedBy(),
                whitelistStatus.getApprovalDate()
        );
        
        response.setApprovalDocument(whitelistStatus.getApprovalDocument());
        response.setCreatedAt(whitelistStatus.getCreatedAt());
        response.setUpdatedAt(whitelistStatus.getUpdatedAt());
        
        return response;
    }
}