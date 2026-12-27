# 京南百货

京南百货是一个基于 B/S 架构的在线购物网站，前台面向顾客，提供商品浏览、搜索、购物车、下单、模拟支付、邮件通知与订单跟踪；后台面向管理员，提供商品管理、订单处理、客户管理、经营概览与销售统计报表。

> 课程：网络应用架构设计与开发
> 学号：202230440186　姓名：陈峰

## 技术栈

| 层次 | 技术 |
| --- | --- |
| 运行环境 | JDK 21、Maven 3.9 |
| 后端框架 | Spring Boot 3.3.5（Spring MVC + Thymeleaf + JdbcTemplate） |
| 数据库 | MySQL 8.0（utf8mb4），HikariCP 连接池 |
| 密码安全 | BCrypt（spring-security-crypto） |
| 邮件通知 | spring-boot-starter-mail（SMTP；未配置时邮件存档，可在站内预览） |
| 前端 | Thymeleaf 服务端渲染、原生 CSS（响应式）、少量原生 JavaScript |
| 部署 | Docker / Docker Compose（也可直接使用云服务器运行） |

## 功能清单

### 顾客端

- 注册：登录名、昵称、邮箱、手机号校验，密码 BCrypt 加密存储
- 登录 / 注销：Session 会话，登录后可继续购物与查看订单
- 商品浏览：首页推荐、分类导航、商品详情、同类推荐
- 商品查询：关键词搜索（名称 / 副标题 / 描述）、分类筛选、四种排序、分页
- 购物车：加入、修改数量、删除、金额合计、库存校验
- 购买流程：购物车 → 填写收货信息 → 生成订单 → 模拟支付（支付宝 / 微信 / 银行卡）→ 付款确认邮件
- 订单中心：状态筛选、历史订单、订单详情、取消未付款订单、确认收货
- 邮件预览：付款通知、发货通知均在站内可查看（未配置 SMTP 时也可演示）

### 管理端（`/admin`，需管理员角色）

- 经营概览：销售额、订单数、客单价、待发货、库存预警、近 14 天趋势与最近订单
- 商品目录：新增、编辑、上下架、删除、搜索、库存与销量查看
- 订单管理：按状态 / 订单号 / 收货人 / 手机号查询，订单详情，发货（自动生成发货邮件），取消未付款订单
- 客户管理：注册客户列表（搜索、分页、订单数、累计消费、最近活跃），客户详情与最近订单
- 客户日志：按类型查看顾客的浏览记录与购买记录（时间、行为说明、关联商品 / 订单、金额）
- 销售报表：累计销售额、客单价、日销售额趋势、订单状态分布、商品销量 Top 5、分类销售构成

### 订单状态

```
待付款 PENDING_PAYMENT ──付款──▶ 待发货 PAID ──发货──▶ 已发货 SHIPPED ──确认收货──▶ 已完成 COMPLETED
      └──取消──▶ 已取消 CANCELLED（回补库存）
```

## 本地运行

### 1. 初始化数据库

```sql
CREATE DATABASE IF NOT EXISTS jingnan_mall
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER IF NOT EXISTS 'jingnan'@'%' IDENTIFIED BY 'jingnan123';
GRANT ALL PRIVILEGES ON jingnan_mall.* TO 'jingnan'@'%';
FLUSH PRIVILEGES;
```

数据库连接默认读取 `127.0.0.1:3306` 的 `jingnan_mall`，可通过环境变量
`DB_HOST`、`DB_PORT`、`DB_NAME`、`DB_USER`、`DB_PASSWORD` 覆盖。

### 2. 启动应用

```bash
mvn spring-boot:run
```

首次启动会自动执行 `src/main/resources/db/schema.sql` 建表，并写入演示数据
（17 件商品、9 笔历史订单、客户浏览 / 购买日志与测试账号），重复启动不会重复插入。
浏览器访问 `http://localhost:8080`。

### 3. 测试账号

