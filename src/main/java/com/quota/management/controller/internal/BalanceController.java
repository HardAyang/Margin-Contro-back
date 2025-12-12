package com.quota.management.controller.internal;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.quota.management.common.ApiResponse;
import com.quota.management.common.PageResult;
import com.quota.management.dto.BalanceOperationRequest;
import com.quota.management.entity.BalanceOperation;
import com.quota.management.entity.Organization;
import com.quota.management.service.BalanceOperationService;
import com.quota.management.service.OrganizationService;
import com.quota.management.util.JwtUtil;
import com.quota.management.vo.BalanceOperationVO;



import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

/**
 * 余额管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/internal/balance")
@RequiredArgsConstructor
@Validated
public class BalanceController {

    private final BalanceOperationService balanceOperationService;
    private final OrganizationService organizationService;
    private final JwtUtil jwtUtil;

    @GetMapping
    @PreAuthorize("hasAuthority('admin')")
    public ApiResponse<PageResult<BalanceOperationVO>> getBalanceOperations(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) Long orgId,
            @RequestParam(required = false) String orgKey,
            @RequestParam(required = false) String operationType,
            @RequestParam(required = false) String dateRange) {

        Page<BalanceOperation> page = new Page<>(current, size);

        LocalDateTime startTime = null;
        LocalDateTime endTime = null;
        if (dateRange != null && !dateRange.isEmpty()) {
            String[] dates = dateRange.split(",");
            if (dates.length == 2) {
                try {
                    startTime = LocalDateTime.parse(dates[0] + " 00:00:00", DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                    endTime = LocalDateTime.parse(dates[1] + " 23:59:59", DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                } catch (Exception e) {
                    log.warn("时间范围格式错误: {}", dateRange);
                }
            }
        }

        Page<BalanceOperationVO> result = balanceOperationService.getOperationPage(
                page, orgId, orgKey, operationType, startTime, endTime);

        PageResult<BalanceOperationVO> pageResult = new PageResult<>(
                result.getRecords(),
                result.getTotal(),
                result.getCurrent(),
                result.getSize(),
                result.getPages(),
                result.hasNext(),
                result.hasPrevious()
        );

        return ApiResponse.success(pageResult);
    }

    @GetMapping("/organization/{orgId}")
    @PreAuthorize("hasAuthority('admin')")
    public ApiResponse<Map<String, Object>> getOrganizationBalance(
             @PathVariable Long orgId) {

        Integer balance = organizationService.getOrganizationBalance(orgId);
        Organization organization = organizationService.getById(orgId);

        Map<String, Object> result = new HashMap<>();
        result.put("orgId", orgId);
        result.put("orgKey", organization != null ? organization.getOrgKey() : "");
        result.put("orgName", organization != null ? organization.getName() : "");
        result.put("balance", balance);
        result.put("totalQuota", organization != null ? organization.getTotalQuota() : 0);

        return ApiResponse.success(result);
    }

    @PostMapping("/increase")
    @PreAuthorize("hasAuthority('admin')")
    public ApiResponse<BalanceOperationVO> increaseBalance(@Valid @RequestBody BalanceOperationRequest request,
                                                           HttpServletRequest httpRequest) {

        request.setOperationType("INCREASE");
        Long currentUserId = getCurrentUserId(httpRequest);
        String currentUserName = getCurrentUserName(httpRequest);

        BalanceOperation operation = balanceOperationService.increaseBalance(request, currentUserId, currentUserName);
        BalanceOperationVO operationVO = balanceOperationService.convertToVO(operation);

        log.info("增加余额成功: 单位ID={}, 金额={}, 操作人: {}", request.getOrgId(), request.getAmount(), currentUserId);
        return ApiResponse.success("余额增加成功", operationVO);
    }

    @PostMapping("/decrease")
    @PreAuthorize("hasAuthority('admin')")
    public ApiResponse<BalanceOperationVO> decreaseBalance(@Valid @RequestBody BalanceOperationRequest request,
                                                           HttpServletRequest httpRequest) {

        request.setOperationType("DECREASE");
        Long currentUserId = getCurrentUserId(httpRequest);
        String currentUserName = getCurrentUserName(httpRequest);

        BalanceOperation operation = balanceOperationService.decreaseBalance(request, currentUserId, currentUserName);
        BalanceOperationVO operationVO = balanceOperationService.convertToVO(operation);

        log.info("减少余额成功: 单位ID={}, 金额={}, 操作人: {}", request.getOrgId(), request.getAmount(), currentUserId);
        return ApiResponse.success("余额减少成功", operationVO);
    }

    @GetMapping("/statistics")
    @PreAuthorize("hasAuthority('admin')")
    public ApiResponse<Map<String, Object>> getBalanceStatistics() {

        // TODO: 实现统计逻辑
        Map<String, Object> statistics = new HashMap<>();
        statistics.put("totalOperations", 0);
        statistics.put("totalIncreaseAmount", 0);
        statistics.put("totalDecreaseAmount", 0);
        statistics.put("totalBalance", 0);

        return ApiResponse.success(statistics);
    }

    /**
     * 获取当前登录用户ID
     */
    private Long getCurrentUserId(HttpServletRequest request) {
        try {
            String token = extractToken(request);
            if (token == null) {
                return null;
            }

            return jwtUtil.getUserIdFromToken(token);
        } catch (Exception e) {
            log.warn("获取用户ID失败: {}", e.getMessage());
            return null;
        }
    }

    /**
     * 获取当前登录用户姓名
     */
    private String getCurrentUserName(HttpServletRequest request) {
        try {
            String token = extractToken(request);
            if (token == null) {
                return "未知用户";
            }

            return jwtUtil.getUsernameFromToken(token);
        } catch (Exception e) {
            log.warn("获取用户名失败: {}", e.getMessage());
            return "未知用户";
        }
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

}