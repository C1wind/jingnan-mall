package com.jingnan.dao;

import com.jingnan.domain.EmailLog;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

/**
 * 邮件发送记录表访问对象。
 */
@Repository
public class EmailLogDao {

    private static final RowMapper<EmailLog> MAPPER = (rs, rowNum) -> {
        EmailLog e = new EmailLog();
        e.setId(rs.getLong("id"));
        e.setOrderId(rs.getLong("order_id"));
        e.setOrderNo(rs.getString("order_no"));
        e.setType(rs.getString("type"));
        e.setToEmail(rs.getString("to_email"));
        e.setSubject(rs.getString("subject"));
        e.setContent(rs.getString("content"));
        e.setSuccess(rs.getBoolean("success"));
        e.setErrorMessage(rs.getString("error_message"));
        Timestamp ts = rs.getTimestamp("created_at");
        e.setCreatedAt(ts == null ? null : ts.toLocalDateTime());
        return e;
    };

    private final JdbcTemplate jdbc;

    public EmailLogDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public long insert(EmailLog e) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbc.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(
                    "INSERT INTO email_logs (order_id, type, to_email, subject, content, success, error_message) "
                            + "VALUES (?, ?, ?, ?, ?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, e.getOrderId());
            ps.setString(2, e.getType());
            ps.setString(3, e.getToEmail());
            ps.setString(4, e.getSubject());
            ps.setString(5, e.getContent());
            ps.setBoolean(6, e.isSuccess());
            ps.setString(7, e.getErrorMessage());
            return ps;
        }, keyHolder);
        return keyHolder.getKey().longValue();
    }

    public List<EmailLog> findByOrder(long orderId) {
        return jdbc.query("SELECT e.*, o.order_no FROM email_logs e JOIN orders o ON o.id = e.order_id "
                + "WHERE e.order_id = ? ORDER BY e.id DESC", MAPPER, orderId);
    }

    public Optional<EmailLog> findById(long id) {
        return jdbc.query("SELECT e.*, o.order_no FROM email_logs e JOIN orders o ON o.id = e.order_id "
                + "WHERE e.id = ?", MAPPER, id).stream().findFirst();
    }
}
