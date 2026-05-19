# 蜜雪点单系统 - 需求分析报告

> 基于现有数据库结构和工具类的能力评估
> 
> 参考项目：ai-customer-service
> 分析日期：2026-05-18

---

## 📊 一、项目现状概览

### 1.1 数据库表结构（9张表）

| 表名 | 字段数 | 核心字段 | 状态 |
|------|--------|----------|------|
| store | 7 | id, name, latitude, longitude, status | ✅ 最简设计 |
| product | 7 | id, name, price, store_id, status | ✅ 最简设计 |
| specification | 6 | id, product_id, name, price | ✅ 最简设计 |
| orders | 7 | id, order_no, user_id, store_id, total_amount, status | ✅ 最简设计 |
| user | 6 | id, username, password, phone, status | ✅ 最简设计 |
| admin | 6 | id, username, password, role_id, status | ✅ 最简设计 |
| clerk | 8 | id, username, password, nickname, phone, store_id, status | ✅ 最简设计 |
| sys_log | 5 | id, user_id, operation, ip, status, create_time | ✅ 最简设计 |
| sys_config | 4 | id, config_key, config_value | ✅ 最简设计 |

### 1.2 工具类清单（13个）

| 工具类 | 功能 | 状态 |
|--------|------|------|
| JwtUtil | JWT Token 生成、验证、解析 | ✅ 完整 |
| RsaUtil | RSA 加密/解密（密码传输） | ✅ 完整 |
| PasswordUtils | BCrypt 密码加密验证 | ✅ 完整 |
| CaptchaUtil | 图形验证码生成 | ✅ 完整 |
| CoordinateUtils | 坐标距离计算（Haversine） | ✅ 完整 |
| ImageService | 图片上传、删除、压缩 | ✅ 完整 |
| PageUtils | 分页参数封装 | ✅ 基础 |
| TimestampUtils | 时间戳转换工具 | ✅ 完整 |
| UpdateUtils | 增量更新（只更新变化字段） | ✅ 完整 |
| AsyncUpdateUtils | 异步更新工具 | ✅ 基础 |
| PageUtils | 分页封装 | ✅ 基础 |
| Result | 统一响应封装 | ✅ 完整 |
| LogAspect | AOP 日志切面 | ✅ 完整 |

### 1.3 配置类（3个）

- **WebMvcConfig** - JWT 拦截器配置
- **MybatisPlusConfig** - 自动填充配置
- **JwtInterceptor** - 认证拦截器

---

##  二、现有能力评估

### 2.1 店铺管理模块

#### ✅ 可实现功能

| 功能 | 依赖工具/字段 | 实现方式 |
|------|--------------|---------|
| 店铺 CRUD | MyBatis Plus BaseMapper | 标准增删改查 |
| 店铺状态切换 | status 字段 | UpdateUtils |
| **附近店铺搜索** | **CoordinateUtils + latitude/longitude** | **核心亮点 ✨** |
| 店铺距离排序 | CoordinateUtils | 计算距离后排序 |
| 店铺列表分页 | PageUtils + MyBatis Plus | 标准分页 |
| 店铺日志记录 | LogAspect + SysLog | AOP 自动记录 |

#### ⚠️ 受限功能（需要扩展字段）

| 功能 | 缺失字段 | 优先级 |
|------|---------|--------|
| 店铺图片展示 | 无 image 字段 |  高 |
| 店铺地址显示 | 无 address 字段 |  高 |
| 店铺联系电话 | 无 phone 字段 | 🟡 中 |
| 店铺营业时间 | 无 business_hours 字段 | 🟡 中 |
| 店铺描述信息 | 无 description 字段 | 🟢 低 |

**评估结论：** 基础 CRUD 完整，坐标功能是亮点，但缺少地址和图片等核心展示字段。

---

### 2.2 商品管理模块

#### ✅ 可实现功能

