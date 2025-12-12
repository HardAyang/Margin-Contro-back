package com.quota.management.util;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.digest.DigestUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.Map;
import java.util.TreeMap;

/**
 * 签名工具类
 */
@Slf4j
@Component
public class SignatureUtil {

    @Value("${api.security.sign-secret}")
    private String signSecret;

    /**
     * 生成签名
     *
     * @param params 参数Map
     * @return 签名字符串
     */
    public String generateSignature(Map<String, String> params) {
        return generateSignature(params, signSecret);
    }

    /**
     * 生成签名（指定密钥）
     *
     * @param params 参数Map
     * @param secret 签名密钥
     * @return 签名字符串
     */
    public String generateSignature(Map<String, String> params, String secret) {
        try {
            // 1. 过滤空值参数
            TreeMap<String, String> sortedParams = new TreeMap<>();
            for (Map.Entry<String, String> entry : params.entrySet()) {
                if (StringUtils.hasText(entry.getKey()) && StringUtils.hasText(entry.getValue())) {
                    sortedParams.put(entry.getKey(), entry.getValue());
                }
            }

            // 2. 按参数名排序
            StringBuilder sb = new StringBuilder();
            for (Map.Entry<String, String> entry : sortedParams.entrySet()) {
                sb.append(entry.getKey()).append("=").append(entry.getValue()).append("&");
            }

            // 3. 移除最后一个&
            if (sb.length() > 0) {
                sb.setLength(sb.length() - 1);
            }

            // 4. 拼接密钥
            sb.append(secret);

            // 5. MD5加密并转为大写
            String signData = sb.toString();
            String signature = DigestUtils.md5DigestAsHex(signData.getBytes()).toUpperCase();

            log.debug("签名数据: {}, 签名结果: {}", signData, signature);
            return signature;
        } catch (Exception e) {
            log.error("生成签名失败: {}", e.getMessage(), e);
            throw new RuntimeException("生成签名失败: " + e.getMessage());
        }
    }

    /**
     * 生成签名（JSON字符串）
     *
     * @param jsonData JSON字符串
     * @return 签名字符串
     */
    public String generateSignature(String jsonData) {
        return generateSignature(jsonData, signSecret);
    }

    /**
     * 生成签名（JSON字符串，指定密钥）
     *
     * @param jsonData JSON字符串
     * @param secret 签名密钥
     * @return 签名字符串
     */
    public String generateSignature(String jsonData, String secret) {
        try {
            String signData = jsonData + secret;
            return DigestUtils.md5DigestAsHex(signData.getBytes()).toUpperCase();
        } catch (Exception e) {
            log.error("生成签名失败: {}", e.getMessage(), e);
            throw new RuntimeException("生成签名失败: " + e.getMessage());
        }
    }

    /**
     * 验证签名
     *
     * @param params 参数Map
     * @param signature 待验证的签名
     * @return 验证结果
     */
    public boolean verifySignature(Map<String, String> params, String signature) {
        try {
            if (!StringUtils.hasText(signature)) {
                return false;
            }

            String expectedSignature = generateSignature(params);
            return expectedSignature.equals(signature);
        } catch (Exception e) {
            log.error("验证签名失败: {}", e.getMessage(), e);
            return false;
        }
    }

    /**
     * 验证签名（指定密钥）
     *
     * @param params 参数Map
     * @param signature 待验证的签名
     * @param secret 签名密钥
     * @return 验证结果
     */
    public boolean verifySignature(Map<String, String> params, String signature, String secret) {
        try {
            if (!StringUtils.hasText(signature)) {
                return false;
            }

            String expectedSignature = generateSignature(params, secret);
            return expectedSignature.equals(signature);
        } catch (Exception e) {
            log.error("验证签名失败: {}", e.getMessage(), e);
            return false;
        }
    }

    /**
     * 验证签名（JSON字符串）
     *
     * @param jsonData JSON字符串
     * @param signature 待验证的签名
     * @return 验证结果
     */
    public boolean verifySignature(String jsonData, String signature) {
        try {
            if (!StringUtils.hasText(signature)) {
                return false;
            }

            String expectedSignature = generateSignature(jsonData);
            return expectedSignature.equals(signature);
        } catch (Exception e) {
            log.error("验证签名失败: {}", e.getMessage(), e);
            return false;
        }
    }

    /**
     * 验证签名格式
     *
     * @param signature 签名
     * @return 是否有效
     */
    public boolean validateSignatureFormat(String signature) {
        return StringUtils.hasText(signature)
               && signature.length() == 32
               && signature.matches("[A-F0-9]+");
    }

}