package com.quota.management.request;

import lombok.Data;


/**
 * 余额查询请求DTO
 */
@Data
public class BalanceQueryRequest {

    /**
     * 单位Key
     */
    private String orgKey;

    /**
     * 时间戳
     */
    private Long timestamp;

    /**
     * 防重放随机数
     */
    private String nonce;

    /**
     * 签名
     */
    private String signature;

}