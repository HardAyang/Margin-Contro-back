package com.quota.management.controller.internal;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.quota.management.common.ApiResponse;
import com.quota.management.common.PageResult;
import com.quota.management.dto.UserCreateRequest;
import com.quota.management.dto.UserUpdateRequest;
import com.quota.management.entity.User;
import com.quota.management.service.UserService;
import com.quota.management.util.JwtUtil;
import com.quota.management.vo.UserVO;



import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

/**
 * 用户管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/internal/users")
@RequiredArgsConstructor
@Validated
public class UserController {

    private final UserService userService;
    private final JwtUtil jwtUtil;

    @GetMapping
    @PreAuthorize("hasAuthority('admin')")
    public ApiResponse<PageResult<UserVO>> getUserList(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
             @RequestParam(required = false) String username) {

        Page<User> page = new Page<>(current, size);
        Page<UserVO> result = userService.getUserPage(page, username);

        PageResult<UserVO> pageResult = new PageResult<>(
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
    public ApiResponse<UserVO> getUserById(
            @PathVariable Long id) {

        User user = userService.getById(id);
        if (user == null || user.getDeleted() == 1) {
            return ApiResponse.notFound("用户不存在");
        }

        UserVO userVO = userService.convertToVO(user);
        return ApiResponse.success(userVO);
    }

    @PostMapping
    @PreAuthorize("hasAuthority('admin')")
    public ApiResponse<UserVO> createUser(@Valid @RequestBody UserCreateRequest request,
                                         HttpServletRequest httpRequest) {

        Long currentUserId = getCurrentUserId(httpRequest);
        UserVO userVO = userService.createUser(request, currentUserId);

        log.info("创建用户成功: {}, 操作人: {}", request.getUsername(), currentUserId);
        return ApiResponse.success("用户创建成功", userVO);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('admin')")
    public ApiResponse<UserVO> updateUser(
            @PathVariable Long id,
            @Valid @RequestBody UserUpdateRequest request,
            HttpServletRequest httpRequest) {

        Long currentUserId = getCurrentUserId(httpRequest);
        UserVO userVO = userService.updateUser(id, request, currentUserId);

        log.info("更新用户成功: ID={}, 操作人: {}", id, currentUserId);
        return ApiResponse.success("用户更新成功", userVO);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('admin')")
    public ApiResponse<String> deleteUser(
             @PathVariable Long id,
            HttpServletRequest httpRequest) {

        Long currentUserId = getCurrentUserId(httpRequest);
        userService.deleteUser(id, currentUserId);

        log.info("删除用户成功: ID={}, 操作人: {}", id, currentUserId);
        return ApiResponse.success("用户删除成功");
    }

    @PutMapping("/{id}/password")
    
    @PreAuthorize("hasAuthority('admin')")
    public ApiResponse<String> resetPassword(
           @PathVariable Long id,
            @RequestParam String newPassword,
            HttpServletRequest httpRequest) {

        Long currentUserId = getCurrentUserId(httpRequest);
        userService.resetPassword(id, newPassword, currentUserId);

        log.info("重置用户密码成功: ID={}, 操作人: {}", id, currentUserId);
        return ApiResponse.success("密码重置成功");
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasAuthority('admin')")
    public ApiResponse<String> toggleUserStatus(
             @PathVariable Long id,
            @RequestParam Integer status,
            HttpServletRequest httpRequest) {

        Long currentUserId = getCurrentUserId(httpRequest);
        userService.updateUserStatus(id, status, currentUserId);

        log.info("更新用户状态成功: ID={}, status={}, 操作人: {}", id, status, currentUserId);
        return ApiResponse.success("用户状态更新成功");
    }

    @GetMapping("/check-username")
    public ApiResponse<Boolean> checkUsername(
            @RequestParam String username,
            @RequestParam(required = false) Long excludeId) {

        boolean exists = userService.checkUsernameExists(username, excludeId);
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