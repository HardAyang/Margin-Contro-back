package com.quota.management.dto;

import lombok.Data;

/**
 * 单位更新请求DTO
 */
@Data
public class OrganizationUpdateRequest {

    /**
     * 单位名称
     */
    private String name;

    /**
     * 单位描述
     */
    private String description;

    /**
     * 总额度
     */
    private Integer totalQuota;

    /**
     * 状态（1:启用 0:禁用）
     */
    private Integer status;

}