| 角色 | 登录名 | 密码 |
| --- | --- | --- |
| 顾客 | demo | 123456 |
| 管理员 | admin | admin123 |

管理员与顾客共用 `/login` 登录：管理员登录后自动进入后台，顾客进入前台首页。

## 邮件通知

付款成功与订单发货后会分别生成 HTML 格式的通知邮件。默认 `app.mail-enabled=false`，
不连接真实 SMTP 服务器，邮件正文完整保存到 `email_logs` 表，可在顾客订单详情
或后台订单详情中点击「预览」查看，便于本地演示与验收。

如需真实投递，配置以下环境变量后重启应用：

```bash
MAIL_ENABLED=true
MAIL_HOST=smtp.example.com
MAIL_PORT=465
MAIL_USERNAME=no-reply@example.com
MAIL_PASSWORD=********
MAIL_AUTH=true
MAIL_SSL=true
MAIL_FROM=no-reply@example.com
```

使用 587 端口时改为 `MAIL_SSL=false`、`MAIL_STARTTLS=true`。

## Docker 部署

项目根目录提供 `Dockerfile` 与 `docker-compose.yml`，包含应用与 MySQL：

```bash
docker compose up --build -d
docker compose logs -f app
```

启动后访问 `http://服务器地址:8080`，数据保存在 `mysql-data` 卷中。
可通过环境变量覆盖数据库密码、邮件参数等，例如：

```bash
MYSQL_ROOT_PASSWORD=your-root-password MYSQL_PASSWORD=your-app-password docker compose up --build -d
```

停止服务：

```bash
docker compose down
```

也可以只构建应用镜像，连接已有的 MySQL：

```bash
docker build -t jingnan-mall .
docker run -d -p 8080:8080 \
  -e DB_HOST=your-mysql-host -e DB_PORT=3306 \
  -e DB_NAME=jingnan_mall -e DB_USER=jingnan -e DB_PASSWORD=jingnan123 \
  jingnan-mall
```

部署到云服务器时，需要放行 8080 端口，并按实际数据库地址配置环境变量。

## 页面路由

- `/`：首页，展示分类、上新与推荐商品
- `/products`：商品目录，支持关键词、分类、排序与分页
- `/products/{id}`：商品详情与同类推荐
- `/cart`：购物车，支持数量修改与删除
- `/checkout`：填写收货信息并提交订单，随后进入收银台
- `/orders/{id}/pay`：收银台，模拟支付
- `/orders`：我的订单，支持状态筛选与分页
- `/orders/{id}`：订单详情，支持付款、取消、确认收货与通知邮件查看
- `/emails/{id}`：通知邮件预览
- `/login`、`/register`：顾客登录与注册
- `/admin`：后台经营概览
- `/admin/products`：后台商品目录
- `/admin/products/new`：后台新增商品
- `/admin/products/{id}/edit`：后台编辑商品、上下架
- `/admin/orders`：后台订单管理
- `/admin/orders/{id}`：后台订单详情与发货
- `/admin/customers`：后台客户管理
- `/admin/customers/{id}`：后台客户详情与浏览 / 购买日志
- `/admin/reports`：后台销售报表

## 目录结构

```
src/main/java/com/jingnan/
├── JingnanMallApplication.java
├── common/                 订单状态、商品状态、日期格式化与业务异常
├── config/                 加密配置、拦截器注册、演示数据
├── domain/                 用户、分类、商品、购物车、订单、邮件、客户日志与统计实体
├── dao/                    用户、分类、商品、购物车、订单、邮件与客户日志数据访问
├── service/                注册登录、购物车、订单、邮件与销售统计业务
└── web/                    前台页面、后台管理、拦截器与表单

src/main/resources/
├── application.yml
├── db/schema.sql            建表 SQL
├── templates/               前台页面、后台管理与登录注册模板
└── static/                  样式、脚本与商品图片
```

## 数据库表

`users`、`categories`、`products`、`cart_items`、`orders`、`order_items`、`email_logs`、`customer_logs`。

商品名称、文案与图片均为教学演示数据。