| 功能 | 依赖工具/字段 | 实现方式 |
|------|--------------|---------|
| 商品 CRUD | MyBatis Plus BaseMapper | 标准增删改查 |
| 按店铺筛选商品 | store_id 字段 | 条件查询 |
| 商品状态管理 | status 字段 | 启用/禁用 |
| 商品价格显示 | price 字段 | 直接读取 |
| 商品分页列表 | PageUtils | 标准分页 |
| 商品增量更新 | UpdateUtils | 只更新变化字段 |

#### ⚠️ 受限功能（需要扩展字段）

| 功能 | 缺失字段 | 优先级 |
|------|---------|--------|
| 商品图片展示 | 无 image 字段 | 🔴 高 |
| 商品库存管理 | 无 stock 字段 | 🔴 高 |
| 商品分类 | 无 category 字段 | 🔴 高 |
| 商品销量统计 | 无 sales 字段 |  中 |
| 商品排序权重 | 无 sort 字段 |  中 |
| 商品详细描述 | 无 description 字段 | 🟢 低 |
| 商品标签/推荐 | 无 tags 字段 | 🟢 低 |

**评估结论：** 基础商品管理可用，但缺少图片和库存，无法支撑完整点单流程。

---

### 2.3 规格管理模块

#### ✅ 可实现功能

| 功能 | 依赖工具/字段 | 实现方式 |
|------|--------------|---------|
| 规格 CRUD | MyBatis Plus BaseMapper | 标准增删改查 |
| 商品规格关联 | product_id 字段 | 外键查询 |
| 规格价格计算 | price 字段 | 价格叠加 |
| 规格列表查询 | 按 product_id 查询 | 条件查询 |

#### ⚠️ 受限功能（需要扩展字段）

| 功能 | 缺失字段 | 优先级 |
|------|---------|--------|
| 规格库存 | 无 stock 字段 | 🔴 高 |
| 规格编码/SKU | 无 sku_code 字段 | 🔴 高 |
| 规格排序 | 无 sort 字段 | 🟡 中 |
| 规格图片 | 无 image 字段 | 🟢 低 |

**评估结论：** 规格基础管理可用，但缺少库存和 SKU 编码，无法支持实际销售。

---

### 2.4 订单管理模块

#### ✅ 可实现功能

| 功能 | 依赖工具/字段 | 实现方式 |
|------|--------------|---------|
| 订单创建 | MyBatis Plus | 插入记录 |
| 订单号生成 | order_no 字段 | 需自行实现规则 |
| 订单状态流转 | status 字段（0-3） | 状态机 |
| 按用户查询订单 | user_id 索引 | 条件查询 |
| 按店铺查询订单 | store_id 索引 | 条件查询 |
| 订单列表分页 | PageUtils | 标准分页 |
| 订单统计（总额） | total_amount 字段 | SUM 查询 |

#### ️ 受限功能（需要扩展字段/表）

| 功能 | 缺失内容 | 优先级 |
|------|---------|--------|
| **订单明细表** | **无 order_item 表** | 🔴 **极高** |
| 支付方式 | 无 payment_method 字段 |  高 |
| 支付时间 | 无 pay_time 字段 | 🔴 高 |
| 配送方式 | 无 delivery_type 字段 | 🟡 中 |
| 收货信息 | 无 address 字段 |  中 |
| 订单备注 | 无 remark 字段 | 🟡 中 |
| 退款信息 | 无 refund 相关 | 🟡 中 |
| 优惠券/折扣 | 无 discount 字段 | 🟢 低 |

**评估结论：** ️ **严重缺陷** - 缺少订单明细表（order_item），无法记录用户点了哪些商品和规格。这是点单系统的核心！

---

### 2.5 用户管理模块

#### ✅ 可实现功能

