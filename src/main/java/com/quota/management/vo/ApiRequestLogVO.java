package com.quota.management.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * API请求记录视图对象
 */
@Data
public class ApiRequestLogVO {

    /**
     * 记录ID
     */
    private Long id;

    /**
     * 单位Key
     */
    private String orgKey;

    /**
     * API路径
     */
    private String apiPath;

    /**
     * 请求方法
     */
    private String requestMethod;

    /**
     * 请求数据
     */
    private String requestData;

    /**
     * 客户端IP
     */
    private String ipAddress;

    /**
     * 执行时间（毫秒）
     */
    private Long executionTime;

    /**
     * 状态（1:成功 0:失败）
     */
    private Integer status;

    /**
     * 状态描述
     */
    private String statusDesc;

    /**
     * 错误信息
     */
    private String errorMessage;

    /**
     * 创建时间
     */
    private LocalDateTime createdTime;

}