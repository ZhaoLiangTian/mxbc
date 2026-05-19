# 数据库初始化指南

## 📋 前置条件

1. ✅ MySQL 已安装并运行
2. ✅ Python 3.7+ 已安装（可选，用于 API 注册）
3. ✅ 后端项目已配置好

## 🚀 快速开始（推荐）

### 方式一：一键初始化脚本（Windows）

```bash
# 双击运行或在命令行执行
init.bat
```

脚本会自动：
1. 创建数据库和表结构
2. 插入测试数据
3. 通过 API 注册管理员账号（需要 Python）

### 方式二：手动步骤

#### 第 1 步：初始化数据库

```bash
# 方法 A：使用快速初始化脚本（包含测试数据）
mysql -u root -p < database/quick_init.sql

# 方法 B：只创建表结构
mysql -u root -p < database/schema.sql
```

#### 第 2 步：启动后端服务

```bash
cd mixue-pos-backend
mvn spring-boot:run
```

等待看到 "蜜雪点单系统启动成功！" 提示。

#### 第 3 步：安装 Python 依赖（可选）

```bash
pip install -r requirements.txt
```

#### 第 4 步：通过 API 注册账号

```bash
python init_database.py
```

这会：
- 获取 RSA 公钥
- 注册默认管理员：admin / admin123
- 注册测试管理员：testadmin / test123456

## 📊 初始化后的数据

### 数据库表（9张）
- ✅ store - 店铺表（3条测试数据）
- ✅ product - 商品表（4条测试数据）
- ✅ specification - 规格表（4条测试数据）
- ✅ orders - 订单表（空）
- ✅ user - 用户表（空）
- ✅ admin - 管理员表（通过 API 注册）
- ✅ clerk - 店员表（空）
- ✅ sys_log - 日志表（空）
- ✅ sys_config - 系统配置表（3条配置）

### 测试店铺
| ID | 名称 | 纬度 | 经度 |
|----|------|------|------|
| 1 | 北京旗舰店 | 39.9042 | 116.4074 |
| 2 | 上海分店 | 31.2304 | 121.4737 |
| 3 | 广州分店 | 23.1291 | 113.2644 |

### 测试商品
| ID | 名称 | 价格 | 店铺ID |
|----|------|------|--------|
| 1 | 珍珠奶茶 | 12.00 | 1 |
| 2 | 芝士草莓 | 15.00 | 1 |
| 3 | 柠檬水 | 6.00 | 1 |
| 4 | 冰淇淋 | 5.00 | 1 |

### 管理员账号
| 用户名 | 密码 | 角色 |
|--------|------|------|
| admin | admin123 | 超级管理员 |
| testadmin | test123456 | 普通管理员 |

## 🔧 常见问题

### Q1: MySQL 命令找不到？

**解决方案：**
- Windows: 将 MySQL 的 bin 目录添加到系统环境变量 PATH
- 或使用完整路径：`C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe -u root -p`

### Q2: 连接失败？

**检查项：**
1. MySQL 服务是否启动
2. 用户名密码是否正确（默认 root/root）
3. 端口是否为 3306

**修改配置：**
编辑 `src/main/resources/application.yml`：
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/mixue_pos?...
    username: your_username
    password: your_password
```

### Q3: Python 脚本执行失败？

**解决方案：**
```bash
# 1. 确保安装了依赖
pip install requests pycryptodome

# 2. 确保后端已启动
# 访问 http://localhost:8080/test/timestamp 验证

# 3. 重新运行
python init_database.py
```

### Q4: 如何重置数据库？

```bash
# 删除数据库
mysql -u root -p -e "DROP DATABASE IF EXISTS mixue_pos;"

# 重新初始化
mysql -u root -p < database/quick_init.sql
python init_database.py
```

## 🧪 验证初始化

### 1. 检查数据库

```sql
USE mixue_pos;
SHOW TABLES;
SELECT * FROM store;
SELECT * FROM product;
SELECT * FROM admin;
```

### 2. 测试 API

```bash
# 测试时间戳工具
curl http://localhost:8080/test/timestamp

# 测试 RSA 加密
curl http://localhost:8080/test/rsa

# 测试坐标计算
curl http://localhost:8080/test/store-coordinate

# 获取公钥
curl http://localhost:8080/auth/public-key

# 管理员登录
curl -X POST http://localhost:8080/auth/admin/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"RSA加密后的密码"}'
```

### 3. 浏览器访问

打开浏览器访问：
- http://localhost:8080/test/timestamp
- http://localhost:8080/test/token
- http://localhost:8080/test/coordinate

应该能看到 JSON 响应。

## 📝 下一步

1. ✅ 数据库初始化完成
2. ✅ 后端服务启动
3. 📖 阅读 README.md 了解工具类使用
4. 🎯 开始开发业务功能
5. 🧪 编写单元测试

## 💡 提示

- **生产环境**：请修改默认密码和 JWT 密钥
- **数据安全**：不要在代码中硬编码敏感信息
- **备份数据**：定期备份数据库
- **日志查看**：关注控制台输出的日志信息

---

如有问题，请查看：
- 后端日志输出
- MySQL 错误日志
- Python 脚本错误提示
