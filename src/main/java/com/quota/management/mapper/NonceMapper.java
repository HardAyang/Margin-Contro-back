package com.quota.management.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.quota.management.entity.Nonce;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;

/**
 * Nonce记录Mapper接口
 */
@Mapper
public interface NonceMapper extends BaseMapper<Nonce> {

    /**
     * 检查nonce是否存在
     *
     * @param nonce 唯一标识
     * @return 是否存在
     */
    @Select("SELECT COUNT(1) FROM nonces WHERE nonce = #{nonce}")
    int existsByNonce(@Param("nonce") String nonce);

    /**
     * 删除过期的nonce记录
     *
     * @param currentTime 当前时间
     * @return 删除数量
     */
    @Delete("DELETE FROM nonces WHERE expire_time < #{currentTime}")
    int deleteExpiredNonces(@Param("currentTime") LocalDateTime currentTime);

}