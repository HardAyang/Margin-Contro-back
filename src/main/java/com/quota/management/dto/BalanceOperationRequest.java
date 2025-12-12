package com.quota.management.dto;

import lombok.Data;

/**
 * 余额操作请求DTO
 */
@Data
public class BalanceOperationRequest {

    /**
     * 单位ID
     */
    private Long orgId;

    /**
     * 操作金额
     */
    private Integer amount;

    /**
     * 操作类型（INCREASE:增加 DECREASE:减少）
     */
    private String operationType;

    /**
     * 备注
     */
    private String remark;

}