| 功能 | 依赖工具/字段 | 实现方式 |
|------|--------------|---------|
| 用户注册 | RSA + BCrypt | AuthController |
| 用户登录 | JwtUtil + PasswordUtils | 双重加密 |
| 用户信息查询 | username/phone | 条件查询 |
| 用户状态管理 | status 字段 | 启用/禁用 |
| 用户分页列表 | PageUtils | 标准分页 |

#### ⚠️ 受限功能（需要扩展字段）

| 功能 | 缺失字段 | 优先级 |
|------|---------|--------|
| 用户头像 | 无 avatar 字段 |  中 |
| 用户等级/积分 | 无 level/points 字段 | 🟡 中 |
| 默认收货地址 | 无 address 字段 | 🟡 中 |
| 最后登录时间 | 无 last_login 字段 | 🟢 低 |
| 用户来源 | 无 source 字段 | 🟢 低 |

**评估结论：** 用户认证体系完整（RSA+BCrypt+JWT），基础管理可用。

---

### 2.6 管理员/店员模块

#### ✅ 可实现功能

| 功能 | 依赖工具/字段 | 实现方式 |
|------|--------------|---------|
| 管理员登录 | RSA + BCrypt + JWT | AuthController |
| 店员登录 | RSA + BCrypt + JWT | AuthController |
| 角色权限控制 | role_id 字段 | 1=超级, 2=普通 |
| 店员绑定店铺 | clerk.store_id | 外键关联 |
| 账号状态管理 | status 字段 | 启用/禁用 |

#### ⚠️ 受限功能（需要扩展）

| 功能 | 缺失内容 | 优先级 |
|------|---------|--------|
| 权限粒度控制 | 无 permission 表 | 🔴 高 |
| 操作日志详情 | sys_log 字段不足 | 🟡 中 |
| 店员排班 | 无 schedule 表 | 🟡 中 |
| 角色自定义 | 无 role 表 |  低 |

**评估结论：** 三端登录体系完整（管理员/店员/用户），权限基础可用。

---

### 2.7 系统管理模块

#### ✅ 可实现功能

| 功能 | 依赖工具/字段 | 实现方式 |
|------|--------------|---------|
| 操作日志记录 | LogAspect + SysLog | AOP 自动记录 |
| 日志查询分页 | PageUtils | 标准分页 |
| 按用户查日志 | user_id 索引 | 条件查询 |
| 按时间查日志 | create_time 索引 | 时间范围查询 |
| 系统配置 CRUD | SysConfig | 键值对存储 |

#### ⚠️ 受限功能（需要扩展）

| 功能 | 缺失内容 | 优先级 |
|------|---------|--------|
| 日志导出 | 无 ExportUtil | 🟡 中 |
| 配置分类 | 无 category 字段 | 🟢 低 |
| 配置描述 | 无 description 字段 |  低 |
| 监控面板 | 无相关表 | 🟢 低 |

**评估结论：** 日志和配置基础功能完整。

---

## 🔧 三、工具类能力评估

### 3.1 已实现工具类（13个）

| 工具类 | 能力评级 | 说明 |
|--------|---------|------|
| **JwtUtil** | ⭐⭐⭐⭐⭐ | 完整，支持 Token 生成、验证、解析 |
| **RsaUtil** | ⭐⭐⭐⭐⭐ | 完整，RSA 密钥对生成、加解密 |
| **PasswordUtils** | ⭐⭐⭐⭐⭐ | 完整，BCrypt 加密验证 |
| **CoordinateUtils** | ⭐⭐⭐⭐⭐ | 完整，Haversine 距离计算 |
| **ImageService** | ⭐⭐⭐⭐ | 良好，支持上传、删除、压缩 |
| **CaptchaUtil** | ⭐⭐⭐⭐ | 良好，图形验证码生成 |
| **UpdateUtils** | ⭐⭐⭐⭐ | 良好，增量更新逻辑 |
| **Result** | ⭐⭐⭐⭐ | 完整，统一响应封装 |
| **LogAspect** | ⭐⭐⭐⭐ | 良好，AOP 日志切面 |
| **TimestampUtils** | ⭐⭐ | 基础，时间戳转换 |
| **PageUtils** | ⭐⭐⭐ | 基础，分页参数封装 |
| **AsyncUpdateUtils** | ⭐⭐ | 简单，异步更新封装 |

