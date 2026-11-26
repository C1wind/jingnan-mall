package com.jingnan.web;

import com.jingnan.dao.CategoryDao;
import com.jingnan.domain.Category;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.List;

/**
 * 给所有页面注入导航分类与站点信息。
 */
@ControllerAdvice
public class GlobalAdvice {

    private final CategoryDao categoryDao;

    @Value("${app.site-name:京南百货}")
    private String siteName;

    @Value("${app.site-slogan:为日常，选一件耐用的好物。}")
    private String siteSlogan;

    public GlobalAdvice(CategoryDao categoryDao) {
        this.categoryDao = categoryDao;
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
