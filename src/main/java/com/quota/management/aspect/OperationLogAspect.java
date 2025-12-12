package com.quota.management.aspect;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.quota.management.entity.OperationLog;
import com.quota.management.entity.User;
import com.quota.management.service.OperationLogService;
import com.quota.management.service.UserService;
import com.quota.management.util.JwtUtil;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;

/**
 * 操作日志切面
 */
@Slf4j
@Aspect
@Component
public class OperationLogAspect {

    @Autowired
    private OperationLogService operationLogService;

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private ObjectMapper objectMapper;


    /**
     * 环绕通知，记录操作日志
     */
    @Around("@annotation(operationLog)")
    public Object logOperation(ProceedingJoinPoint joinPoint, LogOperation operationLog) throws Throwable {
        long startTime = System.currentTimeMillis();
        Object result = null;
        Exception exception = null;

        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        HttpServletRequest request = attributes != null ? attributes.getRequest() : null;

        try {
            result = joinPoint.proceed();
            return result;
        } catch (Exception e) {
            exception = e;
            throw e;
        } finally {
            long endTime = System.currentTimeMillis();
            recordOperationLog(joinPoint, operationLog, result, exception, request, startTime, endTime);
        }
    }

    /**
     * 记录操作日志
     */
    private void recordOperationLog(ProceedingJoinPoint joinPoint, LogOperation operationLog,
                                   Object result, Exception exception, HttpServletRequest request,
                                   long startTime, long endTime) {
        try {
            OperationLog logRecord = new OperationLog();
            logRecord.setModule(operationLog.module());
            logRecord.setOperation(operationLog.description());

            if (request != null) {
                logRecord.setMethod(request.getMethod());
                logRecord.setRequestUrl(request.getRequestURL().toString());
                logRecord.setIpAddress(getClientIp(request));
                logRecord.setUserAgent(request.getHeader("User-Agent"));

                // 记录请求参数
                String requestParams = getRequestParams(joinPoint);
                logRecord.setRequestParams(requestParams);

                // 记录响应数据
                if (result != null) {
                    String responseData = objectMapper.writeValueAsString(result);
                    // 限制响应数据长度
                    if (responseData.length() > 1000) {
                        responseData = responseData.substring(0, 1000) + "...";
                    }
                    logRecord.setResponseData(responseData);
                }
            }

            // 记录操作人信息
            Long operatorId = getCurrentUserId();
            String operatorName = getCurrentUserName();

            if (operatorId != null) {
                logRecord.setOperatorId(operatorId);
                logRecord.setOperatorName(operatorName != null ? operatorName : "未知用户");
            } else {
                logRecord.setOperatorName("匿名用户");
            }

            // 记录执行时间和状态
            logRecord.setExecutionTime(endTime - startTime);
            logRecord.setStatus(exception == null ? 1 : 0);

            if (exception != null) {
                String errorMessage = exception.getMessage();
                if (errorMessage != null && errorMessage.length() > 500) {
                    errorMessage = errorMessage.substring(0, 500) + "...";
                }
                logRecord.setErrorMessage(errorMessage);
            }

            // 异步保存日志
            operationLogService.save(logRecord);

        } catch (Exception e) {
            log.error("记录操作日志失败: {}", e.getMessage(), e);
        }
    }

    /**
     * 获取请求参数
     */
    private String getRequestParams(ProceedingJoinPoint joinPoint) {
        try {
            Object[] args = joinPoint.getArgs();
            StringBuilder params = new StringBuilder();

            for (Object arg : args) {
                if (arg != null && !(arg instanceof HttpServletRequest)) {
                    String paramStr = objectMapper.writeValueAsString(arg);
                    if (params.length() > 0) {
                        params.append(", ");
                    }
                    params.append(paramStr);

                    // 限制参数长度
                    if (params.length() > 1000) {
                        params.setLength(1000);
                        params.append("...");
                        break;
                    }
                }
            }

            return params.toString();
        } catch (Exception e) {
            return "参数解析失败: " + e.getMessage();
        }
    }

    /**
     * 获取当前用户ID
     */
    private Long getCurrentUserId() {
        try {
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                HttpServletRequest request = attributes.getRequest();
                String token = extractToken(request);
                if (token != null) {
                    return jwtUtil.getUserIdFromToken(token);
                }
            }
        } catch (Exception e) {
            log.debug("获取当前用户ID失败: {}", e.getMessage());
        }
        return null;
    }

    /**
     * 获取当前用户名
     */
    private String getCurrentUserName() {
        try {
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                HttpServletRequest request = attributes.getRequest();
                String token = extractToken(request);
                if (token != null) {
                    String username = jwtUtil.getUsernameFromToken(token);
                    Long userId = jwtUtil.getUserIdFromToken(token);
                    if (userId != null) {
                        User user = userService.getById(userId);
                        return user != null ? user.getRealName() : username;
                    }
                    return username;
                }
            }
        } catch (Exception e) {
            log.debug("获取当前用户名失败: {}", e.getMessage());
        }
        return null;
    }

    /**
     * 从请求中提取token
     */
    private String extractToken(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }

    /**
     * 获取客户端IP地址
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

}
