package com.quota.management.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.quota.management.entity.ApiRequestLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;

/**
 * API请求记录Mapper接口
 */
@Mapper
public interface ApiRequestLogMapper extends BaseMapper<ApiRequestLog> {

    /**
     * 查询API请求记录列表（分页）
     *
     * @param page 分页参数
     * @param orgKey 单位Key
     * @param apiPath API路径
     * @param status 状态
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 分页结果
     */
    IPage<ApiRequestLog> selectApiLogPage(Page<ApiRequestLog> page,
                                        @Param("orgKey") String orgKey,
                                        @Param("apiPath") String apiPath,
                                        @Param("status") Integer status,
                                        @Param("startTime") LocalDateTime startTime,
                                        @Param("endTime") LocalDateTime endTime);

}
