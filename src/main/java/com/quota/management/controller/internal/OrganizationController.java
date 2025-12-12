package com.quota.management.controller.internal;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.quota.management.common.ApiResponse;
import com.quota.management.common.PageResult;
import com.quota.management.dto.OrganizationCreateRequest;
import com.quota.management.dto.OrganizationUpdateRequest;
import com.quota.management.entity.Organization;
import com.quota.management.service.OrganizationService;
import com.quota.management.util.JwtUtil;
import com.quota.management.vo.OrganizationVO;



import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

/**
 * 单位管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/internal/organizations")
@RequiredArgsConstructor
@Validated
public class OrganizationController {

    private final OrganizationService organizationService;
    private final JwtUtil jwtUtil;

    @GetMapping
    @PreAuthorize("hasAuthority('admin')")
    public ApiResponse<PageResult<OrganizationVO>> getOrganizationList(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Integer status) {

        Page<Organization> page = new Page<>(current, size);
        Page<OrganizationVO> result = organizationService.getOrganizationPage(page, name, status);

        PageResult<OrganizationVO> pageResult = new PageResult<>(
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

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('admin')")
    public ApiResponse<OrganizationVO> getOrganizationById(
            @PathVariable Long id) {

        Organization organization = organizationService.getById(id);
        if (organization == null || organization.getDeleted() == 1) {
            return ApiResponse.notFound("单位不存在");
        }

        OrganizationVO organizationVO = organizationService.convertToVO(organization);
        return ApiResponse.success(organizationVO);
    }

    @GetMapping("/key/{orgKey}")
    @PreAuthorize("hasAuthority('admin')")
    public ApiResponse<OrganizationVO> getOrganizationByKey(
            @PathVariable String orgKey) {

        Organization organization = organizationService.findByOrgKey(orgKey);
        if (organization == null || organization.getDeleted() == 1) {
            return ApiResponse.notFound("单位不存在");
        }

        OrganizationVO organizationVO = organizationService.convertToVO(organization);
        return ApiResponse.success(organizationVO);
    }

    @PostMapping
    @PreAuthorize("hasAuthority('admin')")
    public ApiResponse<OrganizationVO> createOrganization(@Valid @RequestBody OrganizationCreateRequest request,
                                                         HttpServletRequest httpRequest) {

        Long currentUserId = getCurrentUserId(httpRequest);
        OrganizationVO organizationVO = organizationService.createOrganization(request, currentUserId);

        log.info("创建单位成功: {} - {}, 操作人: {}", organizationVO.getOrgKey(), organizationVO.getName(), currentUserId);
        return ApiResponse.success("单位创建成功", organizationVO);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('admin')")
    public ApiResponse<OrganizationVO> updateOrganization(
           @PathVariable Long id,
            @Valid @RequestBody OrganizationUpdateRequest request,
            HttpServletRequest httpRequest) {

        Long currentUserId = getCurrentUserId(httpRequest);
        OrganizationVO organizationVO = organizationService.updateOrganization(id, request, currentUserId);

        log.info("更新单位成功: ID={}, 操作人: {}", id, currentUserId);
        return ApiResponse.success("单位更新成功", organizationVO);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('admin')")
    public ApiResponse<String> deleteOrganization(
            @PathVariable Long id,
            HttpServletRequest httpRequest) {

        Long currentUserId = getCurrentUserId(httpRequest);
        organizationService.deleteOrganization(id, currentUserId);

        log.info("删除单位成功: ID={}, 操作人: {}", id, currentUserId);
        return ApiResponse.success("单位删除成功");
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasAuthority('admin')")
    public ApiResponse<String> toggleOrganizationStatus(
             @PathVariable Long id,
           @RequestParam Integer status,
            HttpServletRequest httpRequest) {

        Long currentUserId = getCurrentUserId(httpRequest);
        organizationService.updateOrganizationStatus(id, status, currentUserId);

        log.info("更新单位状态成功: ID={}, status={}, 操作人: {}", id, status, currentUserId);
        return ApiResponse.success("单位状态更新成功");
    }

    @GetMapping("/check-name")
    public ApiResponse<Boolean> checkName(
           @RequestParam String name,
            @RequestParam(required = false) Long excludeId) {

        boolean exists = organizationService.checkNameExists(name, excludeId);
        return ApiResponse.success(exists);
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