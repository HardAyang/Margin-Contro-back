package com.quota.management.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.quota.management.entity.OperationLog;
import com.quota.management.vo.OperationLogVO;

import java.time.LocalDateTime;

/**
 * 操作日志服务接口
 */
public interface OperationLogService extends IService<OperationLog> {

    /**
     * 分页查询操作日志
     *
     * @param page 分页参数
     * @param module 模块名称
     * @param operatorId 操作人ID
     * @param status 状态
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 分页结果
     */
    Page<OperationLogVO> getLogPage(Page<OperationLog> page,
                                   String module,
                                   Long operatorId,
                                   Integer status,
                                   LocalDateTime startTime,
                                   LocalDateTime endTime);

    /**
     * 实体转VO
     *
     * @param log 操作日志实体
     * @return 操作日志VO
     */
    OperationLogVO convertToVO(OperationLog log);

}