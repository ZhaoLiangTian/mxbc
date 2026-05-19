-- ============================================
-- 蜜雪点单系统 - 插入初始管理员账号
-- ============================================

USE mixue_pos;

-- 插入默认管理员（密码: admin123，使用 BCrypt 加密）
-- BCrypt hash for "admin123": $2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy
INSERT INTO admin (username, password, role_id, status) VALUES 
('admin', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 1, 1);

-- 插入测试管理员（密码: test123456）
-- BCrypt hash for "test123456": $2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi
INSERT INTO admin (username, password, role_id, status) VALUES 
('testadmin', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 2, 1);

-- 插入测试店铺
INSERT INTO store (name, latitude, longitude, status) VALUES 
('北京旗舰店', 39.9042, 116.4074, 1),
('上海分店', 31.2304, 121.4737, 1),
('广州分店', 23.1291, 113.2644, 1);

-- 插入测试商品
INSERT INTO product (name, price, store_id, status) VALUES 
('珍珠奶茶', 12.00, 1, 1),
('芝士草莓', 15.00, 1, 1),
('柠檬水', 6.00, 1, 1),
('冰淇淋', 5.00, 1, 1);

-- 插入测试规格
INSERT INTO specification (product_id, name, price) VALUES 
(1, '中杯', 0.00),
(1, '大杯', 2.00),
(2, '中杯', 0.00),
(2, '大杯', 3.00);

-- 插入系统配置
INSERT INTO sys_config (config_key, config_value) VALUES 
('system.name', '蜜雪点单系统'),
('system.version', '1.0.0'),
('upload.max.size', '10485760');

-- 查询验证
SELECT '✅ 初始数据插入完成！' AS message;
SELECT COUNT(*) AS admin_count FROM admin;
SELECT COUNT(*) AS store_count FROM store;
SELECT COUNT(*) AS product_count FROM product;
