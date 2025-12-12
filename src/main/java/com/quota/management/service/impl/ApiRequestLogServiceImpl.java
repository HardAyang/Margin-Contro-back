package com.quota.management.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.quota.management.entity.ApiRequestLog;
import com.quota.management.mapper.ApiRequestLogMapper;
import com.quota.management.service.ApiRequestLogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.lang.reflect.Field;

/**
 * API请求日志服务实现
 */
@Slf4j
@Service
public class ApiRequestLogServiceImpl extends ServiceImpl<ApiRequestLogMapper, ApiRequestLog> implements ApiRequestLogService {

    @Override
    public void logApiCall(Object request, String apiPath, String clientIp,
                          String requestData, String responseData,
                          String signature, String nonce, Long timestamp,
                          Integer status, String errorMessage, long startTime) {

        try {
            ApiRequestLog logRecord = new ApiRequestLog();
            logRecord.setApiPath(apiPath);
            logRecord.setRequestMethod("GET");
            logRecord.setIpAddress(clientIp);
            logRecord.setRequestData(requestData);
            logRecord.setResponseData(responseData);
            logRecord.setSignature(signature);
            logRecord.setNonce(nonce);
            logRecord.setTimestamp(timestamp);
            logRecord.setExecutionTime(System.currentTimeMillis() - startTime);
            logRecord.setStatus(status);
            logRecord.setErrorMessage(errorMessage);

            // 使用反射从请求对象中提取orgKey
            if (request != null) {
                try {
                    Field orgKeyField = request.getClass().getDeclaredField("orgKey");
                    orgKeyField.setAccessible(true);
                    String orgKey = (String) orgKeyField.get(request);
                    logRecord.setOrgKey(orgKey);
                } catch (Exception e) {
                    log.debug("无法从请求对象中提取orgKey: {}", e.getMessage());
                }
            }

            save(logRecord);
        } catch (Exception e) {
            log.error("记录API调用日志失败: {}", e.getMessage(), e);
        }
    }

}