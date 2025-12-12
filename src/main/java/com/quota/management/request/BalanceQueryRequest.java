package com.quota.management.request;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * 余额查询请求DTO
 */
@Data
public class BalanceQueryRequest {

    /**
     * 单位Key
     */
    @NotBlank(message = "单位Key不能为空")
    private String orgKey;

    /**
     * 时间戳
     */
    @NotNull(message = "时间戳不能为空")
    private Long timestamp;

    /**
     * 防重放随机数
     */
    @NotBlank(message = "Nonce不能为空")
    private String nonce;

    /**
     * 签名
     */
    @NotBlank(message = "签名不能为空")
    private String signature;

}