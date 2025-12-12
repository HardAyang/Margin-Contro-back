package com.quota.management.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 余额操作记录实体
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("balance_operations")
public class BalanceOperation {

    /**
     * 操作记录ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 单位ID
     */
    @TableField("org_id")
    private Long orgId;

    /**
     * 单位Key
     */
    @TableField("org_key")
    private String orgKey;

    /**
     * 操作类型（INCREASE:增加 DECREASE:减少）
     */
    @TableField("operation_type")
    private String operationType;

    /**
     * 操作金额
     */
    @TableField("amount")
    private Integer amount;

    /**
     * 操作前余额
     */
    @TableField("balance_before")
    private Integer balanceBefore;

    /**
     * 操作后余额
     */
    @TableField("balance_after")
    private Integer balanceAfter;

    /**
     * 备注
     */
    @TableField("remark")
    private String remark;

    /**
     * 操作人ID
     */
    @TableField("operator_id")
    private Long operatorId;

    /**
     * 操作人姓名
     */
    @TableField("operator_name")
    private String operatorName;

    /**
     * 创建时间
     */
    @TableField(value = "created_time", fill = FieldFill.INSERT)
    private LocalDateTime createdTime;

}