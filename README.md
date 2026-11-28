# 京南百货

京南百货是一个基于 B/S 架构的在线购物网站，本人 Java Web 课程实验项目。
目前完成顾客注册、登录、注销，商品列表、分类筛选、关键词搜索与商品详情，
购物车、结算、下单、库存扣减与待付款订单取消，以及模拟支付、付款成功邮件
和顾客订单中心（订单列表、状态筛选、订单详情与邮件预览）。

## 运行环境

- JDK 21
- Maven 3.9+
- MySQL 8.0

## 初始化数据库

```sql
CREATE DATABASE IF NOT EXISTS jingnan_mall
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER IF NOT EXISTS 'mall'@'%' IDENTIFIED BY 'mall123';
GRANT ALL PRIVILEGES ON jingnan_mall.* TO 'mall'@'%';
FLUSH PRIVILEGES;
```

数据库连接默认读取 `127.0.0.1:3307` 的 `jingnan_mall`，可通过环境变量
`DB_HOST`、`DB_PORT`、`DB_NAME`、`DB_USER`、`DB_PASSWORD` 覆盖。

## 启动

```bash
mvn spring-boot:run
```

首次启动会自动创建数据表并写入演示商品数据，浏览器访问
`http://localhost:8080`。

## 测试账号

| 角色 | 登录名 | 密码 |
| --- | --- | --- |
| 顾客 | demo | 123456 |

## 页面

- `/`：首页，展示分类、上新与推荐商品
- `/products`：商品目录，支持关键词、分类、排序与分页
- `/products/{id}`：商品详情与同类推荐
- `/cart`：购物车，支持数量修改与删除
- `/checkout`：填写收货信息并提交订单，随后进入收银台
- `/orders/{id}/pay`：收银台，模拟支付
- `/orders`：我的订单，支持状态筛选与分页
- `/orders/{id}`：订单详情，支持付款、取消与通知邮件查看
- `/emails/{id}`：通知邮件预览
- `/login`、`/register`：顾客登录与注册

## 邮件通知

付款成功后会生成 HTML 格式的付款确认邮件。默认 `app.mail-enabled=false`，
不连接真实 SMTP 服务器，邮件正文完整保存到 `email_logs` 表，可在订单详情中
点击「预览」查看，便于本地演示与验收。

如需真实投递，配置环境变量 `MAIL_ENABLED=true`、`MAIL_HOST`、`MAIL_PORT`、
`MAIL_USERNAME`、`MAIL_PASSWORD` 和 `MAIL_FROM` 后重启应用即可。

## 目录结构

```
src/main/java/com/jingnan/
├── JingnanMallApplication.java
├── common/                 订单状态、商品状态、日期格式化与业务异常
├── config/                 加密配置、拦截器注册、演示数据
├── domain/                 用户、分类、商品、购物车、订单与邮件实体
├── dao/                    用户、分类、商品、购物车、订单与邮件数据访问
├── service/                注册登录、购物车、订单与邮件业务
└── web/                    页面控制器、拦截器与表单

src/main/resources/
├── application.yml
├── db/schema.sql            建表 SQL
├── templates/               首页、商品、购物车、结算、订单与登录注册模板
└── static/                  样式、脚本与商品图片
```

商品名称、文案与图片均为教学演示数据。
