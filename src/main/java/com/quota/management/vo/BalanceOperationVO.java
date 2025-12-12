package com.quota.management.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 余额操作记录视图对象
 */
@Data
public class BalanceOperationVO {

    /**
     * 操作记录ID
     */
    private Long id;

    /**
     * 单位ID
     */
    private Long orgId;

    /**
     * 单位Key
     */
    private String orgKey;

    /**
     * 单位名称
     */
    private String orgName;

    /**
     * 操作类型（INCREASE:增加 DECREASE:减少）
     */
    private String operationType;

    /**
     * 操作类型描述
     */
    private String operationTypeDesc;

    /**
     * 操作金额
     */
    private Integer amount;

    /**
     * 操作前余额
     */
    private Integer balanceBefore;

    /**
     * 操作后余额
     */
    private Integer balanceAfter;

    /**
     * 备注
     */
    private String remark;

    /**
     * 操作人ID
     */
    private Long operatorId;

    /**
     * 操作人姓名
     */
    private String operatorName;

    /**
     * 创建时间
     */
    private LocalDateTime createdTime;

}