package com.ai.collection.customer.service;

import com.ai.collection.common.entity.Customer;
import com.ai.collection.common.entity.QualityDeposit;
import com.ai.collection.customer.dto.QualityDepositRequest;
import com.ai.collection.customer.dto.QualityDepositResponse;
import com.ai.collection.customer.dto.QualityDepositReleaseRequest;
import com.ai.collection.customer.repository.CustomerRepository;
import com.ai.collection.customer.repository.QualityDepositRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 质保金管理服务
 */
@Service
@Transactional
public class QualityDepositManagementService {
    
    private static final Logger logger = LoggerFactory.getLogger(QualityDepositManagementService.class);
    
    @Autowired
    private QualityDepositRepository qualityDepositRepository;
    
    @Autowired
    private CustomerRepository customerRepository;

    /**
     * 创建质保金记录
     */
    public QualityDepositResponse createQualityDeposit(QualityDepositRequest request) {
        logger.info("创建质保金记录，客户ID: {}, 合同号: {}", request.getCustomerId(), request.getContractNumber());
        
        // 验证客户存在
        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(() -> new IllegalArgumentException("客户不存在: " + request.getCustomerId()));
        
        // 验证质保金数据
        validateQualityDepositData(request);
        
        // 检查合同号是否重复
        List<QualityDeposit> existingDeposits = qualityDepositRepository.findByContractNumber(request.getContractNumber());
        if (!existingDeposits.isEmpty()) {
            throw new IllegalArgumentException("合同号已存在: " + request.getContractNumber());
        }
        
        // 创建质保金记录
        QualityDeposit qualityDeposit = new QualityDeposit(
                customer,
                request.getDepositAmount(),
                request.getDueDate(),
                request.getContractNumber(),
                request.getProjectName()
        );
        
        if (request.getDepositDate() != null) {
            qualityDeposit.setDepositDate(request.getDepositDate());
        }
        
        if (request.getRemarks() != null) {
            qualityDeposit.setRemarks(request.getRemarks());
        }
        
        if (request.getCreatedBy() != null) {
            qualityDeposit.setCreatedBy(request.getCreatedBy());
        }
        
        // 保存质保金记录
        qualityDeposit = qualityDepositRepository.save(qualityDeposit);
        
        logger.info("质保金记录创建成功，ID: {}, 客户: {}, 金额: {}", 
                qualityDeposit.getId(), customer.getCustomerName(), request.getDepositAmount());
        
        return convertToResponse(qualityDeposit);
    }

    /**
     * 验证质保金数据
     */
    private void validateQualityDepositData(QualityDepositRequest request) {
        // 验证到期日期
        if (request.getDueDate().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("质保金到期日不能早于当前日期");
        }
        
        // 验证质保金期限（通常不超过5年）
        if (request.getDueDate().isAfter(LocalDate.now().plusYears(5))) {
            throw new IllegalArgumentException("质保金期限不能超过5年");
        }
        
        // 验证质保金金额（最小1000元）
        if (request.getDepositAmount().compareTo(new BigDecimal("1000")) < 0) {
            throw new IllegalArgumentException("质保金金额不能少于1000元");
        }
        
        // 验证质保金金额（最大不超过1000万）
        if (request.getDepositAmount().compareTo(new BigDecimal("10000000")) > 0) {
            throw new IllegalArgumentException("质保金金额不能超过1000万元");
        }
    }

    /**
     * 更新质保金记录
     */
    public QualityDepositResponse updateQualityDeposit(Long depositId, QualityDepositRequest request) {
        logger.info("更新质保金记录，ID: {}", depositId);
        
        QualityDeposit qualityDeposit = qualityDepositRepository.findById(depositId)
                .orElseThrow(() -> new IllegalArgumentException("质保金记录不存在: " + depositId));
        
        // 验证更新权限
        if (!qualityDeposit.getIsActive()) {
            throw new IllegalStateException("非活跃质保金不能更新");
        }
        
        if (qualityDeposit.getReleaseDate() != null) {
            throw new IllegalStateException("已释放的质保金不能更新");
        }
        
        // 验证更新数据
        validateQualityDepositData(request);
        
        // 更新质保金信息
        qualityDeposit.setDepositAmount(request.getDepositAmount());
        qualityDeposit.setDueDate(request.getDueDate());
        qualityDeposit.setProjectName(request.getProjectName());
        
        if (request.getRemarks() != null) {
            qualityDeposit.setRemarks(request.getRemarks());
        }
        
        qualityDeposit = qualityDepositRepository.save(qualityDeposit);
        
        logger.info("质保金记录更新成功，ID: {}", depositId);
        
        return convertToResponse(qualityDeposit);
    }

    /**
     * 释放质保金
     */
    public QualityDepositResponse releaseQualityDeposit(Long depositId, QualityDepositReleaseRequest request) {
        logger.info("释放质保金，ID: {}, 释放金额: {}", depositId, request.getReleaseAmount());
        
        QualityDeposit qualityDeposit = qualityDepositRepository.findById(depositId)
                .orElseThrow(() -> new IllegalArgumentException("质保金记录不存在: " + depositId));
        
        // 验证释放条件
        if (!qualityDeposit.getIsActive()) {
            throw new IllegalStateException("非活跃质保金不能释放");
        }
        
        if (qualityDeposit.getReleaseDate() != null) {
            throw new IllegalStateException("质保金已经释放");
        }
        
        if (request.getReleaseAmount().compareTo(qualityDeposit.getDepositAmount()) > 0) {
            throw new IllegalArgumentException("释放金额不能超过质保金总额");
        }
        
        // 释放质保金
        qualityDeposit.release(request.getReleaseAmount());
        
        if (request.getReleaseReason() != null) {
            qualityDeposit.setRemarks(
                    (qualityDeposit.getRemarks() != null ? qualityDeposit.getRemarks() + "; " : "") +
                    "释放原因: " + request.getReleaseReason()
            );
        }
        
        qualityDeposit = qualityDepositRepository.save(qualityDeposit);
        
        logger.info("质保金释放成功，ID: {}, 释放金额: {}", depositId, request.getReleaseAmount());
        
        return convertToResponse(qualityDeposit);
    }

