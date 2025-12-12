package com.quota.management.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 单位视图对象
 */
@Data
public class OrganizationVO {

    /**
     * 单位ID
     */
    private Long id;

    /**
     * 单位名称
     */
    private String name;

    /**
     * 单位Key
     */
    private String orgKey;

    /**
     * 单位描述
     */
    private String description;

    /**
     * 当前余额
     */
    private Integer balance;

    /**
     * 总额度
     */
    private Integer totalQuota;

    /**
     * 余额使用率
     */
    private Double usageRate;

    /**
     * 状态（1:启用 0:禁用）
     */
    private Integer status;

    /**
     * 状态描述
     */
    private String statusDesc;

    /**
     * 创建时间
     */
    private LocalDateTime createdTime;

    /**
     * 更新时间
     */
    private LocalDateTime updatedTime;

}