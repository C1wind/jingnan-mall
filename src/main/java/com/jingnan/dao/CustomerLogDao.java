package com.jingnan.dao;

import com.jingnan.domain.CustomerLog;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 客户日志表访问对象：写入浏览 / 购买记录，并按顾客与类型分页查询。
 */
@Repository
public class CustomerLogDao {

    private static final RowMapper<CustomerLog> MAPPER = (rs, rowNum) -> {
        CustomerLog log = new CustomerLog();
        log.setId(rs.getLong("id"));
        log.setUserId(rs.getLong("user_id"));
        log.setType(rs.getString("type"));
        long productId = rs.getLong("product_id");
        log.setProductId(rs.wasNull() ? null : productId);
        long orderId = rs.getLong("order_id");
        log.setOrderId(rs.wasNull() ? null : orderId);
        log.setDetail(rs.getString("detail"));
        log.setProductName(rs.getString("product_name"));
        log.setOrderNo(rs.getString("order_no"));
        log.setAmount(rs.getBigDecimal("amount"));
        Timestamp ts = rs.getTimestamp("created_at");
        log.setCreatedAt(ts == null ? null : ts.toLocalDateTime());
        return log;
    };

    /** 关联商品与订单，便于页面直接展示名称、订单号与金额 */
    private static final String BASE_SQL = "SELECT l.*, p.name AS product_name, o.order_no, o.total_amount AS amount "
            + "FROM customer_logs l LEFT JOIN products p ON p.id = l.product_id "
            + "LEFT JOIN orders o ON o.id = l.order_id WHERE l.user_id = ?";

    private final JdbcTemplate jdbc;

    public CustomerLogDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public long insert(CustomerLog log) {
        LocalDateTime createdAt = log.getCreatedAt() == null ? LocalDateTime.now() : log.getCreatedAt();
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbc.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(
                    "INSERT INTO customer_logs (user_id, type, product_id, order_id, detail, created_at) "
                            + "VALUES (?, ?, ?, ?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, log.getUserId());
            ps.setString(2, log.getType());
            if (log.getProductId() == null) {
                ps.setNull(3, Types.BIGINT);
            } else {
                ps.setLong(3, log.getProductId());
            }
            if (log.getOrderId() == null) {
                ps.setNull(4, Types.BIGINT);
            } else {
                ps.setLong(4, log.getOrderId());
            }
            ps.setString(5, log.getDetail());
            ps.setTimestamp(6, Timestamp.valueOf(createdAt));
            return ps;
        }, keyHolder);
        return keyHolder.getKey().longValue();
    }

    /** 某位顾客的日志，可按类型筛选并按时间倒序分页；type 为 null 时返回全部 */
    public List<CustomerLog> findByUser(long userId, String type, int offset, int limit) {
        if (type == null) {
            return jdbc.query(BASE_SQL + " ORDER BY l.created_at DESC, l.id DESC LIMIT ? OFFSET ?",
                    MAPPER, userId, limit, offset);
        }
        return jdbc.query(BASE_SQL + " AND l.type = ? ORDER BY l.created_at DESC, l.id DESC LIMIT ? OFFSET ?",
                MAPPER, userId, type, limit, offset);
    }

    /** 某位顾客的日志条数，type 为 null 时统计全部 */
    public int countByUser(long userId, String type) {
        Integer count;
        if (type == null) {
            count = jdbc.queryForObject("SELECT COUNT(*) FROM customer_logs WHERE user_id = ?", Integer.class, userId);
        } else {
            count = jdbc.queryForObject("SELECT COUNT(*) FROM customer_logs WHERE user_id = ? AND type = ?",
                    Integer.class, userId, type);
        }
        return count == null ? 0 : count;
    }
}
