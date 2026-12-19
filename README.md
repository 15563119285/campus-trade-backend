# 校园二手交易后端 MVP

基于 **Spring Boot 3 + MyBatis-Plus + MySQL + Redis + JWT** 的校园交易系统，包含可直接演示的简易前端页面。

## 已实现模块

- 用户注册、登录、JWT 鉴权、BCrypt 密码加密
- Redis 验证码、分类热点数据缓存
- 全局异常处理、统一返回结构、拦截器登录校验
- 分类列表、商品发布/编辑/上下架、关键词与分类搜索、分页查询
- 商品图片本地上传、静态资源访问
- 下单、取消、确认完成、买卖双方订单列表
- 个人资料修改、密码修改
- Swagger/OpenAPI 接口文档
- 原生 HTML/JS 演示页：`http://localhost:8080/`

## 默认账号

初始化 SQL 自带演示账号：

```text
用户名：demo
密码：123456
```

注册接口需要先调用验证码接口；学习环境会直接返回验证码，生产环境应改为图片验证码且不返回明文。

## 方式一：Docker Compose 一键启动

需要安装 Docker Desktop。

```bash
docker compose up --build
```

启动后访问：

- 演示页面：http://localhost:8080/
- 接口文档：http://localhost:8080/swagger-ui.html

MySQL 首次启动会自动执行 `src/main/resources/db` 下的建表和初始化数据脚本。

## 方式二：本机运行

### 1. 准备 MySQL 和 Redis

本机启动 MySQL 8 和 Redis 7，然后执行：

```text
src/main/resources/db/schema.sql
src/main/resources/db/data.sql
```

### 2. 修改连接配置

默认配置位于 `src/main/resources/application.yml`：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/campus_market?...
    username: root
    password: root
  data:
    redis:
      host: localhost
      port: 6379
```

也可以通过环境变量覆盖：`MYSQL_HOST`、`MYSQL_PORT`、`MYSQL_USER`、`MYSQL_PASSWORD`、`REDIS_HOST`、`REDIS_PORT`、`JWT_SECRET`。

### 3. 启动

要求 JDK 17 或以上：

```bash
mvn spring-boot:run
```

如果没有全局 Maven，可使用 IDEA 打开本目录并运行 `CampusTradeApplication`。

## 核心接口

| 方法 | 路径 | 说明 | 是否登录 |
|---|---|---|---|
| GET | `/api/auth/captcha` | 获取验证码 | 否 |
| POST | `/api/auth/register` | 注册 | 否 |
| POST | `/api/auth/login` | 登录 | 否 |
| GET | `/api/categories` | 分类列表 | 否 |
| GET | `/api/products` | 商品分页搜索 | 否 |
| GET | `/api/products/{id}` | 商品详情 | 否 |
| POST | `/api/products` | 发布商品 | 是 |
| PUT | `/api/products/{id}` | 编辑商品 | 是 |
| PUT | `/api/products/{id}/status?status=0` | 下架/上架 | 是 |
| GET | `/api/products/mine` | 我发布的商品 | 是 |
| POST | `/api/orders` | 创建订单 | 是 |
| GET | `/api/orders?role=buyer` | 买入订单 | 是 |
| GET | `/api/orders?role=seller` | 卖出订单 | 是 |
| PUT | `/api/orders/{id}/complete` | 确认完成 | 是 |
| PUT | `/api/orders/{id}/cancel` | 取消订单 | 是 |
| POST | `/api/files/upload` | 上传图片 | 是 |
| GET/PUT | `/api/users/me` | 查询/修改资料 | 是 |
| PUT | `/api/users/password` | 修改密码 | 是 |

登录后请求头携带：

```http
Authorization: Bearer <登录返回的 token>
```

## 关键设计

- 统一响应：`{ code, message, data }`。
- 登录上下文：JWT 拦截器解析用户并写入 `ThreadLocal`，请求结束清理。
- 下单并发控制：通过条件更新 `product.status = 1 -> 2` 防止同一商品被重复下单。
- 取消订单：订单取消后在同一事务中恢复商品在售状态。
- 缓存降级：Redis 不可用时分类查询会降级到数据库，避免缓存故障直接阻断主流程。
- 图片访问：上传文件保存在 `uploads/`，通过 `/uploads/**` 映射访问。

## 后续可扩展

当前选择“校园二手交易”作为主线。若简历标题改为“外卖点餐系统”，可复用用户、JWT、图片上传、统一异常和商品模型，再补充：

1. 商家表、菜品分类、菜品规格；
2. 购物车与购物车明细；
3. 收货地址、配送状态、骑手状态；
4. 商家接单、出餐、配送、完成等订单状态机；
5. 销量榜、店铺评分和优惠券。
