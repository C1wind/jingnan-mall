package com.jingnan.web;

import com.jingnan.dao.CategoryDao;
import com.jingnan.dao.UserDao;
import com.jingnan.domain.Category;
import com.jingnan.domain.User;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.List;

/**
 * 给所有页面注入当前用户、导航分类与站点信息。
 */
@ControllerAdvice
public class GlobalAdvice {

    private final UserDao userDao;
    private final CategoryDao categoryDao;

    @Value("${app.site-name:京南百货}")
    private String siteName;

    @Value("${app.site-slogan:为日常，选一件耐用的好物。}")
    private String siteSlogan;

    public GlobalAdvice(UserDao userDao, CategoryDao categoryDao) {
        this.userDao = userDao;
        this.categoryDao = categoryDao;
    }

    @ModelAttribute("currentUser")
    public User currentUser(HttpSession session) {
        Object uid = session.getAttribute("uid");
        if (uid == null) {
            return null;
        }
        return userDao.findById(((Number) uid).longValue()).orElse(null);
    }

    @ModelAttribute("navCategories")
    public List<Category> navCategories() {
        return categoryDao.findAll();
    }

    @ModelAttribute("siteName")
    public String siteName() {
        return siteName;
    }

    @ModelAttribute("siteSlogan")
    public String siteSlogan() {
        return siteSlogan;
    }
}
