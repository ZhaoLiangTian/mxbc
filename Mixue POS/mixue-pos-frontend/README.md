# 蜜雪点单系统 - 前端项目

## 📋 项目简介

基于 Vue3 + Element Plus + Vite 的前后端分离管理系统，实现蜜雪点单系统的管理功能。

## 🚀 技术栈

- **Vue 3.3.8** - 渐进式 JavaScript 框架
- **Vite 5.0.4** - 下一代前端构建工具
- **Element Plus 2.4.4** - Vue 3 组件库
- **Pinia 2.1.7** - Vue 状态管理
- **Vue Router 4.2.5** - Vue 官方路由
- **Axios 1.6.0** - HTTP 客户端
- **JSEncrypt 3.3.2** - RSA 加密库

## 📦 安装依赖

```bash
npm install
```

## 🔧 开发环境启动

```bash
npm run dev
```

访问地址：http://localhost:3000

## 🏗️ 生产环境构建

```bash
npm run build
```

## 📁 项目结构

```
mixue-pos-frontend/
├── src/
│   ├── api/              # API 接口定义
│   │   ├── auth.js       # 认证接口
│   │   ├── store.js      # 店铺接口
│   │   ├── product.js    # 商品接口
│   │   ├── specification.js  # 规格接口
│   │   ├── order.js      # 订单接口
│   │   ├── user.js       # 用户接口
│   │   ├── image.js      # 图片接口
│   │   └── system.js     # 系统配置接口
│   ├── views/            # 页面组件
│   │   ├── Login.vue     # 登录页
│   │   ├── Layout.vue    # 主布局
│   │   ├── Dashboard.vue # 首页
│   │   ├── StoreManage.vue      # 店铺管理
│   │   ├── ProductManage.vue    # 商品管理
│   │   ├── SpecificationManage.vue  # 规格管理
│   │   ├── OrderManage.vue      # 订单管理
│   │   ├── UserManage.vue       # 用户管理
│   │   ├── SystemManage.vue     # 系统管理
│   │   ├── ConfigManage.vue     # 配置管理
│   │   └── LogManage.vue        # 日志管理
│   ├── router/           # 路由配置
│   │   └── index.js
│   ├── store/            # Pinia 状态管理
│   │   └── user.js
│   ├── utils/            # 工具函数
│   │   └── request.js    # Axios 封装
│   ├── App.vue           # 根组件
│   └── main.js           # 入口文件
├── index.html            # HTML 模板
├── vite.config.js        # Vite 配置
├── package.json          # 项目依赖
└── README.md             # 项目说明
```

## ✨ 已实现功能

### 1. 用户认证模块
- ✅ 用户注册（RSA 加密密码）
- ✅ 用户登录（JWT Token）
- ✅ 管理员登录
- ✅ 店员登录
- ✅ 退出登录

### 2. 店铺管理模块
- ✅ 店铺列表查询（分页）
- ✅ 店铺详情查看
- ✅ 新增店铺
- ✅ 编辑店铺
- ✅ 删除店铺
- ✅ 切换店铺状态
- ✅ 附近店铺搜索（基于坐标）

### 3. 商品管理模块
- ✅ 商品列表查询（分页、按店铺筛选）
- ✅ 商品详情查看
- ✅ 新增商品
- ✅ 编辑商品
- ✅ 删除商品
- ✅ 商品统计

### 4. 规格管理模块
- ✅ 规格列表查询（分页、按商品筛选）
- ✅ 规格详情查看
- ✅ 新增规格
- ✅ 编辑规格
- ✅ 删除规格
- ✅ 查询商品的所有规格

### 5. 订单管理模块
- ✅ 订单列表查询（分页、按状态筛选）
- ✅ 订单详情查看
- ✅ 创建订单
- ✅ 更新订单状态
- ✅ 取消订单
- ✅ 订单总额统计
- ✅ 订单数统计
- ✅ 导出订单数据

### 6. 用户管理模块
- ✅ 用户列表查询（分页、搜索）
- ✅ 用户详情查看
- ✅ 更新用户信息
- ✅ 切换用户状态

### 7. 系统管理模块
- ✅ 系统配置列表
- ✅ 新增配置
- ✅ 编辑配置
- ✅ 删除配置
- ✅ 操作日志列表（分页）

### 8. 图片上传模块
- ✅ 图片上传
- ✅ 图片删除

## 🔐 认证流程

1. **获取 RSA 公钥**：`GET /auth/public-key`
2. **前端加密密码**：使用 JSEncrypt 库加密
3. **发送登录请求**：`POST /auth/admin/login`
4. **后端验证**：RSA 解密 → BCrypt 验证
5. **返回 JWT Token**：存储在 localStorage
6. **后续请求**：在 Header 中携带 `Authorization: Bearer {token}`

## 🌐 API 代理配置

开发环境下，所有 `/api` 开头的请求会代理到后端服务器：

```javascript
// vite.config.js
server: {
  proxy: {
    '/api': {
      target: 'http://localhost:8080',
      changeOrigin: true,
      rewrite: (path) => path.replace(/^\/api/, '')
    }
  }
}
```

## 📝 注意事项

1. **后端服务必须先启动**：确保后端运行在 `http://localhost:8080`
2. **数据库必须初始化**：执行 `database/schema.sql` 和 `database/insert_init_data.sql`
3. **默认管理员账号**：admin / admin123
4. **Token 过期处理**：401 错误自动跳转到登录页

## 🎨 样式说明

当前使用 Element Plus 默认样式，界面简洁实用。后续可根据需求自定义主题。

## 📞 联系方式

如有问题，请联系开发团队。
