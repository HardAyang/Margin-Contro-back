package com.quota.management.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * 时间戳工具类
 */
@Slf4j
@Component
public class TimestampUtil {

    @Value("${api.security.timestamp-validity}")
    private Long timestampValidity;

    /**
     * 验证时间戳是否在有效期内
     *
     * @param timestamp 时间戳
     * @return 是否有效
     */
    public boolean validateTimestamp(long timestamp) {
        try {
            long currentTime = System.currentTimeMillis();
            long timeDiff = Math.abs(currentTime - timestamp);

            boolean isValid = timeDiff <= timestampValidity;
            log.debug("时间戳验证: 当前时间={}, 请求时间={}, 差值={}ms, 有效性={}",
                     currentTime, timestamp, timeDiff, isValid);

            return isValid;
        } catch (Exception e) {
            log.error("时间戳验证失败: {}", e.getMessage(), e);
            return false;
        }
    }

    /**
     * 验证时间戳是否在有效期内（指定有效期）
     *
     * @param timestamp 时间戳
     * @param validityMs 有效期（毫秒）
     * @return 是否有效
     */
    public boolean validateTimestamp(long timestamp, long validityMs) {
        try {
            long currentTime = System.currentTimeMillis();
            long timeDiff = Math.abs(currentTime - timestamp);

            return timeDiff <= validityMs;
        } catch (Exception e) {
            log.error("时间戳验证失败: {}", e.getMessage(), e);
            return false;
        }
    }

    /**
     * 获取当前时间戳
     *
     * @return 当前时间戳（毫秒）
     */
    public long getCurrentTimestamp() {
        return System.currentTimeMillis();
    }

    /**
     * 检查时间戳是否为空或无效
     *
     * @param timestamp 时间戳
     * @return 是否无效
     */
    public boolean isInvalidTimestamp(Long timestamp) {
        return timestamp == null || timestamp <= 0;
    }

    /**
     * 获取时间差描述
     *
     * @param timestamp 时间戳
     * @return 时间差描述
     */
    public String getTimeDiffDescription(long timestamp) {
        long currentTime = System.currentTimeMillis();
        long diff = Math.abs(currentTime - timestamp);

        if (diff < 1000) {
            return diff + "ms";
        } else if (diff < 60000) {
            return (diff / 1000) + "s";
        } else if (diff < 3600000) {
            return (diff / 60000) + "min";
        } else {
            return (diff / 3600000) + "h";
        }
    }

}