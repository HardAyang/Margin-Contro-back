package com.quota.management.controller;

import com.quota.management.common.ApiResponse;
import com.quota.management.dto.LoginRequest;
import com.quota.management.dto.LoginResponse;
import com.quota.management.entity.User;
import com.quota.management.service.UserService;
import com.quota.management.util.JwtUtil;


import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

/**
 * 认证控制器
 */
@Slf4j
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Validated
public class AuthController {

    private final UserService userService;
    private final JwtUtil jwtUtil;

    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@Valid @RequestBody LoginRequest request,
                                           HttpServletRequest httpRequest) {
        try {
            User user = userService.login(request.getUsername(), request.getPassword());

            // 生成JWT令牌
            String token = jwtUtil.generateToken(user.getUsername(), user.getId(), "admin");
            String refreshToken = jwtUtil.generateRefreshToken(user.getUsername());

            // 构造用户信息
            LoginResponse.UserInfo userInfo = new LoginResponse.UserInfo(
                    user.getId(),
                    user.getUsername(),
                    user.getRealName(),
                    user.getEmail(),
                    user.getPhone()
            );

            LoginResponse response = new LoginResponse(token, refreshToken, "Bearer", 604800L, userInfo);

            log.info("用户登录成功: {}, IP: {}", user.getUsername(), getClientIp(httpRequest));
            return ApiResponse.success("登录成功", response);

        } catch (Exception e) {
            log.warn("用户登录失败: {}, IP: {}", request.getUsername(), getClientIp(httpRequest));
            return ApiResponse.unauthorized(e.getMessage());
        }
    }

    @PostMapping("/logout")
    public ApiResponse<String> logout(HttpServletRequest request) {
        // 实际项目中可以将token加入黑名单
        String token = extractToken(request);
        if (token != null) {
            // TODO: 将token加入黑名单
            log.info("用户登出成功");
        }
        return ApiResponse.success("登出成功");
    }

    @PostMapping("/refresh")
    public ApiResponse<String> refreshToken(@RequestParam String refreshToken) {
        try {
            // 验证刷新令牌
            if (!jwtUtil.validateTokenFormat(refreshToken)) {
                return ApiResponse.unauthorized("刷新令牌无效");
            }

            String username = jwtUtil.getUsernameFromToken(refreshToken);
            User user = userService.findByUsername(username);
            if (user == null) {
                return ApiResponse.unauthorized("用户不存在");
            }

            // 生成新的访问令牌
            String newToken = jwtUtil.generateToken(user.getUsername(), user.getId(), "admin");

            return ApiResponse.success("令牌刷新成功", newToken);

        } catch (Exception e) {
            log.warn("令牌刷新失败: {}", e.getMessage());
            return ApiResponse.unauthorized("令牌刷新失败");
        }
    }

    @GetMapping("/userinfo")
    public ApiResponse<LoginResponse.UserInfo> getUserInfo(HttpServletRequest request) {
        try {
            String token = extractToken(request);
            if (token == null) {
                return ApiResponse.unauthorized("未提供访问令牌");
            }

            String username = jwtUtil.getUsernameFromToken(token);
            Long userId = jwtUtil.getUserIdFromToken(token);

            User user = userService.getById(userId);
            if (user == null || !"admin".equals(jwtUtil.getRoleFromToken(token))) {
                return ApiResponse.unauthorized("用户信息无效");
            }

            LoginResponse.UserInfo userInfo = new LoginResponse.UserInfo(
                    user.getId(),
                    user.getUsername(),
                    user.getRealName(),
                    user.getEmail(),
                    user.getPhone()
            );

            return ApiResponse.success(userInfo);

        } catch (Exception e) {
            log.warn("获取用户信息失败: {}", e.getMessage());
            return ApiResponse.unauthorized("获取用户信息失败");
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