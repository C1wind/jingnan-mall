package com.jingnan.web;

import com.jingnan.common.BusinessException;
import com.jingnan.common.OrderStatus;
import com.jingnan.common.ProductStatus;
import com.jingnan.dao.EmailLogDao;
import com.jingnan.dao.OrderDao;
import com.jingnan.dao.ProductDao;
import com.jingnan.domain.EmailLog;
import com.jingnan.domain.Order;
import com.jingnan.domain.OrderItem;
import com.jingnan.service.OrderService;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 顾客订单：订单历史、详情、模拟支付、取消与通知邮件预览。
 */
@Controller
public class OrderController {

    private static final int PAGE_SIZE = 8;

    private final OrderService orderService;
    private final OrderDao orderDao;
    private final EmailLogDao emailLogDao;
    private final ProductDao productDao;

    public OrderController(OrderService orderService, OrderDao orderDao, EmailLogDao emailLogDao,
                           ProductDao productDao) {
        this.orderService = orderService;
        this.orderDao = orderDao;
        this.emailLogDao = emailLogDao;
        this.productDao = productDao;
    }

    @GetMapping("/orders")
    public String list(@RequestParam(required = false) String status,
                       @RequestParam(defaultValue = "1") int page,
                       HttpSession session,
                       Model model) {
        long userId = LoginInterceptor.uid(session);
        String filter = normalizeStatus(status);
        int total = orderDao.countByUser(userId, filter);
        int totalPages = Math.max(1, (int) Math.ceil((double) total / PAGE_SIZE));
        page = Math.max(1, Math.min(page, totalPages));
        List<Order> orders = orderDao.findByUser(userId, filter, (page - 1) * PAGE_SIZE, PAGE_SIZE);
        for (Order order : orders) {
            order.setItems(orderDao.findItems(order.getId()));
        }

        Map<String, Long> counts = new LinkedHashMap<>();
        counts.put("ALL", (long) orderDao.countByUser(userId, null));
        for (OrderStatus s : OrderStatus.values()) {
            counts.put(s.name(), (long) orderDao.countByUser(userId, s.name()));
        }

        model.addAttribute("orders", orders);
        model.addAttribute("status", filter);
        model.addAttribute("statusCounts", counts);
        model.addAttribute("statuses", OrderStatus.values());
        model.addAttribute("page", page);
        model.addAttribute("totalPages", totalPages);
        return "orders/list";
    }

    @GetMapping("/orders/{id}")
    public String detail(@PathVariable long id, HttpSession session, Model model) {
        Order order = ownedOrder(id, session);
        // 只有仍在售的商品才给出前台链接，下架或删除的商品只展示快照名称
        Set<Long> onSaleProductIds = new HashSet<>();
        for (OrderItem item : order.getItems()) {
            if (item.getProductId() != null) {
                productDao.findById(item.getProductId())
                        .filter(p -> p.getStatus() == ProductStatus.ON_SALE)
                        .ifPresent(p -> onSaleProductIds.add(p.getId()));
            }
        }
        model.addAttribute("order", order);
        model.addAttribute("emails", emailLogDao.findByOrder(id));
        model.addAttribute("onSaleProductIds", onSaleProductIds);
        return "orders/detail";
    }

    @GetMapping("/orders/{id}/pay")
    public String payPage(@PathVariable long id, HttpSession session, Model model,
                          RedirectAttributes redirectAttributes) {
        Order order = ownedOrder(id, session);
        if (order.getStatus() != OrderStatus.PENDING_PAYMENT) {
            redirectAttributes.addFlashAttribute("error", "该订单无需支付");
            return "redirect:/orders/" + id;
        }
        model.addAttribute("order", order);
        return "orders/pay";
    }

    @PostMapping("/orders/{id}/pay")
    public String pay(@PathVariable long id, HttpSession session, RedirectAttributes redirectAttributes) {
        try {
            orderService.pay(id, LoginInterceptor.uid(session));
            redirectAttributes.addFlashAttribute("ok", "支付成功，付款确认邮件已生成");
        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/orders/" + id;
    }

    @PostMapping("/orders/{id}/cancel")
    public String cancel(@PathVariable long id, HttpSession session, RedirectAttributes redirectAttributes) {
        try {
            orderService.cancel(id, LoginInterceptor.uid(session));
            redirectAttributes.addFlashAttribute("ok", "订单已取消，库存已回补");
        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/orders/" + id;
    }

    @PostMapping("/orders/{id}/confirm")
    public String confirm(@PathVariable long id, HttpSession session, RedirectAttributes redirectAttributes) {
        try {
            orderService.confirm(id, LoginInterceptor.uid(session));
            redirectAttributes.addFlashAttribute("ok", "已确认收货，感谢您的购买");
        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/orders/" + id;
    }

    /** 通知邮件预览：邮件正文同时存档在数据库中，未配置 SMTP 时也可查看 */
    @GetMapping("/emails/{id}")
    public String emailPreview(@PathVariable long id, HttpSession session, Model model) {
        EmailLog email = emailLogDao.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "邮件不存在"));
        Order order = orderDao.findById(email.getOrderId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "订单不存在"));
        boolean admin = "ADMIN".equals(session.getAttribute("loginRole"));
        if (!admin && order.getUserId() != LoginInterceptor.uid(session)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        model.addAttribute("email", email);
        model.addAttribute("order", order);
        model.addAttribute("adminView", admin);
        return "emails/show";
    }

    private Order ownedOrder(long id, HttpSession session) {
        try {
            return orderService.getOwnedOrder(id, LoginInterceptor.uid(session));
        } catch (BusinessException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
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
}
