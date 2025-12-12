package com.quota.management.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.quota.management.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 用户Mapper接口
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {

    /**
     * 根据用户名查询用户
     *
     * @param username 用户名
     * @return 用户信息
     */
    @Select("SELECT * FROM users WHERE username = #{username} AND deleted = 0")
    User findByUsername(@Param("username") String username);

    /**
     * 检查用户名是否存在
     *
     * @param username 用户名
     * @param excludeId 排除的用户ID
     * @return 是否存在
     */
    @Select("SELECT COUNT(1) FROM users WHERE username = #{username} AND id != #{excludeId} AND deleted = 0")
    int checkUsernameExists(@Param("username") String username, @Param("excludeId") Long excludeId);

}