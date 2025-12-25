# 在线书店系统 (Online Bookstore System)

一个基于 Spring Boot + Vue 3 的前后端分离在线书店管理系统，支持顾客端购物和管理端后台管理功能。

## 📋 项目简介

本项目是一个完整的在线书店系统，实现了从图书浏览、下单、支付到后台管理的完整业务流程。系统采用前后端分离架构，后端提供 RESTful API，前端使用 Vue 3 + Element Plus 构建现代化用户界面。

### 核心功能

- **顾客端**：图书浏览、搜索、下单、支付、订单查询、缺书登记、账户充值
- **管理端**：图书管理、库存管理、订单管理、采购管理、供应商管理、客户管理、发货管理

## 🛠️ 技术栈

### 后端
- **框架**：Spring Boot 3.5.8
- **语言**：Java 17
- **ORM**：MyBatis 3.0.5
- **数据库**：MySQL
- **认证**：JWT (jjwt 0.12.5)
- **工具**：Lombok

### 前端
- **框架**：Vue 3.2.38
- **UI 组件库**：Element Plus 2.4.4
- **HTTP 客户端**：Axios 1.6.8
- **构建工具**：Vite 3.0.9

## 📁 项目结构

```
online bookstore/
├── online_bookstore_demo/          # 后端项目
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/shixun/
│   │   │   │   ├── config/         # 配置类（CORS、过滤器）
│   │   │   │   ├── controller/     # 控制器层
│   │   │   │   ├── service/        # 业务逻辑层
│   │   │   │   ├── mapper/         # MyBatis 数据访问层
│   │   │   │   ├── pojo/           # 实体类和 DTO
│   │   │   │   ├── filter/         # JWT 认证过滤器
│   │   │   │   └── util/           # 工具类
│   │   │   └── resources/
│   │   │       └── application.yml # 配置文件
│   │   └── test/                   # 测试代码
│   └── pom.xml                     # Maven 依赖配置
│
├── vue/v1/                         # 前端项目
│   ├── src/
│   │   ├── api/                    # API 接口封装
│   │   ├── components/             # Vue 组件
│   │   ├── assets/                 # 静态资源
│   │   ├── App.vue                 # 根组件
│   │   └── main.js                 # 入口文件
│   ├── package.json                # 依赖配置
│   └── vite.config.js              # Vite 配置
│
├── database.md                     # 数据库设计文档
├── 需求文档.md                     # 项目需求文档
└── README.md                       # 项目说明文档
```

## 🚀 快速开始

### 环境要求

- JDK 17+
- Maven 3.6+
- Node.js 16+
- MySQL 5.7+ 或 8.0+

### 数据库配置

1. 创建数据库：
```sql
CREATE DATABASE online_bookstore CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

2. 执行数据库脚本（参考 `database.md` 文件）

3. 修改后端配置文件 `online_bookstore_demo/src/main/resources/application.yml`：
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/online_bookstore
    username: your_username
    password: your_password
```

### 后端启动

1. 进入后端项目目录：
```bash
cd online_bookstore_demo
```

2. 安装依赖并启动：
```bash
mvn clean install
mvn spring-boot:run
```

后端服务默认运行在 `http://localhost:8080`

### 前端启动

1. 进入前端项目目录：
```bash
cd vue/v1
```

2. 安装依赖：
```bash
npm install
```

3. 启动开发服务器：
```bash
npm run dev
```

前端服务默认运行在 `http://localhost:5173`

### 生产环境构建

**后端**：
```bash
cd online_bookstore_demo
mvn clean package
java -jar target/online_bookstore_demo-0.0.1-SNAPSHOT.jar
```

**前端**：
```bash
cd vue/v1
npm run build
```

构建产物在 `vue/v1/dist` 目录下。

## 📡 API 接口

### 认证接口

- `POST /api/auth/customer/login` - 顾客登录（支持登录即注册）
- `POST /api/auth/admin/login` - 管理员登录

### 顾客端接口

- `GET /api/customer/books` - 图书列表查询（分页、关键词、出版社筛选）
- `GET /api/customer/books/{title}` - 图书详情
- `POST /api/customer/orders` - 创建订单
- `GET /api/customer/orders` - 订单列表
- `GET /api/customer/orders/{orderId}` - 订单详情
- `POST /api/customer/orders/{orderId}/pay` - 余额支付订单
- `GET /api/customer/orders/{orderId}/deliveries` - 发货记录查询
- `POST /api/customer/shortages` - 缺书登记
- `POST /api/customer/recharge` - 账户充值

