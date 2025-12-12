package com.quota.management.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 单位实体
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("organizations")
public class Organization {

    /**
     * 单位ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 单位名称
     */
    @TableField("name")
    private String name;

    /**
     * 单位唯一标识Key
     */
    @TableField("org_key")
    private String orgKey;

    /**
     * 单位描述
     */
    @TableField("description")
    private String description;

    /**
     * 当前余额
     */
    @TableField("balance")
    private Integer balance;

    /**
     * 总额度
     */
    @TableField("total_quota")
    private Integer totalQuota;

    /**
     * 状态（1:启用 0:禁用）
     */
    @TableField("status")
    private Integer status;

    /**
     * 创建时间
     */
    @TableField(value = "created_time", fill = FieldFill.INSERT)
    private LocalDateTime createdTime;

    /**
     * 更新时间
     */
    @TableField(value = "updated_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedTime;

    /**
     * 创建人ID
     */
    @TableField("created_by")
    private Long createdBy;

    /**
     * 更新人ID
     */
    @TableField("updated_by")
    private Long updatedBy;

    /**
     * 版本号（乐观锁）
     */
    @Version
    @TableField("version")
    private Integer version;

    /**
     * 逻辑删除标记（0:未删除 1:已删除）
     */
    @TableLogic
    @TableField("deleted")
    private Integer deleted;

}