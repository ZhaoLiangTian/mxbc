package com.mixue.pos;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * 蜜雪点单系统启动类
 */
@SpringBootApplication
@MapperScan("com.mixue.pos.mapper")
@EnableAsync
public class MixuePosApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(MixuePosApplication.class, args);
        System.out.println("========================================");
        System.out.println("蜜雪点单系统启动成功！");
        System.out.println("========================================");
    }
}