### 3.2 缺失的关键工具类（参考 ai-customer-service）

| 工具类 | 功能 | 优先级 |
|--------|------|--------|
| **ExportUtil** | 动态字段导出（Excel） | 🔴 高 |
| **ImportUtil** | Excel 导入解析 | 🔴 高 |
| **ExportConfig** | 导出配置封装 |  高 |
| **BaseImportService** | 通用导入服务 | 🟡 中 |
| **ExportContext** | 导出上下文（线程安全） |  中 |
| **ImportContext** | 导入上下文（线程安全） | 🟡 中 |
| **ValidationResult** | 数据校验结果封装 | 🟡 中 |
| **SecurityUtils** | 当前用户信息获取 | 🔴 高 |
| **OrderNoUtil** | 订单号生成工具 | 🔴 高 |
| **RedisUtil** | Redis 缓存工具 | 🟡 中 |
| **WebSocketUtil** | WebSocket 消息推送 | 🟡 中 |

---

## 📋 四、可实现的完整业务流程

### 4.1 完整点单流程（当前可实现 70%）

```
用户端：
1. 浏览附近店铺 ✅ (CoordinateUtils + store.latitude/longitude)
2. 选择店铺 ✅ 
3. 浏览商品列表 ✅ (product.store_id 筛选)
4. 查看商品规格 ✅ (specification.product_id 关联)
5. 加入购物车 ❌ (缺少 order_item 表)
6. 创建订单 ⚠️ (orders 表缺少明细关联)
7. 支付  (缺少支付模块)
8. 查看订单状态 ✅ (orders.status)
9. 订单完成 ✅

商家端：
1. 店员登录 ✅ (clerk 表 + JWT)
2. 查看店铺订单 ✅ (orders.store_id 筛选)
3. 接单/拒单 ✅ (orders.status 更新)
4. 完成订单 ✅ (orders.status 更新)
5. 订单统计 ⚠️ (只能统计总额，缺少明细统计)

管理端：
1. 管理员登录 ✅ (admin 表 + JWT)
2. 店铺管理 ✅ (store CRUD)
3. 商品管理 ✅ (product CRUD)
4. 规格管理 ✅ (specification CRUD)
5. 订单管理 ⚠️ (缺少明细)
6. 用户管理 ✅ (user CRUD)
7. 店员管理 ✅ (clerk CRUD)
8. 日志查看 ✅ (sys_log 查询)
9. 系统配置 ✅ (sys_config CRUD)
```

**整体可实现度：约 70%**

---

### 4.2 核心亮点功能

#### ✨ 附近店铺搜索（完全可实现）

```java
// 伪代码示例
List<Store> stores = storeMapper.selectList(
    new QueryWrapper<Store>().eq("status", 1)
);

// 计算距离并排序
stores.sort((a, b) -> {
    double distA = CoordinateUtils.calculateDistance(
        userLat, userLon, 
        a.getLatitude().doubleValue(), a.getLongitude().doubleValue()
    );
    double distB = CoordinateUtils.calculateDistance(
        userLat, userLon, 
        b.getLatitude().doubleValue(), b.getLongitude().doubleValue()
    );
    return Double.compare(distA, distB);
});
```

#### ✨ RSA + BCrypt 双重加密（已实现）

- 前端 RSA 公钥加密密码（传输安全）
- 后端 RSA 私钥解密
- BCrypt 存储验证（存储安全）

#### ✨ 增量更新工具（已实现）

```java
// 只更新变化的字段，避免全量覆盖
UpdateUtils.updateIfChanged(entity, oldEntity);
```

---

##  五、关键缺陷分析

### 5.1 🔴 极高优先级（阻塞核心业务）

