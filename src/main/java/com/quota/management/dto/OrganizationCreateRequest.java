package com.quota.management.dto;

import lombok.Data;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 单位创建请求DTO
 */
@Data
public class OrganizationCreateRequest {

    /**
     * 单位名称
     */
    @NotBlank(message = "单位名称不能为空")
    @Size(max = 100, message = "单位名称长度不能超过100个字符")
    private String name;

    /**
     * 单位描述
     */
    @Size(max = 500, message = "单位描述长度不能超过500个字符")
    private String description;

    /**
     * 初始余额
     */
    @Min(value = 0, message = "初始余额不能为负数")
    private Integer initialBalance;

    /**
     * 总额度
     */
    @Min(value = 0, message = "总额度不能为负数")
    private Integer totalQuota;

}