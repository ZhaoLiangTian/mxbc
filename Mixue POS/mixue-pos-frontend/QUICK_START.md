# 蜜雪点单系统 - 快速启动指南

## 🎯 前提条件

确保已安装以下软件：
- Node.js 16+ (推荐 18+)
- MySQL 5.7+ 或 8.0+
- Java 17+
- Maven 3.6+

---

## 📋 第一步：初始化数据库

### 方法一：命令行方式（推荐）

```bash
# 进入后端项目目录
cd "c:\Users\ASUS\Desktop\Mixue POS\mixue-pos-backend"

# 创建数据库和表结构
mysql -u root < database\schema.sql

# 插入初始数据
mysql -u root < database\insert_init_data.sql
```

### 方法二：MySQL 客户端工具

1. 打开 Navicat / DBeaver / MySQL Workbench
2. 连接到 MySQL 服务器
3. 依次执行：
   - `database/schema.sql`
   - `database/insert_init_data.sql`

### 验证数据库

```sql
USE mixue_pos;
SHOW TABLES;
-- 应该看到 9 张表

SELECT username, role_id FROM admin;
-- 应该看到 admin 账号
```

---

## 🚀 第二步：启动后端服务

```bash
# 进入后端项目目录
cd "c:\Users\ASUS\Desktop\Mixue POS\mixue-pos-backend"

# 修改数据库密码（如果需要）
# 编辑 src/main/resources/application.yml
# 将 spring.datasource.password 改为你的 MySQL 密码

# 启动后端
mvn spring-boot:run
```

**等待看到以下提示表示启动成功：**
```
蜜雪点单系统启动成功！
访问地址：http://localhost:8080
```

**测试后端接口：**
```bash
curl http://localhost:8080/test/password?password=123456
```

---

## 💻 第三步：启动前端服务

```bash
# 打开新的终端窗口

# 进入前端项目目录
cd "c:\Users\ASUS\Desktop\Mixue POS\mixue-pos-frontend"

# 安装依赖（首次运行需要）
npm install

# 启动前端开发服务器
npm run dev
```

**等待看到以下提示：**
```
VITE v5.0.4  ready in xxx ms

➜  Local:   http://localhost:3000/
➜  Network: use --host to expose
```

**在浏览器中访问：** http://localhost:3000

---

## 🔐 第四步：登录系统

### 默认管理员账号

- **用户名**：admin
- **密码**：admin123

### 登录流程

1. 打开浏览器访问 http://localhost:3000
2. 自动跳转到登录页面
3. 输入用户名和密码
4. 点击"登录"按钮
5. 登录成功后跳转到首页

---

## ✅ 第五步：验证功能

### 测试店铺管理

1. 点击左侧菜单"店铺管理"
2. 应该看到 3 个测试店铺
3. 点击"新增店铺"可以添加新店铺
4. 点击"附近店铺搜索"可以测试坐标功能

### 测试商品管理

1. 点击左侧菜单"商品管理"
2. 选择店铺后查看商品列表
3. 应该看到 4 个测试商品
4. 点击"新增商品"可以添加新商品

### 测试订单管理

1. 点击左侧菜单"订单管理"
2. 查看订单列表（目前为空）
3. 后续可以通过 API 创建测试订单

---

## 🔧 常见问题

### 问题 1：前端无法连接后端

**症状**：登录时提示"网络错误"或 CORS 错误

**解决方案**：
1. 确认后端服务正在运行（访问 http://localhost:8080/test/password?password=123456）
2. 检查 `vite.config.js` 中的代理配置是否正确
3. 重启前端服务

### 问题 2：登录失败，提示"系统错误"

**症状**：输入正确的用户名密码后登录失败

**解决方案**：
1. 检查数据库是否已初始化
2. 确认 admin 表中存在数据：`SELECT * FROM admin;`
3. 检查后端日志是否有错误信息
4. 确认 JWT 配置正确（application.yml）

### 问题 3：npm install 失败

**症状**：安装依赖时报错

**解决方案**：
```bash
# 清除 npm 缓存
npm cache clean --force

# 删除 node_modules 和 package-lock.json
rm -rf node_modules package-lock.json

# 重新安装
npm install
```

### 问题 4：端口被占用

**症状**：启动时提示端口已被占用

**解决方案**：
```bash
# 查找占用端口的进程
netstat -ano | findstr :3000  # 前端
netstat -ano | findstr :8080  # 后端

# 结束进程
taskkill /F /PID <进程ID>
```

---

## 📊 项目文件清单

### 后端项目（mixue-pos-backend）

```
✅ pom.xml                          - Maven 配置
✅ src/main/resources/application.yml - 应用配置
✅ database/schema.sql              - 数据库建表脚本
✅ database/insert_init_data.sql    - 初始数据脚本
✅ src/main/java/com/mixue/pos/     - 后端源码
   ├── controller/                  - 控制器
   ├── entity/                      - 实体类
   ├── mapper/                      - Mapper 接口
   ├── util/                        - 工具类
   ├── config/                      - 配置类
   └── interceptor/                 - 拦截器
```

### 前端项目（mixue-pos-frontend）

```
✅ package.json                     - NPM 配置
✅ vite.config.js                   - Vite 配置
✅ index.html                       - HTML 模板
✅ src/main.js                      - 入口文件
✅ src/App.vue                      - 根组件
✅ src/router/index.js              - 路由配置
✅ src/store/user.js                - 用户状态管理
✅ src/utils/request.js             - Axios 封装
✅ src/api/                         - API 接口定义（8个文件）
✅ src/views/                       - 页面组件（10个文件）
```

---

## 🎉 完成！

现在你已经成功启动了蜜雪点单系统的前后端服务！

**访问地址：**
- 前端：http://localhost:3000
- 后端：http://localhost:8080

**下一步：**
1. 熟悉各个管理模块的功能
2. 根据实际需求扩展功能
3. 优化界面样式和用户体验

---

## 📞 技术支持

如有问题，请查看：
- 后端日志：控制台输出
- 前端日志：浏览器开发者工具 Console
- 网络请求：浏览器开发者工具 Network
