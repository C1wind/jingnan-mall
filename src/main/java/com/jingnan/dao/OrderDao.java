package com.jingnan.dao;

import com.jingnan.common.OrderStatus;
import com.jingnan.domain.CategorySales;
import com.jingnan.domain.DailySales;
import com.jingnan.domain.Order;
import com.jingnan.domain.OrderItem;
import com.jingnan.domain.ProductSales;
import com.jingnan.domain.StatusStat;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * 订单表访问对象：下单、状态流转、后台检索与销售统计。
 */
@Repository
public class OrderDao {

    private static final String REVENUE_STATUS = "('PAID','SHIPPED','COMPLETED')";

    private static final RowMapper<Order> MAPPER = (rs, rowNum) -> {
        Order o = new Order();
        o.setId(rs.getLong("id"));
        o.setOrderNo(rs.getString("order_no"));
        o.setUserId(rs.getLong("user_id"));
        o.setUserNickname(rs.getString("user_nickname"));
        o.setStatus(OrderStatus.valueOf(rs.getString("status")));
        o.setTotalAmount(rs.getBigDecimal("total_amount"));
        o.setReceiverName(rs.getString("receiver_name"));
        o.setReceiverPhone(rs.getString("receiver_phone"));
        o.setReceiverAddress(rs.getString("receiver_address"));
        o.setRemark(rs.getString("remark"));
        o.setTrackingNo(rs.getString("tracking_no"));
        o.setCreatedAt(toLocal(rs.getTimestamp("created_at")));
        o.setPaidAt(toLocal(rs.getTimestamp("paid_at")));
        o.setShippedAt(toLocal(rs.getTimestamp("shipped_at")));
        o.setCompletedAt(toLocal(rs.getTimestamp("completed_at")));
        o.setCancelledAt(toLocal(rs.getTimestamp("cancelled_at")));
        return o;
    };

    private static final RowMapper<OrderItem> ITEM_MAPPER = (rs, rowNum) -> {
        OrderItem it = new OrderItem();
        it.setId(rs.getLong("id"));
        it.setOrderId(rs.getLong("order_id"));
        long productId = rs.getLong("product_id");
        it.setProductId(rs.wasNull() ? null : productId);
        it.setProductName(rs.getString("product_name"));
        it.setProductImage(rs.getString("product_image"));
        it.setPrice(rs.getBigDecimal("price"));
        it.setQuantity(rs.getInt("quantity"));
        it.setSubtotal(rs.getBigDecimal("subtotal"));
        return it;
    };

    private final JdbcTemplate jdbc;

    public OrderDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static LocalDateTime toLocal(Timestamp ts) {
        return ts == null ? null : ts.toLocalDateTime();
    }

