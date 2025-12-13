package com.quota.management.controller.api;

import com.quota.management.common.ApiResponse;
import com.quota.management.entity.ApiRequestLog;
import com.quota.management.entity.BalanceOperation;
import com.quota.management.entity.Organization;
import com.quota.management.request.BalanceQueryRequest;
import com.quota.management.request.UsageSyncRequest;
import com.quota.management.service.ApiRequestLogService;
import com.quota.management.service.BalanceOperationService;
import com.quota.management.service.NonceService;
import com.quota.management.service.OrganizationService;
import com.quota.management.util.AesUtil;
import com.quota.management.util.SignatureUtil;
import com.quota.management.util.TimestampUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.HashMap;
import java.util.Map;

/**
 * 对外API控制器
 */
@Slf4j
@RestController
@RequestMapping("/public")
@RequiredArgsConstructor
@Validated
public class ApiController {

    private final OrganizationService organizationService;
    private final BalanceOperationService balanceOperationService;
    private final NonceService nonceService;
    private final ApiRequestLogService apiRequestLogService;
    private final AesUtil aesUtil;
    private final SignatureUtil signatureUtil;
    private final TimestampUtil timestampUtil;
    private final ObjectMapper objectMapper;

    @Value("${api.security.aes-secret}")
    private String aesSecret;

    @Value("${api.security.aes-iv}")
    private String aesIv;

    @Value("${api.security.sign-secret}")
    private String signSecret;

    @GetMapping("/balance")
    public ResponseEntity<String> queryBalance(@Valid BalanceQueryRequest request,
                                               HttpServletRequest httpRequest) {

        String apiPath = "/public/balance";
        String clientIp = getClientIp(httpRequest);
        String requestData = null;
        String responseData = null;
        long startTime = System.currentTimeMillis();

        try {
            requestData = objectMapper.writeValueAsString(request);

            // 1. 验证签名
            if (!validateSignature(request, apiPath)) {
                return logAndCreateApiError(request, apiPath, clientIp, requestData, "签名验证失败", startTime);
            }

            // 2. 验证时间戳
            if (!timestampUtil.validateTimestamp(request.getTimestamp())) {
                return logAndCreateApiError(request, apiPath, clientIp, requestData, "时间戳无效或已过期", startTime);
            }

            // 3. 验证nonce
            if (!nonceService.validateAndSaveNonce(request.getNonce(), 5)) {
                return logAndCreateApiError(request, apiPath, clientIp, requestData, "Nonce无效或重复", startTime);
            }

            // 4. 查询单位信息
            Organization organization = organizationService.findByOrgKey(request.getOrgKey());
            if (organization == null || organization.getDeleted() == 1 || organization.getStatus() == 0) {
                return logAndCreateApiError(request, apiPath, clientIp, requestData, "单位不存在或已禁用", startTime);
            }

            // 5. 构造响应数据
            Map<String, Object> result = new HashMap<>();
            result.put("orgKey", organization.getOrgKey());
            result.put("balance", organization.getTotalQuota());//返回总额度
            result.put("timestamp", System.currentTimeMillis());

            String resultJson = objectMapper.writeValueAsString(result);
            responseData = aesUtil.encrypt(resultJson, aesSecret, aesIv);

            // 6. 记录API调用日志
            apiRequestLogService.logApiCall(request, apiPath, clientIp, requestData, responseData,
                                          request.getSignature(), request.getNonce(), request.getTimestamp(),
                                          1, null, startTime);

            // 7. 返回加密响应
            Map<String, Object> response = new HashMap<>();
            response.put("code", 200);
            response.put("data", responseData);
            response.put("timestamp", System.currentTimeMillis());

            return ResponseEntity.ok(objectMapper.writeValueAsString(response));

        } catch (Exception e) {
            log.error("余额查询API异常: orgKey={}, error={}", request.getOrgKey(), e.getMessage(), e);
            return logAndCreateApiError(request, apiPath, clientIp, requestData, "系统异常: " + e.getMessage(), startTime);
        }
    }