| 问题 | 影响 | 解决方案 |
|------|------|---------|
| **缺少 order_item 表** | 无法记录订单明细（点了什么商品/规格） | **必须新增 order_item 表** |
| 商品无图片字段 | 无法展示商品图片 | store 表添加 image 字段 |
| 商品无库存字段 | 无法控制销量 | product 表添加 stock 字段 |
| 规格无库存字段 | 无法控制规格销量 | specification 表添加 stock 字段 |
| 规格无 SKU 编码 | 无法唯一标识规格 | specification 表添加 sku_code 字段 |

### 5.2 🟡 中优先级（影响用户体验）

| 问题 | 影响 | 解决方案 |
|------|------|---------|
| 店铺无地址 | 用户不知道店铺在哪 | store 表添加 address 字段 |
| 订单无支付方式 | 无法记录支付信息 | orders 表添加 payment_method, pay_time |
| 订单无配送信息 | 无法支持外卖 | orders 表添加 delivery_type, address |
| 用户无头像 | 个人中心不完整 | user 表添加 avatar 字段 |
| 缺少 Excel 导入导出 | 批量操作不便 | 添加 ExportUtil, ImportUtil |
| 缺少 SecurityUtils | 获取当前用户不便 | 添加 SecurityUtils 工具类 |

### 5.3 🟢 低优先级（锦上添花）

| 问题 | 影响 | 解决方案 |
|------|------|---------|
| 商品无分类 | 无法分类展示 | product 表添加 category 字段 |
| 商品无销量 | 无法做热销排行 | product 表添加 sales 字段 |
| 用户无积分 | 无法做会员体系 | user 表添加 points, level 字段 |
| 缺少 Redis 缓存 | 性能优化 | 添加 RedisUtil |
| 缺少 WebSocket | 实时推送 | 添加 WebSocket 配置 |

---

## 📐 六、数据库扩展建议

### 6.1 必须新增的表（1张）

```sql
-- 订单明细表（核心！）
CREATE TABLE IF NOT EXISTS order_item (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_id BIGINT NOT NULL COMMENT '订单ID',
    product_id BIGINT NOT NULL COMMENT '商品ID',
    specification_id BIGINT COMMENT '规格ID',
    product_name VARCHAR(100) NOT NULL COMMENT '商品名称（快照）',
    spec_name VARCHAR(50) COMMENT '规格名称（快照）',
    price DECIMAL(10,2) NOT NULL COMMENT '单价',
    quantity INT NOT NULL DEFAULT 1 COMMENT '数量',
    subtotal DECIMAL(10,2) NOT NULL COMMENT '小计',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_order_id (order_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单明细表';
```

### 6.2 必须扩展的字段

