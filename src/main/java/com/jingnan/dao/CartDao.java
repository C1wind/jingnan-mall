package com.jingnan.dao;

import com.jingnan.common.ProductStatus;
import com.jingnan.domain.CartItem;
import com.jingnan.domain.Product;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

/**
 * 购物车表访问对象。购物车与用户绑定，登录后持久化在 MySQL 中。
 */
@Repository
public class CartDao {

    private static final RowMapper<CartItem> MAPPER = (rs, rowNum) -> {
        Product p = new Product();
        // 这里 SELECT 的第一个 id 列来自 products 表
        p.setId(rs.getLong("id"));
        p.setCategoryId(rs.getLong("category_id"));
        p.setCategoryName(rs.getString("category_name"));
        p.setName(rs.getString("name"));
        p.setSubtitle(rs.getString("subtitle"));
        p.setPrice(rs.getBigDecimal("price"));
        p.setOriginalPrice(rs.getBigDecimal("original_price"));
        p.setStock(rs.getInt("stock"));
        p.setSales(rs.getInt("sales"));
        p.setImageUrl(rs.getString("image_url"));
        p.setBadge(rs.getString("badge"));
        p.setStatus(ProductStatus.valueOf(rs.getString("status")));

        CartItem item = new CartItem();
        item.setId(rs.getLong("cart_id"));
        item.setUserId(rs.getLong("cart_user_id"));
        item.setProductId(rs.getLong("cart_product_id"));
        item.setQuantity(rs.getInt("cart_quantity"));
        Timestamp ts = rs.getTimestamp("cart_created_at");
        item.setCreatedAt(ts == null ? null : ts.toLocalDateTime());
        item.setProduct(p);
        return item;
    };

    private static final String BASE_SELECT =
            "SELECT p.*, c.name AS category_name, ci.id AS cart_id, ci.user_id AS cart_user_id, "
                    + "ci.product_id AS cart_product_id, ci.quantity AS cart_quantity, ci.created_at AS cart_created_at "
                    + "FROM cart_items ci JOIN products p ON p.id = ci.product_id "
                    + "JOIN categories c ON c.id = p.category_id ";

    private final JdbcTemplate jdbc;

    public CartDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<CartItem> findByUser(long userId) {
        return jdbc.query(BASE_SELECT + "WHERE ci.user_id = ? ORDER BY ci.id DESC", MAPPER, userId);
    }

    public Optional<CartItem> findItem(long userId, long productId) {
        return jdbc.query(BASE_SELECT + "WHERE ci.user_id = ? AND ci.product_id = ?", MAPPER, userId, productId)
                .stream().findFirst();
    }

    /** 已存在则累加数量，否则新增 */
    public void addItem(long userId, long productId, int quantity) {
        jdbc.update("INSERT INTO cart_items (user_id, product_id, quantity) VALUES (?, ?, ?) "
                        + "ON DUPLICATE KEY UPDATE quantity = quantity + ?",
                userId, productId, quantity, quantity);
    }

    public int updateQuantity(long userId, long productId, int quantity) {
        return jdbc.update("UPDATE cart_items SET quantity = ? WHERE user_id = ? AND product_id = ?",
                quantity, userId, productId);
    }

    public int remove(long userId, long productId) {
        return jdbc.update("DELETE FROM cart_items WHERE user_id = ? AND product_id = ?", userId, productId);
    }

    public void clear(long userId) {
        jdbc.update("DELETE FROM cart_items WHERE user_id = ?", userId);
    }

    /** 导航栏购物车角标：商品件数合计 */
    public int countQuantity(long userId) {
        Integer n = jdbc.queryForObject("SELECT COALESCE(SUM(quantity), 0) FROM cart_items WHERE user_id = ?",
                Integer.class, userId);
        return n == null ? 0 : n;
    }

    /** 商品下架或删除时，同步清理所有用户购物车中的该商品 */
    public void deleteByProduct(long productId) {
        jdbc.update("DELETE FROM cart_items WHERE product_id = ?", productId);
    }
}


