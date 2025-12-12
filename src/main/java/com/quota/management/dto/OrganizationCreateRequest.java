package com.quota.management.dto;

import lombok.Data;


/**
 * 单位创建请求DTO
 */
@Data
public class OrganizationCreateRequest {

    /**
     * 单位名称
     */
    private String name;

    /**
     * 单位描述
     */
    private String description;

    /**
     * 初始余额
     */
    private Integer initialBalance;

    /**
     * 总额度
     */
    private Integer totalQuota;

}