# 蜜雪点单系统 - 后端工具类

## 项目概述

基于 Spring Boot 3.2.0 + MyBatis Plus 的蜜雪点单系统后端，参考 ai-customer-service 项目架构，实现了完整的工具类体系。

## 技术栈

- **框架**: Spring Boot 3.2.0
- **ORM**: MyBatis Plus 3.5.5
- **数据库**: MySQL
- **认证**: JWT (jjwt 0.11.5)
- **密码加密**: BCrypt (Spring Security Crypto)
- **验证码**: easy-captcha 1.6.2
- **Excel处理**: EasyExcel 3.3.3
- **工具库**: Hutool 5.8.24
- **其他**: Lombok, AOP

## 项目结构

```
mixue-pos-backend/
├── src/main/java/com/mixue/pos/
│   ├── MixuePosApplication.java          # 启动类
│   ├── annotation/                        # 自定义注解
│   │   └── OperateLog.java               # 操作日志注解
│   ├── aspect/                           # AOP切面
│   │   └── LogAspect.java                # 日志切面
│   ├── base/                             # 基础类
│   │   └── ExportUtil.java               # 导出工具
│   ├── config/                           # 配置类
│   │   ├── MybatisPlusConfig.java        # MyBatis Plus配置
│   │   ├── MetaObjectHandlerConfig.java  # 自动填充处理器
│   │   └── WebMvcConfig.java             # Web MVC配置
│   ├── controller/                       # 控制器
│   │   └── TestController.java           # 测试控制器
│   ├── dto/                              # 数据传输对象
│   │   └── Result.java                   # 统一响应
│   ├── entity/                           # 实体类
│   │   ├── Store.java                    # 店铺
│   │   ├── Product.java                  # 商品
│   │   ├── Specification.java            # 规格
│   │   ├── Order.java                    # 订单
│   │   ├── User.java                     # 用户
│   │   ├── Admin.java                    # 管理员
│   │   ├── SysLog.java                   # 日志
│   │   └── SysConfig.java                # 系统配置
│   ├── exception/                        # 异常处理
│   │   ├── BusinessException.java        # 业务异常
│   │   ├── GlobalExceptionHandler.java   # 全局异常处理
│   │   └── ErrorCode.java                # 错误码枚举
│   ├── interceptor/                      # 拦截器
│   │   └── JwtInterceptor.java           # JWT拦截器
│   ├── mapper/                           # Mapper接口
│   │   ├── StoreMapper.java
│   │   ├── ProductMapper.java
│   │   └── SysLogMapper.java
│   └── util/                             # 工具类
│       ├── JwtUtil.java                  # JWT Token
│       ├── PasswordUtils.java            # 密码工具
│       ├── TimestampUtils.java           # 时间戳工具
│       ├── ImageService.java             # 图片处理
│       ├── PageUtils.java                # 分页工具
│       ├── CaptchaUtil.java              # 验证码
│       ├── CoordinateUtils.java          # 坐标计算
│       ├── UpdateUtils.java              # 智能更新
│       └── AsyncUpdateUtils.java         # 异步更新
├── src/main/resources/
│   └── application.yml                   # 配置文件
├── database/
│   └── schema.sql                        # 数据库建表脚本
└── pom.xml                               # Maven配置
```

## 核心工具类说明

### 1. 增删改查封装
使用 MyBatis Plus 的 `BaseMapper`，所有 Mapper 继承即可获得完整 CRUD 功能。

### 2. 图片处理 (ImageService)
- 三阶段管理：临时上传 → 原子迁移 → 垃圾回收
- 支持格式：jpg, jpeg, png, gif, webp
- 按日期组织目录结构

### 3. 错误处理
- `BusinessException`: 业务异常
- `GlobalExceptionHandler`: 全局异常处理器
- `ErrorCode`: 统一错误码枚举

### 4. 时间戳工具 (TimestampUtils)
- 时间格式化与解析
- 计算时间差
- 判断时间范围

### 5. Token 管理 (JwtUtil)
- 生成 JWT Token
- 解析 Token 获取用户信息
- 验证 Token 有效性

### 6. 导入导出 (ExportUtil)
- 基于 EasyExcel
- 动态字段导出
- 支持中文表头

### 7. 分页工具 (PageUtils)
- 封装 MyBatis Plus 分页
- 统一分页响应格式

