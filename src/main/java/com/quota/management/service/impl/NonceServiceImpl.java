package com.quota.management.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.quota.management.entity.Nonce;
import com.quota.management.mapper.NonceMapper;
import com.quota.management.service.NonceService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * Nonce服务实现
 */
@Slf4j
@Service
public class NonceServiceImpl extends ServiceImpl<NonceMapper, Nonce> implements NonceService {

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean validateAndSaveNonce(String nonce, int expireMinutes) {
        if (nonce == null || nonce.trim().isEmpty()) {
            return false;
        }

        try {
            // 检查nonce是否已存在
            int existsCount = baseMapper.existsByNonce(nonce);
            if (existsCount > 0) {
                log.warn("Nonce重复: {}", nonce);
                return false;
            }

            // 保存nonce记录
            Nonce nonceEntity = new Nonce();
            nonceEntity.setNonce(nonce);
            nonceEntity.setExpireTime(LocalDateTime.now().plusMinutes(expireMinutes));
            save(nonceEntity);

            return true;
        } catch (Exception e) {
            log.error("验证和保存Nonce失败: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    @Scheduled(fixedRate = 300000) // 5分钟清理一次
    @Transactional(rollbackFor = Exception.class)
    public void cleanExpiredNonces() {
        try {
            int deletedCount = baseMapper.deleteExpiredNonces(LocalDateTime.now());
            if (deletedCount > 0) {
                log.info("清理过期Nonce记录: {} 条", deletedCount);
            }
        } catch (Exception e) {
            log.error("清理过期Nonce记录失败: {}", e.getMessage(), e);
        }
    }

}