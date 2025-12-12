package com.quota.management.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.quota.management.dto.OrganizationCreateRequest;
import com.quota.management.dto.OrganizationUpdateRequest;
import com.quota.management.entity.Organization;
import com.quota.management.vo.OrganizationVO;

/**
 * 单位服务接口
 */
public interface OrganizationService extends IService<Organization> {

    /**
     * 根据单位Key查询单位
     *
     * @param orgKey 单位Key
     * @return 单位信息
     */
    Organization findByOrgKey(String orgKey);

    /**
     * 分页查询单位列表
     *
     * @param page 分页参数
     * @param name 单位名称（模糊查询）
     * @param status 状态筛选
     * @return 分页结果
     */
    Page<OrganizationVO> getOrganizationPage(Page<Organization> page, String name, Integer status);

    /**
     * 创建单位
     *
     * @param request 创建请求
     * @param currentUserId 当前操作用户ID
     * @return 单位信息
     */
    OrganizationVO createOrganization(OrganizationCreateRequest request, Long currentUserId);

    /**
     * 更新单位
     *
     * @param id 单位ID
     * @param request 更新请求
     * @param currentUserId 当前操作用户ID
     * @return 单位信息
     */
    OrganizationVO updateOrganization(Long id, OrganizationUpdateRequest request, Long currentUserId);

    /**
     * 删除单位
     *
     * @param id 单位ID
     * @param currentUserId 当前操作用户ID
     */
    void deleteOrganization(Long id, Long currentUserId);

    /**
     * 更新单位状态
     *
     * @param id 单位ID
     * @param status 状态
     * @param currentUserId 当前操作用户ID
     */
    void updateOrganizationStatus(Long id, Integer status, Long currentUserId);

    /**
     * 获取单位当前余额
     *
     * @param orgId 单位ID
     * @return 余额信息
     */
    Integer getOrganizationBalance(Long orgId);

    /**
     * 检查单位名称是否存在
     *
     * @param name 单位名称
     * @param excludeId 排除的单位ID
     * @return 是否存在
     */
    boolean checkNameExists(String name, Long excludeId);

    /**
     * 实体转VO
     *
     * @param organization 单位实体
     * @return 单位VO
     */
    OrganizationVO convertToVO(Organization organization);

}