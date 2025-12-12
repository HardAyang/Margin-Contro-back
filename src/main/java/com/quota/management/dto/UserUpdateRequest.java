package com.quota.management.dto;

import lombok.Data;


/**
 * 用户更新请求DTO
 */
@Data
public class UserUpdateRequest {

    /**
     * 真实姓名
     */
    private String realName;

    /**
     * 邮箱
     */
    private String email;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 状态（1:启用 0:禁用）
     */
    private Integer status;

}