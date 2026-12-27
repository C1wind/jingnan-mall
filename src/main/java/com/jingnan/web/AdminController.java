package com.jingnan.web;

import com.jingnan.common.BusinessException;
import com.jingnan.common.OrderStatus;
import com.jingnan.common.ProductStatus;
import com.jingnan.dao.CartDao;
import com.jingnan.dao.CategoryDao;
import com.jingnan.dao.EmailLogDao;
import com.jingnan.dao.OrderDao;
import com.jingnan.dao.ProductDao;
import com.jingnan.dao.UserDao;
import com.jingnan.domain.Order;
import com.jingnan.domain.Product;
import com.jingnan.service.OrderService;
import com.jingnan.service.StatsService;
import com.jingnan.web.form.ProductForm;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

/**
 * 后台管理：经营概览、商品目录增删改查、订单查看与发货、销售报表。
 */
@Controller
public class AdminController {

    private static final int PAGE_SIZE = 10;

    private final ProductDao productDao;
    private final CategoryDao categoryDao;
    private final CartDao cartDao;
    private final OrderDao orderDao;
    private final EmailLogDao emailLogDao;
    private final OrderService orderService;
    private final UserDao userDao;
    private final StatsService statsService;

    public AdminController(ProductDao productDao, CategoryDao categoryDao, CartDao cartDao,
                           OrderDao orderDao, EmailLogDao emailLogDao, OrderService orderService,
                           UserDao userDao, StatsService statsService) {
        this.productDao = productDao;
        this.categoryDao = categoryDao;
        this.cartDao = cartDao;
        this.orderDao = orderDao;
        this.emailLogDao = emailLogDao;
        this.orderService = orderService;
        this.userDao = userDao;
        this.statsService = statsService;
    }

    // ---------------- 经营概览 ----------------

    @GetMapping("/admin")
    public String dashboard(Model model) {
        model.addAttribute("report", statsService.build());
        model.addAttribute("recentOrders", orderDao.findRecent(6));
        model.addAttribute("lowStock", productDao.findLowStock(10, 5));
        model.addAttribute("customerCount", userDao.countCustomers());
        model.addAttribute("adminSection", "dashboard");
        return "admin/dashboard";
    }

    @GetMapping("/admin/products")
    public String products(@RequestParam(required = false) String q, Model model) {
        model.addAttribute("products", productDao.findAllForAdmin(q));
        model.addAttribute("keyword", q);
        model.addAttribute("adminSection", "products");
        return "admin/products";
    }

    @GetMapping("/admin/products/new")
    public String newProduct(Model model) {
        if (!model.containsAttribute("form")) {
            model.addAttribute("form", new ProductForm());
        }
        model.addAttribute("categories", categoryDao.findAll());
        model.addAttribute("editing", false);
        model.addAttribute("adminSection", "products");
        return "admin/product-form";
    }

    @PostMapping("/admin/products")
    public String createProduct(@Valid @ModelAttribute("form") ProductForm form,
                                BindingResult binding,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        if (form.getCategoryId() != null && !categoryDao.existsById(form.getCategoryId())) {
            binding.rejectValue("categoryId", "invalid", "所选分类不存在");
        }
        if (binding.hasErrors()) {
            model.addAttribute("categories", categoryDao.findAll());
            model.addAttribute("editing", false);
            model.addAttribute("adminSection", "products");
            return "admin/product-form";
        }
        Product product = fromForm(form);
        long id = productDao.insert(product);
        redirectAttributes.addFlashAttribute("ok", "商品已创建：「" + product.getName() + "」，编号 #" + id);
        return "redirect:/admin/products";
    }

