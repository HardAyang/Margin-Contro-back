package com.quota.management.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.quota.management.entity.Organization;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

/**
 * 单位Mapper接口
 */
@Mapper
public interface OrganizationMapper extends BaseMapper<Organization> {

    /**
     * 根据单位Key查询单位
     *
     * @param orgKey 单位Key
     * @return 单位信息
     */
    @Select("SELECT * FROM organizations WHERE org_key = #{orgKey} AND deleted = 0")
    Organization findByOrgKey(@Param("orgKey") String orgKey);

    /**
     * 检查单位Key是否存在
     *
     * @param orgKey 单位Key
     * @param excludeId 排除的单位ID
     * @return 是否存在
     */
    @Select("SELECT COUNT(1) FROM organizations WHERE org_key = #{orgKey} AND id != #{excludeId} AND deleted = 0")
    int checkOrgKeyExists(@Param("orgKey") String orgKey, @Param("excludeId") Long excludeId);

    /**
     * 查询单位列表（分页）
     *
     * @param page 分页参数
     * @param name 单位名称（模糊查询）
     * @param status 状态
     * @return 分页结果
     */
    @Select("<script>" +
            "<![CDATA[" +
            "SELECT * FROM organizations WHERE deleted = 0" +
            "<if test='name != null and name != \"\"'>" +
            " AND name LIKE CONCAT('%', #{name}, '%')" +
            "</if>" +
            "<if test='status != null'>" +
            " AND status = #{status}" +
            "</if>" +
            " ORDER BY created_time DESC" +
            "]]>" +
            "</script>")
    IPage<Organization> selectOrganizationPage(Page<Organization> page,
                                            @Param("name") String name,
                                            @Param("status") Integer status);

    /**
     * 乐观锁更新余额
     *
     * @param id 单位ID
     * @param balance 新余额
     * @param version 版本号
     * @return 更新结果
     */
    @Update("UPDATE organizations SET balance = #{balance}, version = version + 1, " +
            "updated_time = NOW() WHERE id = #{id} AND version = #{version} AND deleted = 0")
    int updateBalanceWithVersion(@Param("id") Long id,
                               @Param("balance") Integer balance,
                               @Param("version") Integer version);

    /**
     * 检查单位是否有关联操作记录
     *
     * @param orgId 单位ID
     * @return 操作记录数量
     */
    @Select("SELECT COUNT(1) FROM balance_operations WHERE org_id = #{orgId}")
    int countBalanceOperations(@Param("orgId") Long orgId);

}
