package com.quota.management.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.quota.management.entity.OperationLog;
import com.quota.management.mapper.OperationLogMapper;
import com.quota.management.service.OperationLogService;
import com.quota.management.util.EnhancedBeanUtils;
import com.quota.management.vo.OperationLogVO;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;

import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

/**
 * 操作日志服务实现
 */
@Slf4j
@Service
public class OperationLogServiceImpl extends ServiceImpl<OperationLogMapper, OperationLog> implements OperationLogService {

    @Override
    public Page<OperationLogVO> getLogPage(Page<OperationLog> page,
                                         String module,
                                         Long operatorId,
                                         Integer status,
                                         LocalDateTime startTime,
                                         LocalDateTime endTime) {
        return (Page<OperationLogVO>)baseMapper.selectLogPage(page, module, operatorId, status, startTime, endTime)
                .convert(this::convertToVO);
    }

    @Override
    public OperationLogVO convertToVO(OperationLog log) {
        if (log == null) {
            return null;
        }

        OperationLogVO logVO = new OperationLogVO();
        EnhancedBeanUtils.copyPropertiesIgnoreNull(log, logVO);

        // 设置状态描述
        logVO.setStatusDesc(log.getStatus() == 1 ? "成功" : "失败");

        return logVO;
    }

}