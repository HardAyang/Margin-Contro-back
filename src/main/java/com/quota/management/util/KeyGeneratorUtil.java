package com.quota.management.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Key生成工具类
 */
@Slf4j
@Component
public class KeyGeneratorUtil {

    private static final String ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final int KEY_LENGTH = 8;
    private static final AtomicInteger sequence = new AtomicInteger(0);

    private final SecureRandom random = new SecureRandom();

    /**
     * 生成唯一的单位Key
     * 格式：KEY + 6位随机字符
     *
     * @return 单位Key
     */
    public String generateOrgKey() {
        StringBuilder keyBuilder = new StringBuilder("KEY");

        // 生成6位随机字符（数字和大写字母）
        for (int i = 0; i < KEY_LENGTH; i++) {
            int index = random.nextInt(ALPHABET.length());
            keyBuilder.append(ALPHABET.charAt(index));
        }

        String key = keyBuilder.toString();
        log.debug("生成单位Key: {}", key);
        return key;
    }

    /**
     * 生成带序号的单位Key
     * 格式：KEY + 3位序号 + 4位随机字符
     *
     * @return 单位Key
     */
    public String generateOrgKeyWithSequence() {
        int seq = sequence.incrementAndGet() % 1000; // 保持3位数

        StringBuilder keyBuilder = new StringBuilder("KEY");

        // 添加3位序号（补0）
        keyBuilder.append(String.format("%03d", seq));

        // 生成4位随机字符
        for (int i = 0; i < 4; i++) {
            int index = random.nextInt(ALPHABET.length());
            keyBuilder.append(ALPHABET.charAt(index));
        }

        String key = keyBuilder.toString();
        log.debug("生成单位Key(带序号): {}", key);
        return key;
    }

    /**
     * 生成指定长度的随机字符串
     *
     * @param length 长度
     * @return 随机字符串
     */
    public String generateRandomString(int length) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) {
            int index = random.nextInt(ALPHABET.length());
            sb.append(ALPHABET.charAt(index));
        }
        return sb.toString();
    }

    /**
     * 生成随机数字字符串
     *
     * @param length 长度
     * @return 随机数字字符串
     */
    public String generateRandomNumber(int length) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) {
            sb.append(random.nextInt(10));
        }
        return sb.toString();
    }

    /**
     * 生成Nonce
     *
     * @return nonce字符串
     */
    public String generateNonce() {
        // 使用时间戳 + 随机数确保唯一性
        long timestamp = System.currentTimeMillis();
        int randomNum = random.nextInt(10000);

        return String.format("%d%04d", timestamp, randomNum);
    }

    /**
     * 验证Key格式
     *
     * @param key 待验证的Key
     * @return 是否有效
     */
    public boolean validateKeyFormat(String key) {
        if (key == null || key.length() != 11) {
            return false;
        }

        // 检查前缀
        if (!key.startsWith("KEY")) {
            return false;
        }

        // 检查后8位是否为数字或大写字母
        String suffix = key.substring(3);
        return suffix.matches("[A-Z0-9]+");
    }

    /**
     * 重置序号（一般用于测试）
     */
    public void resetSequence() {
        sequence.set(0);
    }

}