### 8. 验证码 (CaptchaUtil)
- 生成图形验证码
- 内存存储（生产环境建议用 Redis）
- 5分钟有效期

### 9. 坐标计算 (CoordinateUtils)
- Haversine 公式计算距离
- 判断坐标是否在范围内

### 10. 日志记录 (LogAspect)
- AOP 自动记录操作日志
- 使用 `@OperateLog` 注解标记

### 11. 智能更新 (UpdateUtils)
- 比较对象字段变化
- 只在数据真正变化时执行 UPDATE

### 12. 密码加密 (PasswordUtils)
- BCrypt 加密
- 密码强度校验

### 13. 异步更新 (AsyncUpdateUtils)
- 异步执行耗时任务
- 支持回调函数

### 14. RSA 加密 (RsaUtil)
- 生成公钥/私钥对
- 前端使用公钥加密密码
- 后端使用私钥解密

## 快速开始

### 1. 数据库初始化

执行 `database/schema.sql` 创建数据库和表：

```bash
mysql -u root -p < database/schema.sql
```

### 2. 修改配置

编辑 `src/main/resources/application.yml`，修改数据库连接信息：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/mixue_pos?...
    username: your_username
    password: your_password
```

### 3. 启动项目

```bash
mvn spring-boot:run
```

### 4. 测试工具类

访问测试接口验证工具类功能：

```bash
# 测试密码加密
curl http://localhost:8080/test/password?password=123456

# 测试时间戳
curl http://localhost:8080/test/timestamp

# 测试JWT Token
curl http://localhost:8080/test/token

# 测试坐标计算
curl http://localhost:8080/test/coordinate

# 测试异步任务
curl http://localhost:8080/test/async
```

## 数据库表说明

所有表都采用最简基础字段设计，后续可根据需求扩展：

1. **store** - 店铺表（id, name, latitude, longitude, status, create_time, update_time）
2. **product** - 商品表（id, name, price, store_id, status, create_time, update_time）
3. **specification** - 规格表（id, product_id, name, price, create_time, update_time）
4. **orders** - 订单表（id, order_no, user_id, store_id, total_amount, status, create_time, update_time）
5. **user** - 用户表（id, username, password, phone, status, create_time, update_time）
6. **admin** - 管理员表（id, username, password, role_id, status, create_time, update_time）
7. **clerk** - 店员表（id, username, password, nickname, phone, store_id, status, create_time, update_time）
8. **sys_log** - 日志表（id, user_id, operation, ip, status, create_time）
9. **sys_config** - 系统配置表（id, config_key, config_value, create_time, update_time）

## 认证接口说明

### 1. 获取 RSA 公钥
```bash
GET /auth/public-key
```
返回公钥，前端用于加密密码。

### 2. 管理员登录
```bash
POST /auth/admin/login
Content-Type: application/json

{
  "username": "admin",
  "password": "RSA加密后的密码"
}
```

### 3. 店员登录
```bash
POST /auth/clerk/login
Content-Type: application/json

{
  "username": "clerk001",
  "password": "RSA加密后的密码"
}
```

### 4. 管理员注册
```bash
POST /auth/admin/register
Content-Type: application/json

{
  "username": "newadmin",
  "password": "RSA加密后的密码"
}
```

### 5. 店员注册
```bash
POST /auth/clerk/register
Content-Type: application/json

{
  "username": "newclerk",
  "password": "RSA加密后的密码",
  "nickname": "张三",
  "phone": "13800138000",
  "storeId": 1
}
```

## 默认管理员账号

- 用户名: admin
- 密码: admin123
- 角色: 超级管理员

## 注意事项

1. **数据库**: 确保 MySQL 服务已启动
2. **JDK版本**: 需要 JDK 17 或更高版本
3. **Maven**: 建议使用 Maven 3.6+
4. **端口**: 默认端口 8080，可在 application.yml 中修改
5. **JWT密钥**: 生产环境请修改 application.yml 中的 jwt.secret

## 后续扩展建议

1. 添加 Redis 缓存支持
2. 集成 WebSocket 实现实时通知
3. 添加权限控制（RBAC）
4. 完善日志异步存储
5. 添加单元测试
6. 集成 Swagger 文档
7. 添加定时任务（如清理临时文件）

## 许可证

MIT License
