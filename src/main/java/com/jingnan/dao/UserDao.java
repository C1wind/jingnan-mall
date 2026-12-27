package com.jingnan.dao;

import com.jingnan.domain.CustomerSummary;
import com.jingnan.domain.User;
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
 * 用户表访问对象。所有 SQL 均使用 ? 占位符，杜绝 SQL 注入。
 */
@Repository
public class UserDao {

    private static final RowMapper<User> MAPPER = (rs, rowNum) -> {
        User u = new User();
        u.setId(rs.getLong("id"));
        u.setUsername(rs.getString("username"));
        u.setPassword(rs.getString("password"));
        u.setNickname(rs.getString("nickname"));
        u.setEmail(rs.getString("email"));
        u.setPhone(rs.getString("phone"));
        u.setRole(rs.getString("role"));
        Timestamp ts = rs.getTimestamp("created_at");
        u.setCreatedAt(ts == null ? null : ts.toLocalDateTime());
        return u;
    };

    private final JdbcTemplate jdbc;

    public UserDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public Optional<User> findByUsername(String username) {
        List<User> list = jdbc.query("SELECT * FROM users WHERE username = ?", MAPPER, username);
        return list.stream().findFirst();
    }

    public Optional<User> findById(long id) {
        List<User> list = jdbc.query("SELECT * FROM users WHERE id = ?", MAPPER, id);
        return list.stream().findFirst();
    }

    public boolean existsByUsername(String username) {
        Integer count = jdbc.queryForObject("SELECT COUNT(*) FROM users WHERE username = ?", Integer.class, username);
        return count != null && count > 0;
    }

    public boolean existsByEmail(String email) {
        Integer count = jdbc.queryForObject("SELECT COUNT(*) FROM users WHERE email = ?", Integer.class, email);
        return count != null && count > 0;
    }

    public long insert(User user) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbc.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(
                    "INSERT INTO users (username, password, nickname, email, phone, role) VALUES (?, ?, ?, ?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getPassword());
            ps.setString(3, user.getNickname());
            ps.setString(4, user.getEmail());
            ps.setString(5, user.getPhone());
            ps.setString(6, user.getRole());
            return ps;
        }, keyHolder);
        return keyHolder.getKey().longValue();
    }

    public long count() {
        Long n = jdbc.queryForObject("SELECT COUNT(*) FROM users", Long.class);
        return n == null ? 0 : n;
    }

    public long countCustomers() {
        Long n = jdbc.queryForObject("SELECT COUNT(*) FROM users WHERE role = 'CUSTOMER'", Long.class);
        return n == null ? 0 : n;
    }

    // ---------------- 客户管理 ----------------

    private static final RowMapper<CustomerSummary> CUSTOMER_MAPPER = (rs, rowNum) -> {
        CustomerSummary c = new CustomerSummary();
        c.setId(rs.getLong("id"));
        c.setUsername(rs.getString("username"));
        c.setNickname(rs.getString("nickname"));
        c.setEmail(rs.getString("email"));
        c.setPhone(rs.getString("phone"));
        Timestamp created = rs.getTimestamp("created_at");
        c.setCreatedAt(created == null ? null : created.toLocalDateTime());
        c.setOrderCount(rs.getLong("order_count"));
        c.setTotalSpent(rs.getBigDecimal("total_spent"));
        Timestamp active = rs.getTimestamp("last_active");
        c.setLastActive(active == null ? null : active.toLocalDateTime());
        return c;
    };

    /** 客户汇总：订单数、已付款消费额与最近一次浏览 / 购买时间都用子查询统计 */
    private static final String CUSTOMER_SELECT = "SELECT u.id, u.username, u.nickname, u.email, u.phone, u.created_at, "
            + "(SELECT COUNT(*) FROM orders o WHERE o.user_id = u.id) AS order_count, "
            + "(SELECT COALESCE(SUM(o.total_amount), 0) FROM orders o WHERE o.user_id = u.id "
            + "AND o.status IN ('PAID','SHIPPED','COMPLETED')) AS total_spent, "
            + "(SELECT MAX(l.created_at) FROM customer_logs l WHERE l.user_id = u.id) AS last_active "
            + "FROM users u WHERE u.role = 'CUSTOMER'";

    /** 后台客户列表：按登录名 / 昵称 / 邮箱 / 手机号搜索并分页 */
    public List<CustomerSummary> findCustomers(String keyword, int offset, int limit) {
        List<Object> args = new ArrayList<>();
        String sql = buildCustomerSql(keyword, args) + " ORDER BY u.id DESC LIMIT ? OFFSET ?";
        args.add(limit);
        args.add(offset);
        return jdbc.query(sql, CUSTOMER_MAPPER, args.toArray());
    }

    public int countCustomerSearch(String keyword) {
        List<Object> args = new ArrayList<>();
        String sql = "SELECT COUNT(*) FROM (" + buildCustomerSql(keyword, args) + ") t";
        Integer count = jdbc.queryForObject(sql, Integer.class, args.toArray());
        return count == null ? 0 : count;
    }

    /** 单个客户的汇总信息，仅限顾客角色 */
    public Optional<CustomerSummary> findCustomer(long id) {
        List<CustomerSummary> list = jdbc.query(CUSTOMER_SELECT + " AND u.id = ?", CUSTOMER_MAPPER, id);
        return list.stream().findFirst();
    }

    private String buildCustomerSql(String keyword, List<Object> args) {
        StringBuilder sql = new StringBuilder(CUSTOMER_SELECT);
        if (keyword != null && !keyword.isBlank()) {
            sql.append(" AND (u.username LIKE ? OR u.nickname LIKE ? OR u.email LIKE ? OR u.phone LIKE ?)");
            String like = "%" + keyword.trim() + "%";
            args.add(like);
            args.add(like);
            args.add(like);
            args.add(like);
        }
        return sql.toString();
    }

}

