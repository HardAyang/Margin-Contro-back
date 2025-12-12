package com.quota.management.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * API请求记录实体
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("api_request_logs")
public class ApiRequestLog {

    /**
     * 记录ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 单位Key
     */
    @TableField("org_key")
    private String orgKey;

    /**
     * API路径
     */
    @TableField("api_path")
    private String apiPath;

    /**
     * 请求方法
     */
    @TableField("request_method")
    private String requestMethod;

    /**
     * 请求数据
     */
    @TableField("request_data")
    private String requestData;

    /**
     * 响应数据
     */
    @TableField("response_data")
    private String responseData;

    /**
     * 请求签名
     */
    @TableField("signature")
    private String signature;

    /**
     * 防重放nonce
     */
    @TableField("nonce")
    private String nonce;

    /**
     * 时间戳
     */
    @TableField("timestamp")
    private Long timestamp;

    /**
     * 客户端IP
     */
    @TableField("ip_address")
    private String ipAddress;

    /**
     * 执行时间（毫秒）
     */
    @TableField("execution_time")
    private Long executionTime;

    /**
     * 状态（1:成功 0:失败）
     */
    @TableField("status")
    private Integer status;

    /**
     * 错误信息
     */
    @TableField("error_message")
    private String errorMessage;

    /**
     * 创建时间
     */
    @TableField(value = "created_time", fill = FieldFill.INSERT)
    private LocalDateTime createdTime;

}