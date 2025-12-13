package com.quota.management.util;

import com.quota.management.dto.OrganizationUpdateRequest;
import com.quota.management.entity.Organization;
import org.junit.jupiter.api.Test;
import org.springframework.beans.BeanUtils;

import static org.junit.jupiter.api.Assertions.*;

/**
 * EnhancedBeanUtils 测试类
 */
class EnhancedBeanUtilsTest {

    @Test
    void testCopyPropertiesIgnoreNull() {
        // 创建目标对象（模拟数据库中的现有数据）
        Organization organization = new Organization();
        organization.setId(1L);
        organization.setName("原始单位名称");
        organization.setDescription("原始描述");
        organization.setTotalQuota(1000);
        organization.setBalance(500);
        organization.setStatus(1);

        // 创建源对象（模拟前端传递的请求数据，部分字段为 null）
        OrganizationUpdateRequest request = new OrganizationUpdateRequest();
        request.setName("更新后的单位名称");
        request.setDescription(null); // 故意设为 null
        request.setTotalQuota(2000); // 更新这个字段
        request.setStatus(null); // 故意设为 null

        // 使用我们的增强方法进行复制
        EnhancedBeanUtils.copyPropertiesIgnoreNull(request, organization);

        // 验证结果
        assertEquals("更新后的单位名称", organization.getName());
        assertEquals("原始描述", organization.getDescription()); // 应该保持原值
        assertEquals(2000, organization.getTotalQuota()); // 应该被更新
        assertEquals(1, organization.getStatus()); // 应该保持原值
        assertEquals(500, organization.getBalance()); // 应该保持原值
        assertEquals(1L, organization.getId()); // 应该保持原值
    }

    @Test
    void testCopyPropertiesIgnoreNullWithNullSource() {
        Organization organization = new Organization();
        organization.setName("测试单位");

        // 测试源对象为 null 的情况
        EnhancedBeanUtils.copyPropertiesIgnoreNull(null, organization);

        // 应该保持原值，不抛出异常
        assertEquals("测试单位", organization.getName());
    }

    @Test
    void testCopyPropertiesIgnoreNullWithNullTarget() {
        OrganizationUpdateRequest request = new OrganizationUpdateRequest();
        request.setName("测试单位");

        // 测试目标对象为 null 的情况，不应该抛出异常
        assertDoesNotThrow(() -> {
            EnhancedBeanUtils.copyPropertiesIgnoreNull(request, null);
        });
    }

    @Test
    void testCopyPropertiesIgnoreNullAndEmpty() {
        Organization organization = new Organization();
        organization.setName("原始单位名称");
        organization.setDescription("原始描述");

        OrganizationUpdateRequest request = new OrganizationUpdateRequest();
        request.setName("更新后的单位名称");
        request.setDescription(""); // 空字符串

        // 使用忽略 null 和空字符串的方法
        EnhancedBeanUtils.copyPropertiesIgnoreNullAndEmpty(request, organization);

        assertEquals("更新后的单位名称", organization.getName());
        assertEquals("原始描述", organization.getDescription()); // 应该保持原值
    }

    @Test
    void testCompareWithOriginalBeanUtils() {
        // 这个测试展示了原始 BeanUtils.copyProperties 的问题
        Organization organization = new Organization();
        organization.setName("原始单位名称");
        organization.setDescription("原始描述");
        organization.setTotalQuota(1000);

        OrganizationUpdateRequest request = new OrganizationUpdateRequest();
        request.setName("更新后的单位名称");
        request.setDescription(null); // null 值
        request.setTotalQuota(2000);

        // 使用原始 BeanUtils
        Organization org1 = new Organization();
        org1.setName("原始单位名称");
        org1.setDescription("原始描述");
        org1.setTotalQuota(1000);
        
        BeanUtils.copyProperties(request, org1);
        
        // 原始 BeanUtils 会用 null 覆盖描述
        assertNull(org1.getDescription());
        assertEquals("更新后的单位名称", org1.getName());
        assertEquals(2000, org1.getTotalQuota());

        // 使用我们的增强版本
        Organization org2 = new Organization();
        org2.setName("原始单位名称");
        org2.setDescription("原始描述");
        org2.setTotalQuota(1000);
        
        EnhancedBeanUtils.copyPropertiesIgnoreNull(request, org2);
        
        // 增强版本会保持描述的原值
        assertEquals("原始描述", org2.getDescription());
        assertEquals("更新后的单位名称", org2.getName());
        assertEquals(2000, org2.getTotalQuota());
    }
}
