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
    UNIQUE KEY uk_users_username (username),
    UNIQUE KEY uk_users_email (email)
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

CREATE TABLE IF NOT EXISTS orders (
    id                BIGINT        NOT NULL AUTO_INCREMENT COMMENT '订单ID',
    order_no          VARCHAR(32)   NOT NULL COMMENT '订单号',
    user_id           BIGINT        NOT NULL COMMENT '下单用户',
    status            VARCHAR(24)   NOT NULL COMMENT '订单状态',
    total_amount      DECIMAL(10,2) NOT NULL COMMENT '订单总额',
    receiver_name     VARCHAR(32)   NOT NULL COMMENT '收货人',
    receiver_phone    VARCHAR(20)   NOT NULL COMMENT '联系电话',
    receiver_address  VARCHAR(200)  NOT NULL COMMENT '收货地址',
    remark            VARCHAR(200)  DEFAULT NULL COMMENT '订单备注',
    created_at        DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '下单时间',
    paid_at           DATETIME      DEFAULT NULL COMMENT '付款时间',
    shipped_at        DATETIME      DEFAULT NULL COMMENT '发货时间',
    completed_at      DATETIME      DEFAULT NULL COMMENT '完成时间',
    tracking_no       VARCHAR(64)   DEFAULT NULL COMMENT '快递单号',
    cancelled_at      DATETIME      DEFAULT NULL COMMENT '取消时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_orders_no (order_no),
    KEY idx_orders_user (user_id, created_at),
    KEY idx_orders_status (status),
    CONSTRAINT fk_orders_user FOREIGN KEY (user_id) REFERENCES users (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT '订单表';

CREATE TABLE IF NOT EXISTS order_items (
    id             BIGINT        NOT NULL AUTO_INCREMENT COMMENT '订单明细ID',
    order_id       BIGINT        NOT NULL COMMENT '订单ID',
    product_id     BIGINT        DEFAULT NULL COMMENT '商品ID（商品删除后保留快照）',
    product_name   VARCHAR(80)   NOT NULL COMMENT '下单时的商品名快照',
    product_image  VARCHAR(500)  DEFAULT NULL COMMENT '下单时的商品图快照',
    price          DECIMAL(10,2) NOT NULL COMMENT '下单时的单价',
    quantity       INT           NOT NULL COMMENT '购买数量',
    subtotal       DECIMAL(10,2) NOT NULL COMMENT '小计',
    PRIMARY KEY (id),
    KEY idx_order_items_order (order_id),
    CONSTRAINT fk_order_items_order FOREIGN KEY (order_id) REFERENCES orders (id) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT '订单明细表';

CREATE TABLE IF NOT EXISTS email_logs (
    id             BIGINT       NOT NULL AUTO_INCREMENT COMMENT '邮件ID',
    order_id       BIGINT       NOT NULL COMMENT '关联订单',
    type           VARCHAR(24)  NOT NULL COMMENT '邮件类型',
    to_email       VARCHAR(120) NOT NULL COMMENT '收件邮箱',
    subject        VARCHAR(200) NOT NULL COMMENT '邮件主题',
    content        TEXT         NOT NULL COMMENT '邮件正文（HTML）',
    success        TINYINT(1)   NOT NULL DEFAULT 0 COMMENT '是否投递成功',
    error_message  VARCHAR(255) DEFAULT NULL COMMENT '失败或演示模式说明',
    created_at     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '生成时间',
    PRIMARY KEY (id),
    KEY idx_email_logs_order (order_id, created_at),
    CONSTRAINT fk_email_logs_order FOREIGN KEY (order_id) REFERENCES orders (id) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT '邮件发送记录表';

CREATE TABLE IF NOT EXISTS customer_logs (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '日志ID',
    user_id     BIGINT       NOT NULL COMMENT '顾客ID',
    type        VARCHAR(16)  NOT NULL COMMENT '类型：BROWSE 浏览 / PURCHASE 购买',
    product_id  BIGINT       DEFAULT NULL COMMENT '相关商品（浏览记录）',
    order_id    BIGINT       DEFAULT NULL COMMENT '相关订单（购买记录）',
    detail      VARCHAR(200) DEFAULT NULL COMMENT '补充说明',
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发生时间',
    PRIMARY KEY (id),
    KEY idx_customer_logs_user (user_id, created_at),
    CONSTRAINT fk_customer_logs_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT '客户浏览与购买日志表';