    /**
     * 获取客户的质保金记录
     */
    @Transactional(readOnly = true)
    public List<QualityDepositResponse> getCustomerQualityDeposits(Long customerId) {
        return qualityDepositRepository.findByCustomerId(customerId)
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    /**
     * 获取客户的活跃质保金记录
     */
    @Transactional(readOnly = true)
    public List<QualityDepositResponse> getCustomerActiveQualityDeposits(Long customerId) {
        return qualityDepositRepository.findByCustomerIdAndIsActiveTrue(customerId)
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    /**
     * 获取质保金详情
     */
    @Transactional(readOnly = true)
    public Optional<QualityDepositResponse> getQualityDepositById(Long depositId) {
        return qualityDepositRepository.findById(depositId)
                .map(this::convertToResponse);
    }

    /**
     * 获取即将到期的质保金（30天内到期）
     */
    @Transactional(readOnly = true)
    public List<QualityDepositResponse> getExpiringQualityDeposits() {
        LocalDate now = LocalDate.now();
        LocalDate thirtyDaysLater = now.plusDays(30);
        
        return qualityDepositRepository.findExpiringDeposits(now, thirtyDaysLater)
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    /**
     * 自动处理过期质保金
     */
    @Transactional
    public void processExpiredQualityDeposits() {
        logger.info("开始处理过期质保金");
        
        List<QualityDeposit> expiredDeposits = qualityDepositRepository
                .findExpiredActiveDeposits(LocalDate.now());
        
        for (QualityDeposit deposit : expiredDeposits) {
            deposit.setIsActive(false);
            deposit.setRemarks(
                    (deposit.getRemarks() != null ? deposit.getRemarks() + "; " : "") +
                    "自动处理: 质保金已到期"
            );
            qualityDepositRepository.save(deposit);
            
            logger.info("自动处理过期质保金，客户: {}, 合同号: {}, 到期日: {}", 
                    deposit.getCustomer().getCustomerName(), 
                    deposit.getContractNumber(), 
                    deposit.getDueDate());
        }
        
        logger.info("过期质保金处理完成，共处理 {} 条记录", expiredDeposits.size());
    }

    /**
     * 计算客户的总质保金金额
     */
    @Transactional(readOnly = true)
    public BigDecimal calculateCustomerTotalDeposit(Long customerId) {
        return qualityDepositRepository.calculateTotalActiveDepositByCustomerId(customerId);
    }

    /**
     * 计算客户在指定日期的有效质保金金额
     * 用于逾期金额计算时排除质保金
     */
    @Transactional(readOnly = true)
    public BigDecimal calculateEffectiveDepositAmount(Long customerId, LocalDate asOfDate) {
        // 获取客户的活跃质保金
        List<QualityDeposit> activeDeposits = qualityDepositRepository.findByCustomerIdAndIsActiveTrue(customerId);
        
        return activeDeposits.stream()
                .filter(deposit -> deposit.getDueDate().isAfter(asOfDate)) // 在指定日期后到期的质保金
                .map(QualityDeposit::getDepositAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * 根据合同号查找质保金
     */
    @Transactional(readOnly = true)
    public List<QualityDepositResponse> getQualityDepositsByContract(String contractNumber) {
        return qualityDepositRepository.findByContractNumber(contractNumber)
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    /**
     * 获取需要提醒的质保金（30天内到期）
     */
    @Transactional(readOnly = true)
    public List<QualityDepositResponse> getDepositsNeedingReminder() {
        LocalDate now = LocalDate.now();
        LocalDate reminderDate = now.plusDays(30);
        
        return qualityDepositRepository.findDepositsNeedingReminder(now, reminderDate)
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    /**
     * 转换为响应DTO
     */
    private QualityDepositResponse convertToResponse(QualityDeposit qualityDeposit) {
        Customer customer = qualityDeposit.getCustomer();
        
        QualityDepositResponse response = new QualityDepositResponse(
                qualityDeposit.getId(),
                customer.getId(),
                customer.getCustomerName(),
                customer.getCustomerCode(),
                qualityDeposit.getDepositAmount(),
                qualityDeposit.getContractNumber(),
                qualityDeposit.getProjectName(),
                qualityDeposit.getDueDate(),
                qualityDeposit.getDepositDate(),
                qualityDeposit.getIsActive()
        );
        
        response.setReleaseDate(qualityDeposit.getReleaseDate());
        response.setReleaseAmount(qualityDeposit.getReleaseAmount());
        response.setRemarks(qualityDeposit.getRemarks());
        response.setCreatedAt(qualityDeposit.getCreatedAt());
        response.setUpdatedAt(qualityDeposit.getUpdatedAt());
        response.setCreatedBy(qualityDeposit.getCreatedBy());
        response.setUpdatedBy(qualityDeposit.getUpdatedBy());
        
        return response;
    }
}