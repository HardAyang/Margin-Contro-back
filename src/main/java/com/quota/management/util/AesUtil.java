package com.quota.management.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * AES加密工具类
 */
@Slf4j
@Component
public class AesUtil {

    @Value("${api.security.aes-secret}")
    private String aesSecret;

    @Value("${api.security.aes-iv}")
    private String aesIv;

    private static final String ALGORITHM = "AES";
    private static final String TRANSFORMATION = "AES/CBC/PKCS5Padding";

    /**
     * AES加密
     *
     * @param data 待加密数据
     * @return 加密后的Base64字符串
     */
    public String encrypt(String data) throws Exception {
        return encrypt(data, aesSecret, aesIv);
    }

    /**
     * AES解密
     *
     * @param encryptedData 加密的Base64字符串
     * @return 解密后的原始数据
     */
    public String decrypt(String encryptedData) throws Exception {
        return decrypt(encryptedData, aesSecret, aesIv);
    }

    /**
     * AES加密（指定密钥和IV）
     *
     * @param data 待加密数据
     * @param key 加密密钥
     * @param iv 初始向量
     * @return 加密后的Base64字符串
     */
    public String encrypt(String data, String key, String iv) throws Exception {
        try {
            // 确保密钥长度为32字节（256位）
            byte[] keyBytes = key.getBytes(StandardCharsets.UTF_8);
            byte[] keyBytes32 = new byte[32];
            System.arraycopy(keyBytes, 0, keyBytes32, 0, Math.min(keyBytes.length, 32));

            // 确保IV长度为16字节（128位）
            byte[] ivBytes = iv.getBytes(StandardCharsets.UTF_8);
            byte[] ivBytes16 = new byte[16];
            System.arraycopy(ivBytes, 0, ivBytes16, 0, Math.min(ivBytes.length, 16));

            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            SecretKeySpec keySpec = new SecretKeySpec(keyBytes32, ALGORITHM);
            IvParameterSpec ivSpec = new IvParameterSpec(ivBytes16);

            cipher.init(Cipher.ENCRYPT_MODE, keySpec, ivSpec);
            byte[] encrypted = cipher.doFinal(data.getBytes(StandardCharsets.UTF_8));

            return Base64.getEncoder().encodeToString(encrypted);
        } catch (Exception e) {
            log.error("AES加密失败: {}", e.getMessage(), e);
            throw new Exception("AES加密失败: " + e.getMessage());
        }
    }

    /**
     * AES解密（指定密钥和IV）
     *
     * @param encryptedData 加密的Base64字符串
     * @param key 加密密钥
     * @param iv 初始向量
     * @return 解密后的原始数据
     */
    public String decrypt(String encryptedData, String key, String iv) throws Exception {
        try {
            // 确保密钥长度为32字节（256位）
            byte[] keyBytes = key.getBytes(StandardCharsets.UTF_8);
            byte[] keyBytes32 = new byte[32];
            System.arraycopy(keyBytes, 0, keyBytes32, 0, Math.min(keyBytes.length, 32));

            // 确保IV长度为16字节（128位）
            byte[] ivBytes = iv.getBytes(StandardCharsets.UTF_8);
            byte[] ivBytes16 = new byte[16];
            System.arraycopy(ivBytes, 0, ivBytes16, 0, Math.min(ivBytes.length, 16));

            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            SecretKeySpec keySpec = new SecretKeySpec(keyBytes32, ALGORITHM);
            IvParameterSpec ivSpec = new IvParameterSpec(ivBytes16);

            cipher.init(Cipher.DECRYPT_MODE, keySpec, ivSpec);
            byte[] decrypted = cipher.doFinal(Base64.getDecoder().decode(encryptedData));

            return new String(decrypted, StandardCharsets.UTF_8);
        } catch (Exception e) {
            log.error("AES解密失败: {}", e.getMessage(), e);
            throw new Exception("AES解密失败: " + e.getMessage());
        }
    }

    /**
     * 验证密钥格式
     */
    public boolean validateKey(String key) {
        return key != null && key.length() >= 16;
    }

    /**
     * 验证IV格式
     */
    public boolean validateIv(String iv) {
        return iv != null && iv.length() >= 16;
    }

}