package com.jingnan.web;

import com.jingnan.common.BusinessException;
import com.jingnan.common.OrderStatus;
import com.jingnan.domain.Order;
import com.jingnan.service.OrderService;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * 顾客订单：收银台与模拟支付。
 */
@Controller
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping("/orders/{id}/pay")
    public String payPage(@PathVariable long id, HttpSession session, Model model,
                          RedirectAttributes redirectAttributes) {
        Order order = ownedOrder(id, session);
        if (order.getStatus() != OrderStatus.PENDING_PAYMENT) {
            redirectAttributes.addFlashAttribute("error", "该订单无需支付");
            return "redirect:/checkout/success/" + id;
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
        return "redirect:/checkout/success/" + id;
    }

    private Order ownedOrder(long id, HttpSession session) {
        try {
            return orderService.getOwnedOrder(id, LoginInterceptor.uid(session));
        } catch (BusinessException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
    }
}
