package com.jingnan.dao;

import com.jingnan.common.ProductStatus;
import com.jingnan.domain.Product;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * 商品表访问对象：支持关键词查询、分类筛选、排序与分页。
 */
@Repository
public class ProductDao {

    private static final RowMapper<Product> MAPPER = (rs, rowNum) -> {
        Product p = new Product();
        p.setId(rs.getLong("id"));
        p.setCategoryId(rs.getLong("category_id"));
        p.setCategoryName(rs.getString("category_name"));
        p.setName(rs.getString("name"));
        p.setSubtitle(rs.getString("subtitle"));
        p.setDescription(rs.getString("description"));
        p.setPrice(rs.getBigDecimal("price"));
        p.setOriginalPrice(rs.getBigDecimal("original_price"));
        p.setStock(rs.getInt("stock"));
        p.setSales(rs.getInt("sales"));
        p.setImageUrl(rs.getString("image_url"));
        p.setBadge(rs.getString("badge"));
        p.setStatus(ProductStatus.valueOf(rs.getString("status")));
        Timestamp created = rs.getTimestamp("created_at");
        p.setCreatedAt(created == null ? null : created.toLocalDateTime());
        Timestamp updated = rs.getTimestamp("updated_at");
        p.setUpdatedAt(updated == null ? null : updated.toLocalDateTime());
        return p;
    };

    private final JdbcTemplate jdbc;

    public ProductDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /**
     * 商品检索。keyword 为空时不参与过滤；sort 支持 default/price_asc/price_desc/sales。
     */
    public List<Product> search(String keyword, Long categoryId, String sort, int offset, int limit) {
        List<Object> args = new ArrayList<>();
        String sql = buildSearchSql(keyword, categoryId, sort, args, false) + " LIMIT ? OFFSET ?";
        args.add(limit);
        args.add(offset);
        return jdbc.query(sql, MAPPER, args.toArray());
    }

    public int countSearch(String keyword, Long categoryId) {
        List<Object> args = new ArrayList<>();
        String sql = buildSearchSql(keyword, categoryId, null, args, true);
        Integer n = jdbc.queryForObject(sql, Integer.class, args.toArray());
        return n == null ? 0 : n;
    }

    private String buildSearchSql(String keyword, Long categoryId, String sort, List<Object> args, boolean counting) {
        StringBuilder sql = new StringBuilder(counting
                ? "SELECT COUNT(*) FROM products p JOIN categories c ON c.id = p.category_id WHERE p.status = 'ON_SALE'"
                : "SELECT p.*, c.name AS category_name FROM products p JOIN categories c ON c.id = p.category_id WHERE p.status = 'ON_SALE'");
        if (keyword != null && !keyword.isBlank()) {
            sql.append(" AND (p.name LIKE ? OR p.subtitle LIKE ? OR p.description LIKE ?)");
            String like = "%" + keyword.trim() + "%";
            args.add(like);
            args.add(like);
            args.add(like);
        }
        if (categoryId != null) {
            sql.append(" AND p.category_id = ?");
            args.add(categoryId);
        }
        if (!counting) {
            if ("price_asc".equals(sort)) {
                sql.append(" ORDER BY p.price ASC");
            } else if ("price_desc".equals(sort)) {
                sql.append(" ORDER BY p.price DESC");
            } else if ("sales".equals(sort)) {
                sql.append(" ORDER BY p.sales DESC, p.id DESC");
            } else {
                sql.append(" ORDER BY p.id DESC");
            }
        }
        return sql.toString();
    }

    public Optional<Product> findById(long id) {
        List<Product> list = jdbc.query(
                "SELECT p.*, c.name AS category_name FROM products p JOIN categories c ON c.id = p.category_id WHERE p.id = ?",
                MAPPER, id);
        return list.stream().findFirst();
    }

    /** 首页推荐：取最新上架的若干件商品 */
    public List<Product> findLatest(int limit) {
        return jdbc.query("SELECT p.*, c.name AS category_name FROM products p JOIN categories c ON c.id = p.category_id "
                + "WHERE p.status = 'ON_SALE' ORDER BY p.id DESC LIMIT ?", MAPPER, limit);
    }

