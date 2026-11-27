-- ============================================================
--  京南百货 数据库结构（MySQL 8.0）
--  应用启动时由 Spring Boot 自动执行，可重复执行（IF NOT EXISTS）
-- ============================================================

CREATE TABLE IF NOT EXISTS users (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    username    VARCHAR(32)  NOT NULL COMMENT '登录名',
    password    VARCHAR(100) NOT NULL COMMENT 'BCrypt 加密后的密码',
    nickname    VARCHAR(32)  NOT NULL COMMENT '昵称',
    email       VARCHAR(120) NOT NULL COMMENT '邮箱',
    phone       VARCHAR(20)  DEFAULT NULL COMMENT '手机号',
    role        VARCHAR(16)  NOT NULL DEFAULT 'CUSTOMER' COMMENT '角色',
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_users_username (username)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT '用户表';

CREATE TABLE IF NOT EXISTS categories (
    id          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '分类ID',
    name        VARCHAR(32) NOT NULL COMMENT '分类名称',
    slug        VARCHAR(32) NOT NULL COMMENT '分类标识',
    sort_order  INT         NOT NULL DEFAULT 0 COMMENT '排序值',
    PRIMARY KEY (id),
    UNIQUE KEY uk_categories_slug (slug)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT '商品分类表';

CREATE TABLE IF NOT EXISTS products (
    id             BIGINT        NOT NULL AUTO_INCREMENT COMMENT '商品ID',
    category_id    BIGINT        NOT NULL COMMENT '所属分类',
    name           VARCHAR(80)   NOT NULL COMMENT '商品名称',
    subtitle       VARCHAR(120)  DEFAULT NULL COMMENT '副标题',
    description    TEXT          COMMENT '商品描述',
    price          DECIMAL(10,2) NOT NULL COMMENT '售价',
    original_price DECIMAL(10,2) DEFAULT NULL COMMENT '划线价',
    stock          INT           NOT NULL DEFAULT 0 COMMENT '库存',
    sales          INT           NOT NULL DEFAULT 0 COMMENT '累计销量',
    image_url      VARCHAR(500)  DEFAULT NULL COMMENT '商品图片地址',
    badge          VARCHAR(20)   DEFAULT NULL COMMENT '角标',
    status         VARCHAR(16)   NOT NULL DEFAULT 'ON_SALE' COMMENT '状态：ON_SALE/OFF_SHELF',
    created_at     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    KEY idx_products_category (category_id),
    KEY idx_products_status (status),
    CONSTRAINT fk_products_category FOREIGN KEY (category_id) REFERENCES categories (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT '商品表';

CREATE TABLE IF NOT EXISTS cart_items (
    id          BIGINT   NOT NULL AUTO_INCREMENT COMMENT '购物车条目ID',
    user_id     BIGINT   NOT NULL COMMENT '用户ID',
    product_id  BIGINT   NOT NULL COMMENT '商品ID',
    quantity    INT      NOT NULL DEFAULT 1 COMMENT '数量',
    created_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '加入时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_cart_user_product (user_id, product_id),
    CONSTRAINT fk_cart_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT fk_cart_product FOREIGN KEY (product_id) REFERENCES products (id) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT '购物车表';

