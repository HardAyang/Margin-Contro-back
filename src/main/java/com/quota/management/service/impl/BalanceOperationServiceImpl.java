package com.quota.management.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.quota.management.common.BusinessException;
import com.quota.management.dto.BalanceOperationRequest;
import com.quota.management.entity.BalanceOperation;
import com.quota.management.entity.Organization;
import com.quota.management.entity.User;
import com.quota.management.mapper.BalanceOperationMapper;
import com.quota.management.service.BalanceOperationService;
import com.quota.management.service.OrganizationService;
import com.quota.management.service.UserService;
import com.quota.management.util.EnhancedBeanUtils;
import com.quota.management.vo.BalanceOperationVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 余额操作服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BalanceOperationServiceImpl extends ServiceImpl<BalanceOperationMapper, BalanceOperation> implements BalanceOperationService {

    private final OrganizationService organizationService;
    private final UserService userService;

    @Override
    public Page<BalanceOperationVO> getOperationPage(Page<BalanceOperation> page,
                                                    Long orgId,
                                                    String orgKey,
                                                    String operationType,
                                                    LocalDateTime startTime,
                                                    LocalDateTime endTime) {
        return (Page<BalanceOperationVO>) baseMapper.selectOperationPage(page, orgId, orgKey, operationType, startTime, endTime)
                .convert(this::convertToVO);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public BalanceOperation increaseBalance(BalanceOperationRequest request,
                                          Long currentUserId,
                                          String currentUserName) {
        if (!"INCREASE".equals(request.getOperationType())) {
            throw new BusinessException("操作类型错误");
        }

        Organization organization = organizationService.getById(request.getOrgId());
        if (organization == null || organization.getDeleted() == 1) {
            throw new BusinessException("单位不存在");
        }

        if (organization.getStatus() == 0) {
            throw new BusinessException("单位已被禁用，无法进行余额操作");
        }

        int oldBalance = organization.getBalance();
        int newBalance = oldBalance + request.getAmount();

        // 更新单位余额
        organization.setBalance(newBalance);
        organizationService.updateById(organization);

        // 记录操作日志
        BalanceOperation operation = new BalanceOperation();
        operation.setOrgId(organization.getId());
        operation.setOrgKey(organization.getOrgKey());
        operation.setOperationType("INCREASE");
        operation.setAmount(request.getAmount());
        operation.setBalanceBefore(oldBalance);
        operation.setBalanceAfter(newBalance);
        operation.setRemark(request.getRemark());
        operation.setOperatorId(currentUserId);
        operation.setOperatorName(currentUserName);

        save(operation);

        log.info("增加余额成功: 单位={}, 增加金额={}, 余额: {} -> {}",
                organization.getOrgKey(), request.getAmount(), oldBalance, newBalance);

        return operation;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public BalanceOperation decreaseBalance(BalanceOperationRequest request,
                                          Long currentUserId,
                                          String currentUserName) {
        if (!"DECREASE".equals(request.getOperationType())) {
            throw new BusinessException("操作类型错误");
        }

        Organization organization = organizationService.getById(request.getOrgId());
        if (organization == null || organization.getDeleted() == 1) {
            throw new BusinessException("单位不存在");
        }

        if (organization.getStatus() == 0) {
            throw new BusinessException("单位已被禁用，无法进行余额操作");
        }

        // 检查余额是否充足
        if (organization.getBalance() < request.getAmount()) {
            throw new BusinessException("余额不足，当前余额：" + organization.getBalance());
        }

        int oldBalance = organization.getBalance();
        int newBalance = oldBalance - request.getAmount();

        // 更新单位余额
        organization.setBalance(newBalance);
        organizationService.updateById(organization);

        // 记录操作日志
        BalanceOperation operation = new BalanceOperation();
        operation.setOrgId(organization.getId());
        operation.setOrgKey(organization.getOrgKey());
        operation.setOperationType("DECREASE");
        operation.setAmount(request.getAmount());
        operation.setBalanceBefore(oldBalance);
        operation.setBalanceAfter(newBalance);
        operation.setRemark(request.getRemark());
        operation.setOperatorId(currentUserId);
        operation.setOperatorName(currentUserName);

        save(operation);

        log.info("减少余额成功: 单位={}, 减少金额={}, 余额: {} -> {}",
                organization.getOrgKey(), request.getAmount(), oldBalance, newBalance);

        return operation;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public BalanceOperation syncUsage(String orgKey, Integer usage) {
        if (usage <= 0) {
            throw new BusinessException("使用量必须大于0");
        }

        Organization organization = organizationService.findByOrgKey(orgKey);
        if (organization == null || organization.getDeleted() == 1) {
            throw new BusinessException("单位不存在");
        }

        if (organization.getStatus() == 0) {
            throw new BusinessException("单位已被禁用，无法同步使用量");
        }

        // 检查余额是否充足
        // if (organization.getBalance() < usage) {
        //     throw new BusinessException("余额不足，当前余额：" + organization.getBalance() + "，需要扣除：" + usage);
        // }

        int oldBalance = organization.getBalance();
        int newBalance = organization.getTotalQuota() - usage;
        
        // 更新单位余额
        organization.setBalance(newBalance);
        organizationService.updateById(organization);

        // 记录操作日志
        BalanceOperation operation = new BalanceOperation();
        operation.setOrgId(organization.getId());
        operation.setOrgKey(organization.getOrgKey());
        operation.setOperationType("DECREASE");
        operation.setAmount(usage);
        operation.setBalanceBefore(oldBalance);
        operation.setBalanceAfter(newBalance);
        operation.setRemark("同步余额");
        operation.setOperatorId(-1L); // 系统操作
        operation.setOperatorName("SYSTEM");

        save(operation);

        log.info("API使用量同步成功: 单位={}, 使用量={}, 余额: {} -> {}",
                orgKey, usage, oldBalance, newBalance);

        return operation;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void recordInitialBalance(Organization organization, Long currentUserId) {
        if (organization.getBalance() <= 0) {
            return;
        }

        User currentUser = userService.getById(currentUserId);
        String currentUserName = currentUser != null ? currentUser.getRealName() : "系统";

        BalanceOperation operation = new BalanceOperation();
        operation.setOrgId(organization.getId());
        operation.setOrgKey(organization.getOrgKey());
        operation.setOperationType("INCREASE");
        operation.setAmount(organization.getBalance());
        operation.setBalanceBefore(0);
        operation.setBalanceAfter(organization.getBalance());
        operation.setRemark("初始余额设置");
        operation.setOperatorId(currentUserId);
        operation.setOperatorName(currentUserName);

        save(operation);

        log.info("记录初始余额: 单位={}, 余额={}", organization.getOrgKey(), organization.getBalance());
    }

    @Override
    public boolean checkBalanceSufficient(Long orgId, Integer amount) {
        if (orgId == null || amount == null || amount <= 0) {
            return false;
        }

        Organization organization = organizationService.getById(orgId);
        if (organization == null || organization.getDeleted() == 1 || organization.getStatus() == 0) {
            return false;
        }

        return organization.getBalance() >= amount;
    }

    @Override
    public BalanceOperationVO convertToVO(BalanceOperation operation) {
        if (operation == null) {
            return null;
        }

        BalanceOperationVO operationVO = new BalanceOperationVO();
        EnhancedBeanUtils.copyPropertiesIgnoreNull(operation, operationVO);

        // 设置操作类型描述
        operationVO.setOperationTypeDesc("INCREASE".equals(operation.getOperationType()) ? "增加" : "减少");

        // 查询单位名称
        if (operation.getOrgId() != null) {
            Organization organization = organizationService.getById(operation.getOrgId());
            if (organization != null) {
                operationVO.setOrgName(organization.getName());
            }
        }

        return operationVO;
    }

}