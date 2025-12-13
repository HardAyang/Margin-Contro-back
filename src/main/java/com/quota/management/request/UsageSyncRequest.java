package com.quota.management.request;

import lombok.Data;


/**
 * 使用量同步请求DTO
 */
@Data
public class UsageSyncRequest {

    /**
     * 单位Key
     */
    private String orgKey;

    /**
     * 全部使用量
     */
    private Integer usage;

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