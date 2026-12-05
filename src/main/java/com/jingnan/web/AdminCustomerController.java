package com.jingnan.web;

import com.jingnan.dao.CustomerLogDao;
import com.jingnan.dao.OrderDao;
import com.jingnan.dao.UserDao;
import com.jingnan.domain.CustomerLog;
import com.jingnan.domain.CustomerSummary;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

/**
 * 后台客户管理：注册客户列表（含订单数与消费额）以及单个客户的浏览 / 购买日志。
 */
@Controller
public class AdminCustomerController {

    private static final int PAGE_SIZE = 10;
    private static final int LOG_PAGE_SIZE = 12;

    private final UserDao userDao;
    private final OrderDao orderDao;
    private final CustomerLogDao customerLogDao;

    public AdminCustomerController(UserDao userDao, OrderDao orderDao, CustomerLogDao customerLogDao) {
        this.userDao = userDao;
        this.orderDao = orderDao;
        this.customerLogDao = customerLogDao;
    }

    @GetMapping("/admin/customers")
    public String list(@RequestParam(required = false) String q,
                       @RequestParam(defaultValue = "1") int page,
                       Model model) {
        int total = userDao.countCustomerSearch(q);
        int totalPages = Math.max(1, (int) Math.ceil((double) total / PAGE_SIZE));
        page = Math.max(1, Math.min(page, totalPages));
        model.addAttribute("customers", userDao.findCustomers(q, (page - 1) * PAGE_SIZE, PAGE_SIZE));
        model.addAttribute("keyword", q);
        model.addAttribute("page", page);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("total", total);
        model.addAttribute("adminSection", "customers");
        return "admin/customers";
    }

    @GetMapping("/admin/customers/{id}")
    public String detail(@PathVariable long id,
                         @RequestParam(required = false) String type,
                         @RequestParam(defaultValue = "1") int page,
                         Model model) {
        CustomerSummary customer = userDao.findCustomer(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "客户不存在"));
        String filter = normalizeType(type);
        int total = customerLogDao.countByUser(id, filter);
        int totalPages = Math.max(1, (int) Math.ceil((double) total / LOG_PAGE_SIZE));
        page = Math.max(1, Math.min(page, totalPages));

        model.addAttribute("customer", customer);
        model.addAttribute("orders", orderDao.findByUser(id, null, 0, 5));
        model.addAttribute("logs", customerLogDao.findByUser(id, filter, (page - 1) * LOG_PAGE_SIZE, LOG_PAGE_SIZE));
        model.addAttribute("type", filter == null ? "ALL" : filter);
        model.addAttribute("browseCount", customerLogDao.countByUser(id, CustomerLog.TYPE_BROWSE));
        model.addAttribute("purchaseCount", customerLogDao.countByUser(id, CustomerLog.TYPE_PURCHASE));
        model.addAttribute("page", page);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("total", total);
        model.addAttribute("adminSection", "customers");
        return "admin/customer-detail";
    }

    /** 只接受 BROWSE / PURCHASE，其余值按「全部」处理 */
    private String normalizeType(String type) {
        if (type == null || type.isBlank() || "ALL".equalsIgnoreCase(type)) {
            return null;
        }
        if (CustomerLog.TYPE_BROWSE.equalsIgnoreCase(type)) {
            return CustomerLog.TYPE_BROWSE;
        }
        if (CustomerLog.TYPE_PURCHASE.equalsIgnoreCase(type)) {
            return CustomerLog.TYPE_PURCHASE;
        }
        return null;
    }
}