    @GetMapping("/admin/products/{id}/edit")
    public String editProduct(@PathVariable long id, Model model) {
        Product product = productDao.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "商品不存在"));
        if (!model.containsAttribute("form")) {
            ProductForm form = new ProductForm();
            form.setCategoryId(product.getCategoryId());
            form.setName(product.getName());
            form.setSubtitle(product.getSubtitle());
            form.setDescription(product.getDescription());
            form.setPrice(product.getPrice());
            form.setOriginalPrice(product.getOriginalPrice());
            form.setStock(product.getStock());
            form.setImageUrl(product.getImageUrl());
            form.setBadge(product.getBadge());
            form.setStatus(product.getStatus().name());
            model.addAttribute("form", form);
        }
        model.addAttribute("product", product);
        model.addAttribute("categories", categoryDao.findAll());
        model.addAttribute("editing", true);
        model.addAttribute("adminSection", "products");
        return "admin/product-form";
    }

    @PostMapping("/admin/products/{id}")
    public String updateProduct(@PathVariable long id,
                                @Valid @ModelAttribute("form") ProductForm form,
                                BindingResult binding,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        Product product = productDao.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "商品不存在"));
        if (form.getCategoryId() != null && !categoryDao.existsById(form.getCategoryId())) {
            binding.rejectValue("categoryId", "invalid", "所选分类不存在");
        }
        if (binding.hasErrors()) {
            model.addAttribute("product", product);
            model.addAttribute("categories", categoryDao.findAll());
            model.addAttribute("editing", true);
            model.addAttribute("adminSection", "products");
            return "admin/product-form";
        }
        Product updated = fromForm(form);
        updated.setId(id);
        productDao.update(updated);
        if (updated.getStatus() == ProductStatus.OFF_SHELF) {
            cartDao.deleteByProduct(id);
        }
        redirectAttributes.addFlashAttribute("ok", "商品已保存：" + updated.getName());
        return "redirect:/admin/products";
    }

    @PostMapping("/admin/products/{id}/delete")
    public String deleteProduct(@PathVariable long id, RedirectAttributes redirectAttributes) {
        Product product = productDao.findById(id).orElse(null);
        if (product == null) {
            redirectAttributes.addFlashAttribute("error", "商品不存在或已被删除");
            return "redirect:/admin/products";
        }
        cartDao.deleteByProduct(id);
        orderDao.clearProductReference(id);
        productDao.delete(id);
        redirectAttributes.addFlashAttribute("ok", "商品已删除：" + product.getName() + "（历史订单中的快照不受影响）");
        return "redirect:/admin/products";
    }

    // ---------------- 订单管理 ----------------

    @GetMapping("/admin/orders")
    public String orders(@RequestParam(required = false) String status,
                         @RequestParam(required = false) String q,
                         @RequestParam(defaultValue = "1") int page,
                         Model model) {
        String filter = normalizeStatus(status);
        int total = orderDao.countSearch(filter, q);
        int totalPages = Math.max(1, (int) Math.ceil((double) total / PAGE_SIZE));
        page = Math.max(1, Math.min(page, totalPages));
        List<Order> orders = orderDao.search(filter, q, (page - 1) * PAGE_SIZE, PAGE_SIZE);
        for (Order order : orders) {
            order.setItems(orderDao.findItems(order.getId()));
        }
        model.addAttribute("orders", orders);
        model.addAttribute("status", filter == null ? "ALL" : filter);
        model.addAttribute("statuses", OrderStatus.values());
        model.addAttribute("keyword", q);
        model.addAttribute("page", page);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("total", total);
        model.addAttribute("adminSection", "orders");
        return "admin/orders";
    }

    @GetMapping("/admin/orders/{id}")
    public String orderDetail(@PathVariable long id, Model model) {
        Order order = orderDao.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "订单不存在"));
        order.setItems(orderDao.findItems(id));
        model.addAttribute("order", order);
        model.addAttribute("emails", emailLogDao.findByOrder(id));
        model.addAttribute("adminSection", "orders");
        return "admin/order-detail";
    }

    @PostMapping("/admin/orders/{id}/ship")
    public String ship(@PathVariable long id,
                       @RequestParam String trackingNo,
                       RedirectAttributes redirectAttributes) {
        try {
            orderService.ship(id, trackingNo);
            redirectAttributes.addFlashAttribute("ok", "已发货，发货通知邮件已生成");
        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/orders/" + id;
    }

    @PostMapping("/admin/orders/{id}/cancel")
    public String cancelOrder(@PathVariable long id, RedirectAttributes redirectAttributes) {
        try {
            orderService.adminCancel(id);
            redirectAttributes.addFlashAttribute("ok", "订单已取消，库存已回补");
        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/orders/" + id;
    }

    private String normalizeStatus(String status) {
        if (status == null || status.isBlank() || "ALL".equalsIgnoreCase(status)) {
            return null;
        }
        try {
            return OrderStatus.valueOf(status).name();
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    // ---------------- 销售报表 ----------------

    @GetMapping("/admin/reports")
    public String reports(Model model) {
        model.addAttribute("report", statsService.build());
        model.addAttribute("adminSection", "reports");
        return "admin/reports";
    }

    private Product fromForm(ProductForm form) {
        Product p = new Product();
        p.setCategoryId(form.getCategoryId());
        p.setName(form.getName().trim());
        p.setSubtitle(trimToNull(form.getSubtitle()));
        p.setDescription(trimToNull(form.getDescription()));
        p.setPrice(form.getPrice());
        p.setOriginalPrice(form.getOriginalPrice());
        p.setStock(form.getStock() == null ? 0 : form.getStock());
        p.setImageUrl(trimToNull(form.getImageUrl()));
        p.setBadge(trimToNull(form.getBadge()));
        p.setStatus(parseStatus(form.getStatus()));
        p.setSales(0);
        return p;
    }

    private static ProductStatus parseStatus(String value) {
        try {
            return ProductStatus.valueOf(value);
        } catch (Exception e) {
            return ProductStatus.ON_SALE;
        }
    }

    private static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
