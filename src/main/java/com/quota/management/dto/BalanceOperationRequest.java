package com.quota.management.dto;

import lombok.Data;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * 余额操作请求DTO
 */
@Data
public class BalanceOperationRequest {

    /**
     * 单位ID
     */
    @NotNull(message = "单位ID不能为空")
    private Long orgId;

    /**
     * 操作金额
     */
    @NotNull(message = "操作金额不能为空")
    @Min(value = 1, message = "操作金额必须大于0")
    private Integer amount;

    /**
     * 操作类型（INCREASE:增加 DECREASE:减少）
     */
    @NotNull(message = "操作类型不能为空")
    private String operationType;

    /**
     * 备注
     */
    @Size(max = 500, message = "备注长度不能超过500个字符")
    private String remark;

}