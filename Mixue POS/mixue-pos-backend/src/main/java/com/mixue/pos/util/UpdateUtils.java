package com.mixue.pos.util;

import java.lang.reflect.Field;
import java.time.LocalDateTime;

/**
 * 智能更新工具类
 */
public class UpdateUtils {
    
    /**
     * 判断对象是否有变化
     */
    public static <T> boolean hasChanges(T oldEntity, T newEntity) {
        if (oldEntity == null || newEntity == null) {
            return true;
        }
        
        Class<?> clazz = oldEntity.getClass();
        for (Field field : clazz.getDeclaredFields()) {
            field.setAccessible(true);
            try {
                Object oldValue = field.get(oldEntity);
                Object newValue = field.get(newEntity);
                
                // 忽略时间字段
                if (field.getType() == LocalDateTime.class) {
                    continue;
                }
                
                if (!equals(oldValue, newValue)) {
                    return true;
                }
            } catch (IllegalAccessException e) {
                // 忽略
            }
        }
        return false;
    }
    
    /**
     * 合并变化
     */
    public static <T> void mergeChanges(T oldEntity, T newEntity) {
        if (oldEntity == null || newEntity == null) {
            return;
        }
        
        Class<?> clazz = oldEntity.getClass();
        for (Field field : clazz.getDeclaredFields()) {
            field.setAccessible(true);
            try {
                Object newValue = field.get(newEntity);
                if (newValue != null) {
                    field.set(oldEntity, newValue);
                }
            } catch (IllegalAccessException e) {
                // 忽略
            }
        }
    }
    
    private static boolean equals(Object obj1, Object obj2) {
        if (obj1 == null && obj2 == null) {
            return true;
        }
        if (obj1 == null || obj2 == null) {
            return false;
        }
        return obj1.equals(obj2);
    }
}
