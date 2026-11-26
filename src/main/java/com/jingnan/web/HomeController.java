package com.jingnan.web;

import com.jingnan.dao.CategoryDao;
import com.jingnan.dao.ProductDao;
import com.jingnan.domain.Product;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

/**
 * 首页：新品、推荐与分类导航。
 */
@Controller
public class HomeController {

    private final ProductDao productDao;
    private final CategoryDao categoryDao;

    public HomeController(ProductDao productDao, CategoryDao categoryDao) {
        this.productDao = productDao;
        this.categoryDao = categoryDao;
    }

    @GetMapping("/")
    public String home(Model model) {
        List<Product> latest = productDao.findLatest(8);
        model.addAttribute("newArrivals", latest.subList(0, Math.min(4, latest.size())));
        model.addAttribute("featured", latest.subList(Math.min(4, latest.size()), latest.size()));
        model.addAttribute("categories", categoryDao.findAll());
        model.addAttribute("categoryCounts", productDao.countByCategory());
        model.addAttribute("totalProducts", productDao.countOnSale());
        return "home";
    }
}


