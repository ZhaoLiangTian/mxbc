package com.mixue.pos.util;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mixue.pos.dto.Result;

/**
 * 分页工具类
 */
public class PageUtils {
    
    /**
     * 创建分页对象
     */
    public static <T> IPage<T> toPage(int current, int size) {
        return new Page<>(current, size);
    }
    
    /**
     * 构建分页响应结果
     */
    public static <T> Result<IPage<T>> buildPageResult(IPage<T> page) {
        return Result.success(page);
    }
}
