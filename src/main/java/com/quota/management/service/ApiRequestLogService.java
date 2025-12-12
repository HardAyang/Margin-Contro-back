package com.quota.management.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.quota.management.entity.ApiRequestLog;

/**
 * API请求日志服务接口
 */
public interface ApiRequestLogService extends IService<ApiRequestLog> {

    /**
     * 记录API调用日志
     *
     * @param request 请求对象
     * @param apiPath API路径
     * @param clientIp 客户端IP
     * @param requestData 请求数据
     * @param responseData 响应数据
     * @param signature 签名
     * @param nonce nonce
     * @param timestamp 时间戳
     * @param status 状态（1:成功 0:失败）
     * @param errorMessage 错误信息
     * @param startTime 开始时间
     */
    void logApiCall(Object request, String apiPath, String clientIp,
                   String requestData, String responseData,
                   String signature, String nonce, Long timestamp,
                   Integer status, String errorMessage, long startTime);

}