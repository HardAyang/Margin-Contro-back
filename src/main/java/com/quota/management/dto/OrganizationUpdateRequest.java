package com.quota.management.dto;

import lombok.Data;

import jakarta.validation.constraints.Size;

/**
 * 单位更新请求DTO
 */
@Data
public class OrganizationUpdateRequest {

    /**
     * 单位名称
     */
    @Size(max = 100, message = "单位名称长度不能超过100个字符")
    private String name;

    /**
     * 单位描述
     */
    @Size(max = 500, message = "单位描述长度不能超过500个字符")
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