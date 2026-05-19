package com.mixue.pos.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

/**
 * 异步更新工具类
 */
@Slf4j
@Component
public class AsyncUpdateUtils {
    
    /**
     * 异步执行任务
     */
    @Async
    public void asyncExecute(Runnable task) {
        try {
            task.run();
        } catch (Exception e) {
            log.error("异步任务执行失败", e);
        }
    }
    
    /**
     * 异步执行任务（带回调）
     */
    @Async
    public CompletableFuture<Void> asyncExecuteWithCallback(Runnable task, Consumer<Boolean> callback) {
        return CompletableFuture.runAsync(() -> {
            try {
                task.run();
                if (callback != null) {
                    callback.accept(true);
                }
            } catch (Exception e) {
                log.error("异步任务执行失败", e);
                if (callback != null) {
                    callback.accept(false);
                }
            }
        });
    }
}
