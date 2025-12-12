package com.quota.management.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.quota.management.dto.UserCreateRequest;
import com.quota.management.dto.UserUpdateRequest;
import com.quota.management.entity.User;
import com.quota.management.vo.UserVO;

/**
 * 用户服务接口
 */
public interface UserService extends IService<User> {

    /**
     * 用户登录
     *
     * @param username 用户名
     * @param password 密码
     * @return 用户信息
     */
    User login(String username, String password);

    /**
     * 根据用户名查询用户
     *
     * @param username 用户名
     * @return 用户信息
     */
    User findByUsername(String username);

    /**
     * 分页查询用户列表
     *
     * @param page 分页参数
     * @param username 用户名（模糊查询）
     * @return 分页结果
     */
    Page<UserVO> getUserPage(Page<User> page, String username);

    /**
     * 创建用户
     *
     * @param request 创建请求
     * @param currentUserId 当前操作用户ID
     * @return 用户信息
     */
    UserVO createUser(UserCreateRequest request, Long currentUserId);

    /**
     * 更新用户
     *
     * @param id 用户ID
     * @param request 更新请求
     * @param currentUserId 当前操作用户ID
     * @return 用户信息
     */
    UserVO updateUser(Long id, UserUpdateRequest request, Long currentUserId);

    /**
     * 删除用户（软删除）
     *
     * @param id 用户ID
     * @param currentUserId 当前操作用户ID
     */
    void deleteUser(Long id, Long currentUserId);

    /**
     * 重置用户密码
     *
     * @param id 用户ID
     * @param newPassword 新密码
     * @param currentUserId 当前操作用户ID
     */
    void resetPassword(Long id, String newPassword, Long currentUserId);

    /**
     * 修改用户状态
     *
     * @param id 用户ID
     * @param status 状态
     * @param currentUserId 当前操作用户ID
     */
    void updateUserStatus(Long id, Integer status, Long currentUserId);

    /**
     * 检查用户名是否存在
     *
     * @param username 用户名
     * @param excludeId 排除的用户ID
     * @return 是否存在
     */
    boolean checkUsernameExists(String username, Long excludeId);

    /**
     * 实体转VO
     *
     * @param user 用户实体
     * @return 用户VO
     */
    UserVO convertToVO(User user);

}