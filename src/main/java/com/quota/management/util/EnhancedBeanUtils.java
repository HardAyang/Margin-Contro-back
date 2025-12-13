package com.quota.management.util;

import org.springframework.beans.BeanWrapper;
import org.springframework.beans.BeanWrapperImpl;
import org.springframework.beans.BeanUtils;

import java.beans.PropertyDescriptor;

/**
 * 增强的 BeanUtils 工具类
 * 提供忽略 null 值的对象属性复制功能
 */
public class EnhancedBeanUtils {

    /**
     * 复制对象属性，忽略源对象中的 null 值
     * 
     * @param source 源对象
     * @param target 目标对象
     */
    public static void copyPropertiesIgnoreNull(Object source, Object target) {
        if (source == null || target == null) {
            return;
        }

        BeanWrapper src = new BeanWrapperImpl(source);
        BeanWrapper trg = new BeanWrapperImpl(target);
        
        for (PropertyDescriptor pd : src.getPropertyDescriptors()) {
            if (pd.getReadMethod() != null && pd.getWriteMethod() != null) {
                String propertyName = pd.getName();
                Object value = src.getPropertyValue(propertyName);
                
                // 只复制非 null 值
                if (value != null) {
                    try {
                        trg.setPropertyValue(propertyName, value);
                    } catch (Exception e) {
                        // 忽略无法设置的字段，继续处理其他字段
                        continue;
                    }
                }
            }
        }
    }

    /**
     * 复制对象属性，忽略源对象中的 null 值和空字符串
     * 
     * @param source 源对象
     * @param target 目标对象
     */
    public static void copyPropertiesIgnoreNullAndEmpty(Object source, Object target) {
        if (source == null || target == null) {
            return;
        }

        BeanWrapper src = new BeanWrapperImpl(source);
        BeanWrapper trg = new BeanWrapperImpl(target);
        
        for (PropertyDescriptor pd : src.getPropertyDescriptors()) {
            if (pd.getReadMethod() != null && pd.getWriteMethod() != null) {
                String propertyName = pd.getName();
                Object value = src.getPropertyValue(propertyName);
                
                // 忽略 null 值和空字符串
                if (value != null && !(value instanceof String && ((String) value).trim().isEmpty())) {
                    try {
                        trg.setPropertyValue(propertyName, value);
                    } catch (Exception e) {
                        // 忽略无法设置的字段，继续处理其他字段
                        continue;
                    }
                }
            }
        }
    }

    /**
     * 安全的对象属性复制（标准 BeanUtils.copyProperties 的安全版本）
     * 
     * @param source 源对象
     * @param target 目标对象
     */
    public static void safeCopyProperties(Object source, Object target) {
        if (source == null || target == null) {
            return;
        }
        
        try {
            BeanUtils.copyProperties(source, target);
        } catch (Exception e) {
            // 记录错误但不抛出异常，避免影响业务流程
            System.err.println("属性复制失败: " + e.getMessage());
        }
    }
}
