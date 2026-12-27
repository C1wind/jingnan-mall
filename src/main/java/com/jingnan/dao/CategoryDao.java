package com.jingnan.dao;

import com.jingnan.domain.Category;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 商品分类表访问对象。
 */
@Repository
public class CategoryDao {

    private static final RowMapper<Category> MAPPER = (rs, rowNum) -> {
        Category c = new Category();
        c.setId(rs.getLong("id"));
        c.setName(rs.getString("name"));
        c.setSlug(rs.getString("slug"));
        c.setSortOrder(rs.getInt("sort_order"));
        return c;
    };

    private final JdbcTemplate jdbc;

    public CategoryDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<Category> findAll() {
        return jdbc.query("SELECT * FROM categories ORDER BY sort_order, id", MAPPER);
    }

    public boolean existsById(long id) {
        Integer count = jdbc.queryForObject("SELECT COUNT(*) FROM categories WHERE id = ?", Integer.class, id);
        return count != null && count > 0;
    }

    public long insert(Category c) {
        jdbc.update("INSERT INTO categories (name, slug, sort_order) VALUES (?, ?, ?)",
                c.getName(), c.getSlug(), c.getSortOrder());
        Long id = jdbc.queryForObject("SELECT LAST_INSERT_ID()", Long.class);
        return id == null ? 0 : id;
    }
}



