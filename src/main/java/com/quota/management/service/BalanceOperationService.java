package com.quota.management.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.quota.management.dto.BalanceOperationRequest;
import com.quota.management.entity.BalanceOperation;
import com.quota.management.entity.Organization;
import com.quota.management.vo.BalanceOperationVO;

import java.time.LocalDateTime;

/**
 * 余额操作服务接口
 */
public interface BalanceOperationService extends IService<BalanceOperation> {

    /**
     * 分页查询余额操作记录
     *
     * @param page 分页参数
     * @param orgId 单位ID
     * @param orgKey 单位Key
     * @param operationType 操作类型
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 分页结果
     */
    Page<BalanceOperationVO> getOperationPage(Page<BalanceOperation> page,
                                            Long orgId,
                                            String orgKey,
                                            String operationType,
                                            LocalDateTime startTime,
                                            LocalDateTime endTime);

    /**
     * 增加余额
     *
     * @param request 操作请求
     * @param currentUserId 当前操作用户ID
     * @param currentUserName 当前操作用户姓名
     * @return 操作记录
     */
    BalanceOperation increaseBalance(BalanceOperationRequest request,
                                   Long currentUserId,
                                   String currentUserName);

    /**
     * 减少余额
     *
     * @param request 操作请求
     * @param currentUserId 当前操作用户ID
     * @param currentUserName 当前操作用户姓名
     * @return 操作记录
     */
    BalanceOperation decreaseBalance(BalanceOperationRequest request,
                                   Long currentUserId,
                                   String currentUserName);

    /**
     * 同步API使用量（减少余额）
     *
     * @param orgKey 单位Key
     * @param usage 使用量
     * @return 操作记录
     */
    BalanceOperation syncUsage(String orgKey, Integer usage);

    /**
     * 记录初始余额
     *
     * @param organization 单位信息
     * @param currentUserId 当前操作用户ID
     */
    void recordInitialBalance(Organization organization, Long currentUserId);

    /**
     * 检查余额是否充足
     *
     * @param orgId 单位ID
     * @param amount 金额
     * @return 是否充足
     */
    boolean checkBalanceSufficient(Long orgId, Integer amount);

    /**
     * 实体转VO
     *
     * @param operation 操作记录实体
     * @return 操作记录VO
     */
    BalanceOperationVO convertToVO(BalanceOperation operation);

}