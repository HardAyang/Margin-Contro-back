package com.quota.management.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.quota.management.entity.Nonce;

/**
 * Nonce服务接口
 */
public interface NonceService extends IService<Nonce> {

    /**
     * 验证并保存Nonce
     *
     * @param nonce nonce值
     * @param expireMinutes 有效期（分钟）
     * @return 是否验证通过（true:通过，false:重复或过期）
     */
    boolean validateAndSaveNonce(String nonce, int expireMinutes);

    /**
     * 清理过期的Nonce记录
     */
    void cleanExpiredNonces();

}