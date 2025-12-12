package com.quota.management.interceptor;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * API频率限制拦截器
 */
@Slf4j
@Component
public class RateLimitInterceptor implements HandlerInterceptor {

    @Value("${api.security.rate-limit.enabled:true}")
    private boolean enabled;

    @Value("${api.security.rate-limit.requests-per-minute:100}")
    private int requestsPerMinute;

    // 存储每个IP的请求计数和时间戳
    private final ConcurrentHashMap<String, RateLimitInfo> rateLimitMap = new ConcurrentHashMap<>();

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if (!enabled) {
            return true;
        }

        // 只对对外API进行频率限制
        String uri = request.getRequestURI();
        if (!uri.startsWith("/api/public/")) {
            return true;
        }

        String clientIp = getClientIp(request);
        long currentTime = System.currentTimeMillis();

        // 清理过期记录
        cleanExpiredRecords(currentTime);

        // 检查请求频率
        RateLimitInfo info = rateLimitMap.computeIfAbsent(clientIp, k -> new RateLimitInfo(currentTime));

        if (currentTime - info.getFirstRequestTime() > 60000) { // 超过1分钟，重置
            info.setCount(1);
            info.setFirstRequestTime(currentTime);
        } else {
            info.incrementCount();
        }

        if (info.getCount() > requestsPerMinute) {
            log.warn("API频率限制触发: IP={}, 请求数={}, 限制={}", clientIp, info.getCount(), requestsPerMinute);

            response.setContentType("application/json;charset=UTF-8");
            response.setStatus(429);
            response.getWriter().write("{\"code\":429,\"message\":\"请求过于频繁，请稍后再试\"}");
            return false;
        }

        return true;
    }

    /**
     * 清理过期记录
     */
    private void cleanExpiredRecords(long currentTime) {
        rateLimitMap.entrySet().removeIf(entry ->
            currentTime - entry.getValue().getFirstRequestTime() > 60000
        );
    }

    /**
     * 获取客户端IP
     */
    private String getClientIp(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty() && !"unknown".equalsIgnoreCase(xForwardedFor)) {
            return xForwardedFor.split(",")[0].trim();
        }

        String xRealIp = request.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty() && !"unknown".equalsIgnoreCase(xRealIp)) {
            return xRealIp;
        }

        return request.getRemoteAddr();
    }

    /**
     * 频率限制信息
     */
    private static class RateLimitInfo {
        private int count;
        private long firstRequestTime;

        public RateLimitInfo(long firstRequestTime) {
            this.count = 1;
            this.firstRequestTime = firstRequestTime;
        }

        public int getCount() {
            return count;
        }

        public void incrementCount() {
            this.count++;
        }

        public void setCount(int count) {
            this.count = count;
        }

        public long getFirstRequestTime() {
            return firstRequestTime;
        }

        public void setFirstRequestTime(long firstRequestTime) {
            this.firstRequestTime = firstRequestTime;
        }
    }

}