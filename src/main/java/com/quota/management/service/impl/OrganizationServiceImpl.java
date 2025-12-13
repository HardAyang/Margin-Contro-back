package com.quota.management.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.quota.management.common.BusinessException;
import com.quota.management.dto.OrganizationCreateRequest;
import com.quota.management.dto.OrganizationUpdateRequest;
import com.quota.management.entity.Organization;
import com.quota.management.mapper.BalanceOperationMapper;
import com.quota.management.mapper.OrganizationMapper;
import com.quota.management.service.BalanceOperationService;
import com.quota.management.service.OrganizationService;
import org.springframework.context.annotation.Lazy;
import com.quota.management.util.KeyGeneratorUtil;
import com.quota.management.vo.OrganizationVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import com.quota.management.util.EnhancedBeanUtils;



/**
 * 单位服务实现
 */
@Slf4j
@Service
public class OrganizationServiceImpl extends ServiceImpl<OrganizationMapper, Organization> implements OrganizationService {

    private final KeyGeneratorUtil keyGeneratorUtil;
    private final BalanceOperationService balanceOperationService;
    private final BalanceOperationMapper balanceOperationMapper;

    public OrganizationServiceImpl(KeyGeneratorUtil keyGeneratorUtil, 
                                @Lazy BalanceOperationService balanceOperationService,
                                BalanceOperationMapper balanceOperationMapper) {
        this.keyGeneratorUtil = keyGeneratorUtil;
        this.balanceOperationService = balanceOperationService;
        this.balanceOperationMapper = balanceOperationMapper;
    }

    @Override
    public Organization findByOrgKey(String orgKey) {
        return baseMapper.findByOrgKey(orgKey);
    }

    @Override
    public Page<OrganizationVO> getOrganizationPage(Page<Organization> page, String name, Integer status) {
        return (Page<OrganizationVO>)baseMapper.selectOrganizationPage(page, name, status).convert(this::convertToVO);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrganizationVO createOrganization(OrganizationCreateRequest request, Long currentUserId) {
        // 检查名称是否已存在
        if (checkNameExists(request.getName(), null)) {
            throw new BusinessException("单位名称已存在");
        }

        Organization organization = new Organization();
        EnhancedBeanUtils.copyPropertiesIgnoreNull(request, organization);

        // 生成唯一Key
        String orgKey;
        int retryCount = 0;
        do {
            orgKey = keyGeneratorUtil.generateOrgKey();
            retryCount++;
            if (retryCount > 10) {
                throw new BusinessException("生成单位Key失败，请重试");
            }
        } while (findByOrgKey(orgKey) != null);

        organization.setOrgKey(orgKey);
        organization.setBalance(request.getInitialBalance() != null ? request.getInitialBalance() : 0);
        organization.setTotalQuota(request.getTotalQuota() != null ? request.getTotalQuota() : request.getInitialBalance());
        organization.setStatus(1); // 默认启用
        organization.setCreatedBy(currentUserId);
        organization.setUpdatedBy(currentUserId);

        save(organization);

        // 如果有初始余额，记录操作
        if (organization.getBalance() > 0) {
            balanceOperationService.recordInitialBalance(organization, currentUserId);
        }

        log.info("创建单位成功: {} - {}", orgKey, organization.getName());
        return convertToVO(organization);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrganizationVO updateOrganization(Long id, OrganizationUpdateRequest request, Long currentUserId) {
        Organization organization = getById(id);
        if (organization == null || organization.getDeleted() == 1) {
            throw new BusinessException("单位不存在");
        }

        EnhancedBeanUtils.copyPropertiesIgnoreNull(request, organization);
        organization.setUpdatedBy(currentUserId);

        updateById(organization);
        log.info("更新单位成功: {} - {}", organization.getOrgKey(), organization.getName());

        return convertToVO(organization);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteOrganization(Long id, Long currentUserId) {
        Organization organization = getById(id);
        if (organization == null || organization.getDeleted() == 1) {
            throw new BusinessException("单位不存在");
        }

        // 检查是否有余额
        if (organization.getBalance() > 0) {
            throw new BusinessException("单位仍有余额，无法删除");
        }

        // 检查是否有操作记录
        int operationCount = baseMapper.countBalanceOperations(id);
        if (operationCount > 0) {
            throw new BusinessException("单位存在操作记录，无法删除");
        }

        // 软删除
        organization.setDeleted(1);
        organization.setUpdatedBy(currentUserId);
        updateById(organization);

        log.info("删除单位成功: {} - {}", organization.getOrgKey(), organization.getName());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateOrganizationStatus(Long id, Integer status, Long currentUserId) {
        Organization organization = getById(id);
        if (organization == null || organization.getDeleted() == 1) {
            throw new BusinessException("单位不存在");
        }

        organization.setStatus(status);
        organization.setUpdatedBy(currentUserId);
        updateById(organization);

        log.info("更新单位状态成功: {} - {}, status: {}",
                organization.getOrgKey(), organization.getName(), status);
    }

    @Override
    public Integer getOrganizationBalance(Long orgId) {
        Organization organization = getById(orgId);
        if (organization == null || organization.getDeleted() == 1) {
            throw new BusinessException("单位不存在");
        }
        return organization.getBalance();
    }

    @Override
    public boolean checkNameExists(String name, Long excludeId) {
        if (!StringUtils.hasText(name)) {
            return false;
        }

        LambdaQueryWrapper<Organization> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Organization::getName, name)
                   .eq(Organization::getDeleted, 0);

        if (excludeId != null) {
            queryWrapper.ne(Organization::getId, excludeId);
        }

        return count(queryWrapper) > 0;
    }

    @Override
    public OrganizationVO convertToVO(Organization organization) {
        if (organization == null) {
            return null;
        }

        OrganizationVO organizationVO = new OrganizationVO();
        EnhancedBeanUtils.copyPropertiesIgnoreNull(organization, organizationVO);

        // 设置状态描述
        organizationVO.setStatusDesc(organization.getStatus() == 1 ? "启用" : "禁用");

        // 计算使用率
        if (organization.getTotalQuota() != null && organization.getTotalQuota() > 0) {
            double usageRate = (double) organization.getBalance() / organization.getTotalQuota() * 100;
            organizationVO.setUsageRate(Math.round(usageRate * 100.0) / 100.0); // 保留两位小数
        }

        return organizationVO;
    }

}
