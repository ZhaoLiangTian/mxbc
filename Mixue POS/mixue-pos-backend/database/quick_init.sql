-- ============================================
-- 蜜雪点单系统 - 快速初始化脚本
-- ============================================

-- 1. 创建数据库（如果不存在）
CREATE DATABASE IF NOT EXISTS mixue_pos DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE mixue_pos;

-- 2. 创建所有表结构
SOURCE schema.sql;

-- 3. 插入测试店铺数据
INSERT INTO store (name, latitude, longitude, status) VALUES 
('北京旗舰店', 39.9042, 116.4074, 1),
('上海分店', 31.2304, 121.4737, 1),
('广州分店', 23.1291, 113.2644, 1);

-- 4. 插入测试商品数据
INSERT INTO product (name, price, store_id, status) VALUES 
('珍珠奶茶', 12.00, 1, 1),
('芝士草莓', 15.00, 1, 1),
('柠檬水', 6.00, 1, 1),
('冰淇淋', 5.00, 1, 1);

-- 5. 插入测试规格数据
INSERT INTO specification (product_id, name, price) VALUES 
(1, '中杯', 0.00),
(1, '大杯', 2.00),
(2, '中杯', 0.00),
(2, '大杯', 3.00);

-- 6. 插入测试系统配置
INSERT INTO sys_config (config_key, config_value) VALUES 
('system.name', '蜜雪点单系统'),
('system.version', '1.0.0'),
('upload.max.size', '10485760');

-- 7. 查询验证
SELECT '✅ 数据库初始化完成！' AS message;
SELECT COUNT(*) AS store_count FROM store;
SELECT COUNT(*) AS product_count FROM product;
SELECT COUNT(*) AS spec_count FROM specification;
SELECT COUNT(*) AS config_count FROM sys_config;
