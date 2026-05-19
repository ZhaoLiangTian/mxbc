package com.mixue.pos.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.mixue.pos.entity.Admin;
import com.mixue.pos.mapper.AdminMapper;
import com.mixue.pos.util.PasswordUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * 系统初始化器
 * 在应用启动时自动执行初始化任务
 */
@Slf4j
@Component
public class SystemInitializer implements CommandLineRunner {
    
    @Autowired
    private AdminMapper adminMapper;
    
    // 默认管理员账号信息
    private static final String DEFAULT_USERNAME = "admin";
    private static final String DEFAULT_PASSWORD = "admin123";
    private static final Integer DEFAULT_ROLE_ID = 1;
    
    @Override
    public void run(String... args) throws Exception {
        log.info("=== 开始系统初始化 ===");
        
        // 1. 检查并创建默认管理员
        initDefaultAdmin();
        
        log.info("=== 系统初始化完成 ===");
    }
    
    /**
     * 初始化默认管理员账号
     * 如果admin账号不存在，则自动创建
     */
    private void initDefaultAdmin() {
        log.info("检查默认管理员账号...");
        
        // 查询admin账号是否存在
        Admin existingAdmin = adminMapper.selectOne(
            new LambdaQueryWrapper<Admin>()
                .eq(Admin::getUsername, DEFAULT_USERNAME)
        );
        
        if (existingAdmin != null) {
            log.info("✅ 默认管理员账号已存在: {}", DEFAULT_USERNAME);
            return;
        }
        
        // 创建默认管理员
        log.info("⚠️  默认管理员账号不存在，正在创建...");
        
        Admin admin = new Admin();
        admin.setUsername(DEFAULT_USERNAME);
        admin.setPassword(PasswordUtils.encode(DEFAULT_PASSWORD));
        admin.setRoleId(DEFAULT_ROLE_ID);
        admin.setStatus(1);
        
        int result = adminMapper.insert(admin);
        
        if (result > 0) {
            log.info("✅ 默认管理员账号创建成功！");
            log.info("   用户名: {}", DEFAULT_USERNAME);
            log.info("   密码: {}", DEFAULT_PASSWORD);
            log.info("   角色ID: {}", DEFAULT_ROLE_ID);
        } else {
            log.error("❌ 默认管理员账号创建失败！");
        }
    }
}