```sql
-- store 表扩展
ALTER TABLE store ADD COLUMN image VARCHAR(255) COMMENT '店铺图片';
ALTER TABLE store ADD COLUMN address VARCHAR(255) COMMENT '详细地址';
ALTER TABLE store ADD COLUMN phone VARCHAR(20) COMMENT '联系电话';

-- product 表扩展
ALTER TABLE product ADD COLUMN image VARCHAR(255) COMMENT '商品图片';
ALTER TABLE product ADD COLUMN stock INT NOT NULL DEFAULT 0 COMMENT '库存';
ALTER TABLE product ADD COLUMN category VARCHAR(50) COMMENT '分类';
ALTER TABLE product ADD COLUMN sales INT NOT NULL DEFAULT 0 COMMENT '销量';
ALTER TABLE product ADD COLUMN sort INT NOT NULL DEFAULT 0 COMMENT '排序权重';

-- specification 表扩展
ALTER TABLE specification ADD COLUMN stock INT NOT NULL DEFAULT 0 COMMENT '库存';
ALTER TABLE specification ADD COLUMN sku_code VARCHAR(50) COMMENT 'SKU编码';
ALTER TABLE specification ADD COLUMN sort INT NOT NULL DEFAULT 0 COMMENT '排序';

-- orders 表扩展
ALTER TABLE orders ADD COLUMN payment_method TINYINT COMMENT '支付方式：1微信 2支付宝 3现金';
ALTER TABLE orders ADD COLUMN pay_time DATETIME COMMENT '支付时间';
ALTER TABLE orders ADD COLUMN delivery_type TINYINT COMMENT '配送方式：1堂食 2自取 3外卖';
ALTER TABLE orders ADD COLUMN address VARCHAR(255) COMMENT '收货地址';
ALTER TABLE orders ADD COLUMN remark VARCHAR(500) COMMENT '订单备注';

-- user 表扩展
ALTER TABLE user ADD COLUMN avatar VARCHAR(255) COMMENT '头像';
ALTER TABLE user ADD COLUMN nickname VARCHAR(50) COMMENT '昵称';

-- sys_log 表扩展
ALTER TABLE sys_log ADD COLUMN method VARCHAR(100) COMMENT '请求方法';
ALTER TABLE sys_log ADD COLUMN params TEXT COMMENT '请求参数';
ALTER TABLE sys_log ADD COLUMN cost_time BIGINT COMMENT '耗时(ms)';
ALTER TABLE sys_log ADD COLUMN error_msg TEXT COMMENT '错误信息';
```

---

## 🛠 七、工具类补充建议

### 7.1 必须补充的工具类（5个）

#### 1. **OrderNoUtil** - 订单号生成工具

```java
public class OrderNoUtil {
    /**
     * 生成订单号：年月日时分秒 + 6位随机数
     * 格式：20260518153045 + 123456
     */
    public static String generate() {
        // 实现
    }
}
```

#### 2. **SecurityUtils** - 安全工具类

```java
public class SecurityUtils {
    /**
     * 获取当前登录用户 ID
     */
    public static Long getCurrentUserId() {
        // 从 JWT 或 Session 获取
    }
    
    /**
     * 获取当前登录用户类型
     */
    public static String getCurrentUserType() {
        // admin / clerk / user
    }
}
```

#### 3. **ExportUtil** - Excel 导出工具（参考 ai-customer-service）

```java
public class ExportUtil {
    /**
     * 动态字段导出
     */
    public static void export(HttpServletResponse response, 
                             ExportConfig config,
                             List<Map<String, Object>> dataList) {
        // 使用 EasyExcel 实现
    }
}
```

#### 4. **ImportUtil** - Excel 导入工具

```java
public class ImportUtil {
    /**
     * Excel 导入解析
     */
    public static <T> List<T> importExcel(MultipartFile file, 
                                         Class<T> clazz) {
        // 使用 EasyExcel 实现
    }
}
```

#### 5. **ExportConfig** - 导出配置类

```java
public class ExportConfig {
    private String fileName;           // 文件名
    private String sheetName;          // Sheet 名称
    private List<String> fields;       // 导出字段
    private Map<String, String> headerMap; // 字段映射
    // getter/setter
}
```

### 7.2 可选补充的工具类（3个）

| 工具类 | 功能 | 优先级 |
|--------|------|--------|
| RedisUtil | Redis 缓存操作 | 🟡 中 |
| WebSocketUtil | WebSocket 消息推送 |  中 |
| ValidationUtil | 数据校验工具 | 🟢 低 |

---

## 📊 八、功能实现度总结

### 8.1 模块实现度

| 模块 | 实现度 | 说明 |
|------|--------|------|
| **店铺管理** | 60% | 基础 CRUD + 坐标功能完整，缺少地址/图片 |
| **商品管理** | 50% | 基础 CRUD 完整，缺少图片/库存/分类 |
| **规格管理** | 60% | 基础 CRUD 完整，缺少库存/SKU 编码 |
| **订单管理** | 30% | ⚠️ 缺少 order_item 表，无法记录明细 |
| **用户管理** | 80% | 认证体系完整，缺少头像/积分等 |
| **管理员/店员** | 85% | 三端登录完整，权限基础可用 |
| **系统管理** | 70% | 日志/配置完整，缺少导入导出 |