### 管理端接口

- `GET /api/admin/books` - 图书列表
- `POST /api/admin/books` - 新增图书
- `PUT /api/admin/books/{bookId}` - 更新图书
- `DELETE /api/admin/books/{bookId}` - 删除图书
- `POST /api/admin/books/{bookId}/stock` - 库存调整
- `GET /api/admin/shortages` - 缺书列表
- `POST /api/admin/purchase-orders` - 创建采购单
- `GET /api/admin/purchase-orders` - 采购单列表
- `POST /api/admin/purchase-orders/{poId}/receive` - 采购到货登记
- `GET /api/admin/suppliers` - 供应商列表
- `GET /api/admin/customers` - 客户列表
- `GET /api/admin/orders` - 订单列表
- `POST /api/admin/orders/{orderId}/deliveries` - 发货登记

详细的 API 文档请参考 `需求文档.md` 文件。

## 🔐 认证说明

系统使用 JWT (JSON Web Token) 进行身份认证：

1. 登录成功后，后端返回 JWT Token
2. 前端将 Token 存储在 `localStorage` 中
3. 后续请求在请求头中携带：`Authorization: Bearer <token>`
4. 后端通过 `JwtAuthFilter` 拦截器验证 Token 有效性

### Token 存储

- 顾客 Token：`localStorage.getItem('customerToken')`
- 管理员 Token：`localStorage.getItem('adminToken')`

## 📊 数据库设计

主要数据表：

- `CUSTOMER` - 顾客信息表
- `ADMIN_USER` - 管理员信息表
- `BOOK` - 图书信息与库存表
- `ORDER` / `ORDER_ITEM` - 订单主表和明细表
- `DELIVERY` - 发货记录表
- `SUPPLIER` / `SUPPLIER_BOOK` - 供应商信息表
- `SHORTAGE` - 缺书登记表
- `PURCHASE_ORDER` / `PURCHASE_ITEM` - 采购单表
- `CREDIT_LEVEL` - 信用等级表

详细的数据库设计请参考 `database.md` 文件。

## 🎯 核心特性

### 1. 登录即注册
顾客登录时，如果账号不存在，系统会提示是否立即注册，用户确认后自动创建账号。

### 2. 信用等级系统
系统支持 5 级信用等级，不同等级享受不同的折扣和透支权限：
- 一级：10% 折扣，不能透支
- 二级：15% 折扣，不能透支
- 三级：15% 折扣，可先发书再付款，有额度限制
- 四级：20% 折扣，可先发书再付款，有额度限制
- 五级：25% 折扣，可先发书再付款，无额度限制

### 3. 缺书登记与采购流程
- 顾客可以登记缺书记录
- 管理员根据缺书记录创建采购单
- 采购到货后自动更新库存

### 4. 统一响应格式
所有接口统一使用 `Result` 结构：
```json
{
  "code": 1,        // 1 成功，0 失败
  "msg": "success",
  "data": {}
}
```

## 🔧 配置说明

### 后端配置

主要配置项在 `application.yml`：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/online_bookstore
    username: root
    password: your_password

jwt:
  secret: your-secret-key
  expiration: 604800000  # 7天，单位毫秒
```

### 前端配置

API 基础路径在 `vue/v1/src/api/http.js` 中配置，默认使用 `/api`。

如需修改后端地址，可在 Vite 配置中添加代理：

```javascript
// vite.config.js
export default {
  server: {
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true
      }
    }
  }
}
```

## 📝 开发规范

### 代码风格

- 后端遵循 Java 命名规范
- 前端遵循 Vue 3 Composition API 规范
- 统一使用 4 空格缩进

### 提交规范

- `feat`: 新功能
- `fix`: 修复 bug
- `docs`: 文档更新
- `style`: 代码格式调整
- `refactor`: 代码重构
- `test`: 测试相关
- `chore`: 构建/工具相关

## 🤝 贡献指南

1. Fork 本仓库
2. 创建特性分支 (`git checkout -b feature/AmazingFeature`)
3. 提交更改 (`git commit -m 'Add some AmazingFeature'`)
4. 推送到分支 (`git push origin feature/AmazingFeature`)
5. 开启 Pull Request

## 📄 许可证

本项目采用 MIT 许可证。

## 👥 作者

- 项目维护者：[Your Name]

## 🙏 致谢

感谢所有为本项目做出贡献的开发者！

---

**注意**：本项目为学习型项目，生产环境使用请根据实际需求进行安全加固和性能优化。