    @PostMapping("/sync-usage")
    public ResponseEntity<String> syncUsage(@Valid @RequestBody UsageSyncRequest request,
                                           HttpServletRequest httpRequest) {

        String apiPath = "/public/sync-usage";
        String clientIp = getClientIp(httpRequest);
        String requestData = null;
        String responseData = null;
        long startTime = System.currentTimeMillis();

        try {
            requestData = objectMapper.writeValueAsString(request);

            // 1. 验证签名
            if (!validateUsageSignature(request, apiPath)) {
                return logAndCreateApiError(request, apiPath, clientIp, requestData, "签名验证失败", startTime);
            }

            // 2. 验证时间戳
            if (!timestampUtil.validateTimestamp(request.getTimestamp())) {
                return logAndCreateApiError(request, apiPath, clientIp, requestData, "时间戳无效或已过期", startTime);
            }

            // 3. 验证nonce
            if (!nonceService.validateAndSaveNonce(request.getNonce(), 5)) {
                return logAndCreateApiError(request, apiPath, clientIp, requestData, "Nonce无效或重复", startTime);
            }

            // 4. 查询单位信息
            Organization organization = organizationService.findByOrgKey(request.getOrgKey());
            if (organization == null || organization.getDeleted() == 1 || organization.getStatus() == 0) {
                return logAndCreateApiError(request, apiPath, clientIp, requestData, "单位不存在或已禁用", startTime);
            }

            // 5. 同步使用量（扣费）
            int oldBalance = organization.getBalance();
            BalanceOperation operation = balanceOperationService.syncUsage(request.getOrgKey(), request.getUsage());

            // 6. 构造响应数据
            Map<String, Object> result = new HashMap<>();
            result.put("orgKey", operation.getOrgKey());
            result.put("oldBalance", operation.getBalanceBefore());
            result.put("newBalance", operation.getBalanceAfter());
            result.put("usage", operation.getAmount());
            result.put("timestamp", System.currentTimeMillis());

            String resultJson = objectMapper.writeValueAsString(result);
            responseData = aesUtil.encrypt(resultJson, aesSecret, aesIv);

            // 7. 记录API调用日志
            apiRequestLogService.logApiCall(request, apiPath, clientIp, requestData, responseData,
                                          request.getSignature(), request.getNonce(), request.getTimestamp(),
                                          1, null, startTime);

            // 8. 返回加密响应
            Map<String, Object> response = new HashMap<>();
            response.put("code", 200);
            response.put("message", "success");
            response.put("data", responseData);
            response.put("timestamp", System.currentTimeMillis());

            return ResponseEntity.ok(objectMapper.writeValueAsString(response));

        } catch (Exception e) {
            log.error("使用量同步API异常: orgKey={}, usage={}, error={}",
                     request.getOrgKey(), request.getUsage(), e.getMessage(), e);
            return logAndCreateApiError(request, apiPath, clientIp, requestData, "系统异常: " + e.getMessage(), startTime);
        }
    }

    /**
     * 验证余额查询请求签名
     */
    private boolean validateSignature(BalanceQueryRequest request, String apiPath) {
        try {
            Map<String, String> params = new HashMap<>();
            params.put("orgKey", request.getOrgKey());
            params.put("timestamp", request.getTimestamp().toString());
            params.put("nonce", request.getNonce());
                    // ❌ 移除这行：params.put("signature", request.getSignature());

            String expectedSignature = signatureUtil.generateSignature(params, signSecret);
            return expectedSignature.equals(request.getSignature());
        } catch (Exception e) {
            log.error("签名验证异常: {}", e.getMessage());
            return false;
        }
    }

    /**
     * 验证使用量同步请求签名
     */
    private boolean validateUsageSignature(UsageSyncRequest request, String apiPath) {
        try {
            Map<String, String> params = new HashMap<>();
            params.put("orgKey", request.getOrgKey());
            params.put("usage", request.getUsage().toString());
            params.put("timestamp", request.getTimestamp().toString());
            params.put("nonce", request.getNonce());
            // ❌ 移除这行：params.put("signature", request.getSignature());

            String expectedSignature = signatureUtil.generateSignature(params, signSecret);
            return expectedSignature.equals(request.getSignature());
        } catch (Exception e) {
            log.error("签名验证异常: {}", e.getMessage());
            return false;
        }
    }

    /**
     * 记录API错误日志并返回错误响应
     */
    private ResponseEntity<String> logAndCreateApiError(Object request, String apiPath, String clientIp,
                                                       String requestData, String errorMessage, long startTime) {
        try {
            String responseJson = "{\"code\":400,\"message\":\"" + errorMessage + "\"}";
            apiRequestLogService.logApiCall(request, apiPath, clientIp, requestData, responseJson,
                                          null, null, null, 0, errorMessage, startTime);

            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("code", 400);
            errorResponse.put("message", errorMessage);
            errorResponse.put("timestamp", System.currentTimeMillis());

            return ResponseEntity.badRequest().body(objectMapper.writeValueAsString(errorResponse));
        } catch (Exception e) {
            log.error("记录API错误日志失败: {}", e.getMessage());
            return ResponseEntity.internalServerError().build();
        }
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