### 8.2 整体实现度

**当前可实现功能：约 60%**

```
完整可用（可直接开发）：
✅ 用户/管理员/店员登录注册
✅ 店铺列表 + 附近店铺搜索
✅ 商品列表 + 规格选择
✅ 订单创建（基础）+ 状态管理
✅ 日志记录 + 系统配置

部分可用（需扩展字段）：
⚠️ 店铺详情（缺地址/图片）
⚠️ 商品详情（缺图片/库存）
️ 订单管理（缺明细表）
⚠️ 数据统计（缺关联表）

不可用（需新增表/工具类）：
❌ 订单明细管理
❌ Excel 导入导出
❌ 购物车功能
❌ 支付模块
```

---

## 🎯 九、下一步行动计划

### Phase 1：核心阻塞问题解决（必须）

- [ ] **新增 order_item 表**（订单明细）
- [ ] **扩展 store 表**（添加 image, address, phone）
- [ ] **扩展 product 表**（添加 image, stock, category, sales, sort）
- [ ] **扩展 specification 表**（添加 stock, sku_code, sort）
- [ ] **扩展 orders 表**（添加 payment_method, pay_time, delivery_type, address, remark）
- [ ] **创建 OrderNoUtil**（订单号生成）

### Phase 2：工具类补充（重要）

- [ ] **创建 SecurityUtils**（获取当前用户）
- [ ] **创建 ExportUtil**（Excel 导出）
- [ ] **创建 ImportUtil**（Excel 导入）
- [ ] **创建 ExportConfig**（导出配置）
- [ ] **扩展 SysLog 表**（添加 method, params, cost_time）

### Phase 3：功能完善（优化）

- [ ] 扩展 user 表（添加 avatar, nickname）
- [ ] 创建 RedisUtil（缓存优化）
- [ ] 完善权限控制（基于 role_id）
- [ ] 添加数据统计接口（订单统计、商品销量）
- [ ] 添加购物车功能（可考虑 Redis 实现）

### Phase 4：高级功能（可选）

- [ ] WebSocket 实时推送
- [ ] 支付模块集成
- [ ] 优惠券/折扣系统
- [ ] 会员积分系统
- [ ] 数据统计面板

---

## 📝 十、总结

### 现有优势

1. ✅ **认证体系完整**：RSA + BCrypt + JWT 双重加密，三端登录
2. ✅ **坐标功能亮点**：CoordinateUtils 支持附近店铺搜索
3. ✅ **工具类基础扎实**：13个工具类覆盖核心场景
4. ✅ **架构清晰**：分层明确，参考了 ai-customer-service 的优秀设计
5. ✅ **数据库设计合理**：最简字段策略，便于后续扩展

### 核心缺陷

1. ❌ **缺少 order_item 表**：无法记录订单明细，这是点单系统的核心
2.  **商品/规格无库存**：无法控制销量
3. ❌ **商品/店铺无图片**：用户体验差
4. ❌ **缺少导入导出工具**：批量操作不便
5. ❌ **订单缺少支付/配送信息**：无法完整支撑业务

### 建议

1. **立即新增 order_item 表**，这是阻塞订单功能的核心问题
2. **优先扩展 store/product/specification 表**，添加图片、库存等核心字段
3. **补充 ExportUtil/ImportUtil**，参考 ai-customer-service 的实现
4. **创建 SecurityUtils**，简化用户信息获取
5. **分阶段实施**，先解决阻塞问题，再逐步完善功能

---

**报告生成时间：** 2026-05-18  
**分析依据：** 现有数据库表结构 + 工具类 + ai-customer-service 参考项目  
**可实现度评估：** 约 60%（解决 order_item 后可达 80%）
