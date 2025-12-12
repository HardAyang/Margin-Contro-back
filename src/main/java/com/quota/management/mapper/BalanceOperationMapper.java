package com.quota.management.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.quota.management.entity.BalanceOperation;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;

/**
 * 余额操作记录Mapper接口
 */
@Mapper
public interface BalanceOperationMapper extends BaseMapper<BalanceOperation> {

    /**
     * 查询操作记录列表（分页）
     *
     * @param page 分页参数
     * @param orgId 单位ID
     * @param orgKey 单位Key
     * @param operationType 操作类型
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 分页结果
     */
    @Select("<script>" +
            "<![CDATA[" +
            "SELECT * FROM balance_operations WHERE 1=1" +
            "<if test='orgId != null'>" +
            " AND org_id = #{orgId}" +
            "</if>" +
            "<if test='orgKey != null and orgKey != \"\"'>" +
            " AND org_key LIKE CONCAT('%', #{orgKey}, '%')" +
            "</if>" +
            "<if test='operationType != null and operationType != \"\"'>" +
            " AND operation_type = #{operationType}" +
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
    IPage<BalanceOperation> selectOperationPage(Page<BalanceOperation> page,
                                            @Param("orgId") Long orgId,
                                            @Param("orgKey") String orgKey,
                                            @Param("operationType") String operationType,
                                            @Param("startTime") LocalDateTime startTime,
                                            @Param("endTime") LocalDateTime endTime);

    /**
     * 根据单位ID统计操作次数
     *
     * @param orgId 单位ID
     * @return 操作次数
     */
    @Select("SELECT COUNT(1) FROM balance_operations WHERE org_id = #{orgId}")
    int countByOrgId(@Param("orgId") Long orgId);

}
