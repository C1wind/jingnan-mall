# 京南百货

京南百货是一个基于 B/S 架构的在线购物网站，本人 Java Web 课程实验项目。
目前完成工程骨架、数据库结构与演示数据初始化。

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

首次启动会自动创建用户、分类、商品三张表，并写入演示数据。

## 目录结构

```
src/main/java/com/jingnan/
├── JingnanMallApplication.java
├── common/                 状态枚举与业务异常
├── config/                 加密配置、演示数据
├── domain/                 用户、分类、商品实体
└── dao/                    用户、分类、商品数据访问

src/main/resources/
├── application.yml
└── db/schema.sql            建表 SQL
```

商品名称、文案与图片均为教学演示数据。
