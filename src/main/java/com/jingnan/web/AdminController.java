package com.jingnan.web;

import com.jingnan.common.ProductStatus;
import com.jingnan.dao.CartDao;
import com.jingnan.dao.CategoryDao;
import com.jingnan.dao.ProductDao;
import com.jingnan.domain.Product;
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

/**
 * 后台管理：商品目录的查看、新增、编辑、上下架与删除。
 */
@Controller
public class AdminController {

    private final ProductDao productDao;
    private final CategoryDao categoryDao;
    private final CartDao cartDao;

    public AdminController(ProductDao productDao, CategoryDao categoryDao, CartDao cartDao) {
        this.productDao = productDao;
        this.categoryDao = categoryDao;
        this.cartDao = cartDao;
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
        productDao.delete(id);
        redirectAttributes.addFlashAttribute("ok", "商品已删除：" + product.getName() + "（历史订单中的快照不受影响）");
        return "redirect:/admin/products";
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
