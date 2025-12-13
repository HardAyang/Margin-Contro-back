package com.quota.management.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.quota.management.common.BusinessException;
import com.quota.management.dto.UserCreateRequest;
import com.quota.management.dto.UserUpdateRequest;
import com.quota.management.entity.User;
import com.quota.management.mapper.UserMapper;
import com.quota.management.service.UserService;
import com.quota.management.util.JwtUtil;
import com.quota.management.vo.UserVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import com.quota.management.util.EnhancedBeanUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 用户服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    private final PasswordEncoder passwordEncoder;

    @Override
    public User login(String username, String password) {
        if (!StringUtils.hasText(username) || !StringUtils.hasText(password)) {
            throw new BusinessException("用户名和密码不能为空");
        }

        User user = findByUsername(username);
        if (user == null) {
            throw new BusinessException("用户名或密码错误");
        }

        if (user.getStatus() == 0) {
            throw new BusinessException("账号已被禁用，请联系管理员");
        }

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new BusinessException("用户名或密码错误");
        }

        // 更新登录时间
        user.setUpdatedTime(LocalDateTime.now());
        updateById(user);

        log.info("用户登录成功: {}", username);
        return user;
    }

    @Override
    public User findByUsername(String username) {
        return baseMapper.findByUsername(username);
    }

    @Override
    public Page<UserVO> getUserPage(Page<User> page, String username) {
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getDeleted, 0);

        if (StringUtils.hasText(username)) {
            queryWrapper.and(wrapper -> wrapper
                .like(User::getUsername, username)
                .or()
                .like(User::getRealName, username));
        }

        queryWrapper.orderByDesc(User::getCreatedTime);
        Page<User> userPage = page(page, queryWrapper);

        // 转换为VO
        List<UserVO> userVOList = userPage.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        Page<UserVO> result = new Page<>();
        result.setRecords(userVOList);
        result.setTotal(userPage.getTotal());
        result.setCurrent(userPage.getCurrent());
        result.setSize(userPage.getSize());
        result.setPages(userPage.getPages());

        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserVO createUser(UserCreateRequest request, Long currentUserId) {
        // 检查用户名是否已存在
        if (checkUsernameExists(request.getUsername(), null)) {
            throw new BusinessException("用户名已存在");
        }

        User user = new User();
        EnhancedBeanUtils.copyPropertiesIgnoreNull(request, user);

        // 加密密码
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setStatus(1); // 默认启用
        user.setCreatedBy(currentUserId);
        user.setUpdatedBy(currentUserId);

        save(user);
        log.info("创建用户成功: {}", user.getUsername());

        return convertToVO(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserVO updateUser(Long id, UserUpdateRequest request, Long currentUserId) {
        User user = getById(id);
        if (user == null || user.getDeleted() == 1) {
            throw new BusinessException("用户不存在");
        }

        EnhancedBeanUtils.copyPropertiesIgnoreNull(request, user);
        user.setUpdatedBy(currentUserId);

        updateById(user);
        log.info("更新用户成功: {}", user.getUsername());

        return convertToVO(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteUser(Long id, Long currentUserId) {
        User user = getById(id);
        if (user == null || user.getDeleted() == 1) {
            throw new BusinessException("用户不存在");
        }

        // 不能删除自己
        if (id.equals(currentUserId)) {
            throw new BusinessException("不能删除当前登录用户");
        }

        // 软删除
        user.setDeleted(1);
        user.setUpdatedBy(currentUserId);
        updateById(user);

        log.info("删除用户成功: {}", user.getUsername());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void resetPassword(Long id, String newPassword, Long currentUserId) {
        User user = getById(id);
        if (user == null || user.getDeleted() == 1) {
            throw new BusinessException("用户不存在");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        user.setUpdatedBy(currentUserId);
        updateById(user);

        log.info("重置用户密码成功: {}", user.getUsername());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateUserStatus(Long id, Integer status, Long currentUserId) {
        User user = getById(id);
        if (user == null || user.getDeleted() == 1) {
            throw new BusinessException("用户不存在");
        }

        // 不能禁用自己
        if (id.equals(currentUserId) && status == 0) {
            throw new BusinessException("不能禁用当前登录用户");
        }

        user.setStatus(status);
        user.setUpdatedBy(currentUserId);
        updateById(user);

        log.info("更新用户状态成功: {}, status: {}", user.getUsername(), status);
    }

    @Override
    public boolean checkUsernameExists(String username, Long excludeId) {
        if (!StringUtils.hasText(username)) {
            return false;
        }

        int count = baseMapper.checkUsernameExists(username, excludeId != null ? excludeId : -1L);
        return count > 0;
    }

    @Override
    public UserVO convertToVO(User user) {
        if (user == null) {
            return null;
        }

        UserVO userVO = new UserVO();
        EnhancedBeanUtils.copyPropertiesIgnoreNull(user, userVO);

        // 设置状态描述
        userVO.setStatusDesc(user.getStatus() == 1 ? "启用" : "禁用");

        return userVO;
    }

}
