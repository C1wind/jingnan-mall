package com.jingnan.web;

import com.jingnan.common.ProductStatus;
import com.jingnan.dao.CategoryDao;
import com.jingnan.dao.ProductDao;
import com.jingnan.domain.Category;
import com.jingnan.domain.Product;
import com.jingnan.service.CustomerLogService;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/**
 * 商品浏览、关键词查询、分类筛选、排序与分页。
 */
@Controller
public class ProductController {

    private static final Logger log = LoggerFactory.getLogger(ProductController.class);

    private static final int PAGE_SIZE = 12;

    private final ProductDao productDao;
    private final CategoryDao categoryDao;
    private final CustomerLogService customerLogService;

    public ProductController(ProductDao productDao, CategoryDao categoryDao, CustomerLogService customerLogService) {
        this.productDao = productDao;
        this.categoryDao = categoryDao;
        this.customerLogService = customerLogService;
    }

    @GetMapping("/products")
    public String list(@RequestParam(required = false) String q,
                       @RequestParam(required = false) Long category,
                       @RequestParam(defaultValue = "default") String sort,
                       @RequestParam(defaultValue = "1") int page,
                       Model model) {
        page = Math.max(page, 1);
        sort = normalizeSort(sort);
        List<Category> categories = categoryDao.findAll();
        Long categoryId = category;
        Category currentCategory = null;
        if (categoryId != null) {
            Long lookupId = categoryId;
            currentCategory = categories.stream().filter(c -> c.getId().equals(lookupId)).findFirst().orElse(null);
            if (currentCategory == null) {
                categoryId = null;
            }
        }
        int total = productDao.countSearch(q, categoryId);
        int totalPages = Math.max(1, (int) Math.ceil((double) total / PAGE_SIZE));
        page = Math.min(page, totalPages);
        List<Product> products = productDao.search(q, categoryId, sort, (page - 1) * PAGE_SIZE, PAGE_SIZE);

        model.addAttribute("products", products);
        model.addAttribute("categories", categories);
        model.addAttribute("currentCategory", currentCategory);
        model.addAttribute("categoryId", categoryId);
        model.addAttribute("keyword", q);
        model.addAttribute("sort", sort);
        model.addAttribute("page", page);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("total", total);
        return "products/list";
    }

    @GetMapping("/products/{id}")
    public String detail(@PathVariable long id, HttpSession session, Model model) {
        Product product = productDao.findById(id).orElse(null);
        if (product == null || product.getStatus() != ProductStatus.ON_SALE) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "商品不存在或已下架");
        }
        recordBrowse(session, product);
        model.addAttribute("product", product);
        model.addAttribute("related", productDao.findRelated(product.getCategoryId(), product.getId(), 4));
        return "products/detail";
    }

    /** 只接受白名单内的排序值，其余一律按默认排序处理 */
    private static String normalizeSort(String sort) {
        if ("sales".equals(sort) || "price_asc".equals(sort) || "price_desc".equals(sort)) {
            return sort;
        }
        return "default";
    }

    /** 已登录的顾客查看商品详情时记录一条浏览日志；日志写入失败不影响页面展示 */
    private void recordBrowse(HttpSession session, Product product) {
        Object uid = session.getAttribute(LoginInterceptor.SESSION_UID);
        if (uid != null && "CUSTOMER".equals(session.getAttribute("loginRole"))) {
            try {
                customerLogService.recordBrowse(((Number) uid).longValue(), product);
            } catch (DataAccessException e) {
                log.warn("记录浏览日志失败：用户 {}，商品 {}", uid, product.getId(), e);
            }
        }
    }
}


