package com.quota.management.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.quota.management.entity.OperationLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;

/**
 * 系统操作日志Mapper接口
 */
@Mapper
public interface OperationLogMapper extends BaseMapper<OperationLog> {

    /**
     * 查询操作日志列表（分页）
     *
     * @param page 分页参数
     * @param module 模块名称
     * @param operatorId 操作人ID
     * @param status 状态
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 分页结果
     */
    @Select("<script>" +
            "<![CDATA[" +
            "SELECT * FROM operation_logs WHERE 1=1" +
            "<if test='module != null and module != \"\"'>" +
            " AND module LIKE CONCAT('%', #{module}, '%')" +
            "</if>" +
            "<if test='operatorId != null'>" +
            " AND operator_id = #{operatorId}" +
            "</if>" +
            "<if test='status != null'>" +
            " AND status = #{status}" +
            "</if>" +
            "<if test='startTime != null'>" +
            " AND created_time >= #{startTime}" +
            "</if>" +
            "<if test='endTime != null'>" +
            " AND created_time <= #{endTime}" +
            "</if>" +
            " ORDER BY created_time DESC" +
            "]]>" +
            "</script>")
    IPage<OperationLog> selectLogPage(Page<OperationLog> page,
                                    @Param("module") String module,
                                    @Param("operatorId") Long operatorId,
                                    @Param("status") Integer status,
                                    @Param("startTime") LocalDateTime startTime,
                                    @Param("endTime") LocalDateTime endTime);

}