    public long insert(Order o) {
        LocalDateTime createdAt = o.getCreatedAt() == null ? LocalDateTime.now() : o.getCreatedAt();
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbc.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(
                    "INSERT INTO orders (order_no, user_id, status, total_amount, receiver_name, receiver_phone, "
                            + "receiver_address, remark, tracking_no, created_at, paid_at, shipped_at, completed_at, cancelled_at) "
                            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, o.getOrderNo());
            ps.setLong(2, o.getUserId());
            ps.setString(3, o.getStatus().name());
            ps.setBigDecimal(4, o.getTotalAmount());
            ps.setString(5, o.getReceiverName());
            ps.setString(6, o.getReceiverPhone());
            ps.setString(7, o.getReceiverAddress());
            ps.setString(8, o.getRemark());
            ps.setString(9, o.getTrackingNo());
            ps.setTimestamp(10, Timestamp.valueOf(createdAt));
            ps.setTimestamp(11, o.getPaidAt() == null ? null : Timestamp.valueOf(o.getPaidAt()));
            ps.setTimestamp(12, o.getShippedAt() == null ? null : Timestamp.valueOf(o.getShippedAt()));
            ps.setTimestamp(13, o.getCompletedAt() == null ? null : Timestamp.valueOf(o.getCompletedAt()));
            ps.setTimestamp(14, o.getCancelledAt() == null ? null : Timestamp.valueOf(o.getCancelledAt()));
            return ps;
        }, keyHolder);
        return keyHolder.getKey().longValue();
    }

    public void insertItem(OrderItem it) {
        jdbc.update("INSERT INTO order_items (order_id, product_id, product_name, product_image, price, quantity, subtotal) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?)",
                it.getOrderId(), it.getProductId(), it.getProductName(), it.getProductImage(),
                it.getPrice(), it.getQuantity(), it.getSubtotal());
    }

    public Optional<Order> findById(long id) {
        List<Order> list = jdbc.query("SELECT o.*, u.nickname AS user_nickname FROM orders o "
                + "JOIN users u ON u.id = o.user_id WHERE o.id = ?", MAPPER, id);
        return list.stream().findFirst();
    }

    public List<OrderItem> findItems(long orderId) {
        return jdbc.query("SELECT * FROM order_items WHERE order_id = ? ORDER BY id", ITEM_MAPPER, orderId);
    }

    /** 某位顾客的订单，可按状态筛选并按时间倒序分页 */
    public List<Order> findByUser(long userId, String status, int offset, int limit) {
        if (status == null) {
            return jdbc.query("SELECT o.*, u.nickname AS user_nickname FROM orders o "
                    + "JOIN users u ON u.id = o.user_id WHERE o.user_id = ? "
                    + "ORDER BY o.id DESC LIMIT ? OFFSET ?", MAPPER, userId, limit, offset);
        }
        return jdbc.query("SELECT o.*, u.nickname AS user_nickname FROM orders o "
                + "JOIN users u ON u.id = o.user_id WHERE o.user_id = ? AND o.status = ? "
                + "ORDER BY o.id DESC LIMIT ? OFFSET ?", MAPPER, userId, status, limit, offset);
    }

    /** 某位顾客的订单数量，status 为 null 时统计全部 */
    public int countByUser(long userId, String status) {
        Integer count;
        if (status == null) {
            count = jdbc.queryForObject("SELECT COUNT(*) FROM orders WHERE user_id = ?", Integer.class, userId);
        } else {
            count = jdbc.queryForObject("SELECT COUNT(*) FROM orders WHERE user_id = ? AND status = ?",
                    Integer.class, userId, status);
        }
        return count == null ? 0 : count;
    }

    /** 后台订单检索：按状态、订单号 / 收货人 / 手机号过滤 */
    public List<Order> search(String status, String keyword, int offset, int limit) {
        List<Object> args = new ArrayList<>();
        String sql = buildSearchSql(status, keyword, args) + " ORDER BY o.created_at DESC, o.id DESC LIMIT ? OFFSET ?";
        args.add(limit);
        args.add(offset);
        return jdbc.query(sql, MAPPER, args.toArray());
    }

    public int countSearch(String status, String keyword) {
        List<Object> args = new ArrayList<>();
        String sql = "SELECT COUNT(*) FROM (" + buildSearchSql(status, keyword, args) + ") t";
        Integer count = jdbc.queryForObject(sql, Integer.class, args.toArray());
        return count == null ? 0 : count;
    }

    private String buildSearchSql(String status, String keyword, List<Object> args) {
        StringBuilder sql = new StringBuilder("SELECT o.*, u.nickname AS user_nickname FROM orders o "
                + "JOIN users u ON u.id = o.user_id WHERE 1 = 1");
        if (status != null && !status.isBlank()) {
            sql.append(" AND o.status = ?");
            args.add(status);
        }
        if (keyword != null && !keyword.isBlank()) {
            sql.append(" AND (o.order_no LIKE ? OR o.receiver_name LIKE ? OR o.receiver_phone LIKE ?)");
            String like = "%" + keyword.trim() + "%";
            args.add(like);
            args.add(like);
            args.add(like);
        }
        return sql.toString();
    }

    /** 取消待付款订单，返回受影响行数；0 表示状态已变化。 */
    public int markCancelled(long id) {
        return jdbc.update("UPDATE orders SET status = 'CANCELLED', cancelled_at = NOW() "
                + "WHERE id = ? AND status = 'PENDING_PAYMENT'", id);
    }

    /** 支付待付款订单，返回受影响行数；0 表示状态已变化。 */
    public int markPaid(long id) {
        return jdbc.update("UPDATE orders SET status = 'PAID', paid_at = NOW() "
                + "WHERE id = ? AND status = 'PENDING_PAYMENT'", id);
    }

    /** 发货：待发货 -> 已发货，记录快递单号；0 表示状态已变化。 */
    public int markShipped(long id, String trackingNo) {
        return jdbc.update("UPDATE orders SET status = 'SHIPPED', shipped_at = NOW(), tracking_no = ? "
                + "WHERE id = ? AND status = 'PAID'", trackingNo, id);
    }

    /** 确认收货：已发货 -> 已完成；0 表示状态已变化。 */
    public int markCompleted(long id) {
        return jdbc.update("UPDATE orders SET status = 'COMPLETED', completed_at = NOW() "
                + "WHERE id = ? AND status = 'SHIPPED'", id);
    }

    // ---------------- 销售统计 ----------------

    public BigDecimal totalRevenue() {
        BigDecimal v = jdbc.queryForObject("SELECT COALESCE(SUM(total_amount), 0) FROM orders WHERE status IN "
                + REVENUE_STATUS, BigDecimal.class);
        return v == null ? BigDecimal.ZERO : v;
    }

    public BigDecimal revenueOn(LocalDate day) {
        BigDecimal v = jdbc.queryForObject("SELECT COALESCE(SUM(total_amount), 0) FROM orders WHERE status IN "
                        + REVENUE_STATUS + " AND created_at >= ? AND created_at < ?", BigDecimal.class,
                Timestamp.valueOf(day.atStartOfDay()), Timestamp.valueOf(day.plusDays(1).atStartOfDay()));
        return v == null ? BigDecimal.ZERO : v;
    }

    public long countAll() {
        Long n = jdbc.queryForObject("SELECT COUNT(*) FROM orders", Long.class);
        return n == null ? 0 : n;
    }

    public long countOn(LocalDate day) {
        Long n = jdbc.queryForObject("SELECT COUNT(*) FROM orders WHERE created_at >= ? AND created_at < ?", Long.class,
                Timestamp.valueOf(day.atStartOfDay()), Timestamp.valueOf(day.plusDays(1).atStartOfDay()));
        return n == null ? 0 : n;
    }

    public List<StatusStat> countGroupByStatus() {
        return jdbc.query("SELECT status, COUNT(*) AS cnt FROM orders GROUP BY status", (rs, rowNum) -> {
            StatusStat s = new StatusStat();
            s.setStatus(OrderStatus.valueOf(rs.getString("status")));
            s.setCount(rs.getLong("cnt"));
            return s;
        });
    }

    /** 最近 N 天的每日销售额（已支付及以后的状态） */
    public List<DailySales> dailyRevenue(int days) {
        LocalDate start = LocalDate.now().minusDays(days - 1L);
        return jdbc.query("SELECT DATE(created_at) AS day, SUM(total_amount) AS amount, COUNT(*) AS cnt FROM orders "
                        + "WHERE status IN " + REVENUE_STATUS + " AND created_at >= ? "
                        + "GROUP BY DATE(created_at) ORDER BY day",
                (rs, rowNum) -> {
                    DailySales d = new DailySales();
                    Date day = rs.getDate("day");
                    d.setDay(day.toLocalDate());
                    d.setAmount(rs.getBigDecimal("amount"));
                    d.setOrderCount(rs.getLong("cnt"));
                    return d;
                }, Timestamp.valueOf(start.atStartOfDay()));
    }

    public List<ProductSales> topProducts(int limit) {
        return jdbc.query("SELECT oi.product_name AS name, SUM(oi.quantity) AS qty, SUM(oi.subtotal) AS amount "
                        + "FROM order_items oi JOIN orders o ON o.id = oi.order_id "
                        + "WHERE o.status IN " + REVENUE_STATUS + " "
                        + "GROUP BY oi.product_name ORDER BY qty DESC, amount DESC LIMIT ?",
                (rs, rowNum) -> {
                    ProductSales p = new ProductSales();
                    p.setName(rs.getString("name"));
                    p.setQuantity(rs.getLong("qty"));
                    p.setAmount(rs.getBigDecimal("amount"));
                    return p;
                }, limit);
    }

    public List<CategorySales> categoryRevenue() {
        return jdbc.query("SELECT COALESCE(c.name, '其它') AS name, SUM(oi.subtotal) AS amount, SUM(oi.quantity) AS qty "
                        + "FROM order_items oi JOIN orders o ON o.id = oi.order_id "
                        + "LEFT JOIN products p ON p.id = oi.product_id LEFT JOIN categories c ON c.id = p.category_id "
                        + "WHERE o.status IN " + REVENUE_STATUS + " GROUP BY COALESCE(c.name, '其它') ORDER BY amount DESC",
                (rs, rowNum) -> {
                    CategorySales c = new CategorySales();
                    c.setName(rs.getString("name"));
                    c.setAmount(rs.getBigDecimal("amount"));
                    c.setQuantity(rs.getLong("qty"));
                    return c;
                });
    }

    /** 商品删除后，历史订单保留快照但不再链接该商品 */
    public int clearProductReference(long productId) {
        return jdbc.update("UPDATE order_items SET product_id = NULL WHERE product_id = ?", productId);
    }

    /** 后台概览：最近若干笔订单 */
    public List<Order> findRecent(int limit) {
        return jdbc.query("SELECT o.*, u.nickname AS user_nickname FROM orders o JOIN users u ON u.id = o.user_id "
                + "ORDER BY o.created_at DESC, o.id DESC LIMIT ?", MAPPER, limit);
    }
}