    /** 后台商品列表（包含下架商品），可按关键词过滤 */
    public List<Product> findAllForAdmin(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return jdbc.query("SELECT p.*, c.name AS category_name FROM products p "
                    + "JOIN categories c ON c.id = p.category_id ORDER BY p.id DESC", MAPPER);
        }
        String like = "%" + keyword.trim() + "%";
        return jdbc.query("SELECT p.*, c.name AS category_name FROM products p "
                + "JOIN categories c ON c.id = p.category_id "
                + "WHERE p.name LIKE ? OR p.subtitle LIKE ? ORDER BY p.id DESC", MAPPER, like, like);
    }

    public long insert(Product p) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbc.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(
                    "INSERT INTO products (category_id, name, subtitle, description, price, original_price, stock, sales, image_url, badge, status) "
                            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, p.getCategoryId());
            ps.setString(2, p.getName());
            ps.setString(3, p.getSubtitle());
            ps.setString(4, p.getDescription());
            ps.setBigDecimal(5, p.getPrice());
            ps.setBigDecimal(6, p.getOriginalPrice());
            ps.setInt(7, p.getStock());
            ps.setInt(8, p.getSales());
            ps.setString(9, p.getImageUrl());
            ps.setString(10, p.getBadge());
            ps.setString(11, p.getStatus().name());
            return ps;
        }, keyHolder);
        return keyHolder.getKey().longValue();
    }

    public int update(Product p) {
        return jdbc.update("UPDATE products SET category_id = ?, name = ?, subtitle = ?, description = ?, price = ?, "
                        + "original_price = ?, stock = ?, image_url = ?, badge = ?, status = ? WHERE id = ?",
                p.getCategoryId(), p.getName(), p.getSubtitle(), p.getDescription(), p.getPrice(),
                p.getOriginalPrice(), p.getStock(), p.getImageUrl(), p.getBadge(), p.getStatus().name(), p.getId());
    }

    public int delete(long id) {
        return jdbc.update("DELETE FROM products WHERE id = ?", id);
    }

    public long countOnSale() {
        Long n = jdbc.queryForObject("SELECT COUNT(*) FROM products WHERE status = 'ON_SALE'", Long.class);
        return n == null ? 0 : n;
    }

    /** 库存预警：在售且库存不高于 threshold 的商品数量 */
    public long countLowStock(int threshold) {
        Long n = jdbc.queryForObject("SELECT COUNT(*) FROM products WHERE status = 'ON_SALE' AND stock <= ?",
                Long.class, threshold);
        return n == null ? 0 : n;
    }

    /** 首页分类卡片：统计每个分类下的在售商品数 */
    public java.util.Map<Long, Integer> countByCategory() {
        java.util.Map<Long, Integer> map = new java.util.HashMap<>();
        jdbc.query("SELECT category_id, COUNT(*) AS cnt FROM products WHERE status = 'ON_SALE' GROUP BY category_id",
                rs -> {
                    map.put(rs.getLong("category_id"), rs.getInt("cnt"));
                });
        return map;
    }

    /** 商品详情页的同类推荐 */
    public List<Product> findRelated(long categoryId, long excludeId, int limit) {
        return jdbc.query("SELECT p.*, c.name AS category_name FROM products p JOIN categories c ON c.id = p.category_id "
                + "WHERE p.status = 'ON_SALE' AND p.category_id = ? AND p.id <> ? ORDER BY p.sales DESC LIMIT ?",
                MAPPER, categoryId, excludeId, limit);
    }

    /**
     * 下单扣减库存：WHERE 中带 stock >= ?，由数据库保证原子性，防止超卖。
     */
    public int decreaseStock(long productId, int quantity) {
        return jdbc.update("UPDATE products SET stock = stock - ?, sales = sales + ? WHERE id = ? AND stock >= ?",
                quantity, quantity, productId, quantity);
    }

    /** 取消订单时回补库存与销量 */
    public int increaseStock(long productId, int quantity) {
        return jdbc.update("UPDATE products SET stock = stock + ?, sales = GREATEST(sales - ?, 0) WHERE id = ?",
                quantity, quantity, productId);
    }

    /** 后台首页库存预警列表 */
    public List<Product> findLowStock(int threshold, int limit) {
        return jdbc.query("SELECT p.*, c.name AS category_name FROM products p JOIN categories c ON c.id = p.category_id "
                + "WHERE p.status = 'ON_SALE' AND p.stock <= ? ORDER BY p.stock ASC LIMIT ?",
                MAPPER, threshold, limit);
    }

}

