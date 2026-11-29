package com.jingnan.web;

import com.jingnan.dao.CategoryDao;
import com.jingnan.dao.ProductDao;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 后台管理：商品目录查看与检索。
 */
@Controller
public class AdminController {

    private final ProductDao productDao;
    private final CategoryDao categoryDao;

    public AdminController(ProductDao productDao, CategoryDao categoryDao) {
        this.productDao = productDao;
        this.categoryDao = categoryDao;
    }

    @GetMapping("/admin")
    public String index() {
        return "redirect:/admin/products";
    }

    @GetMapping("/admin/products")
    public String products(@RequestParam(required = false) String q, Model model) {
        model.addAttribute("products", productDao.findAllForAdmin(q));
        model.addAttribute("keyword", q);
        model.addAttribute("adminSection", "products");
        return "admin/products";
    }
}
