package com.jingnan.web;

import com.jingnan.common.BusinessException;
import com.jingnan.domain.CartItem;
import com.jingnan.domain.Order;
import com.jingnan.domain.User;
import com.jingnan.service.CartService;
import com.jingnan.service.OrderService;
import com.jingnan.web.form.CheckoutForm;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

/**
 * 结算：确认收货信息、生成订单并展示订单确认页。
 */
@Controller
public class CheckoutController {

    private final CartService cartService;
    private final OrderService orderService;

    public CheckoutController(CartService cartService, OrderService orderService) {
        this.cartService = cartService;
        this.orderService = orderService;
    }

    @GetMapping("/checkout")
    public String checkout(HttpSession session, Model model) {
        long userId = LoginInterceptor.uid(session);
        List<CartItem> items = cartService.items(userId);
        if (items.isEmpty()) {
            return "redirect:/cart";
        }
        if (!model.containsAttribute("form")) {
            CheckoutForm form = new CheckoutForm();
            User user = (User) model.getAttribute("currentUser");
            if (user != null) {
                form.setReceiverName(user.getNickname());
                form.setReceiverPhone(user.getPhone());
            }
            model.addAttribute("form", form);
        }
        model.addAttribute("items", items);
        model.addAttribute("total", cartService.total(items));
        return "checkout/index";
    }

    @PostMapping("/checkout")
    public String submit(@Valid @ModelAttribute("form") CheckoutForm form,
                         BindingResult binding,
                         HttpSession session,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        long userId = LoginInterceptor.uid(session);
        List<CartItem> items = cartService.items(userId);
        if (items.isEmpty()) {
            return "redirect:/cart";
        }
        if (binding.hasErrors()) {
            model.addAttribute("items", items);
            model.addAttribute("total", cartService.total(items));
            return "checkout/index";
        }
        try {
            long orderId = orderService.createOrder(userId, form);
            return "redirect:/checkout/success/" + orderId;
        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/cart";
        }
    }

    @GetMapping("/checkout/success/{id}")
    public String success(@PathVariable long id, HttpSession session, Model model,
                          RedirectAttributes redirectAttributes) {
        try {
            Order order = orderService.getOwnedOrder(id, LoginInterceptor.uid(session));
            model.addAttribute("order", order);
            return "checkout/success";
        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/cart";
        }
    }

    @PostMapping("/checkout/{id}/cancel")
    public String cancel(@PathVariable long id, HttpSession session, RedirectAttributes redirectAttributes) {
        try {
            orderService.cancel(id, LoginInterceptor.uid(session));
            redirectAttributes.addFlashAttribute("ok", "订单已取消，库存已恢复");
        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/checkout/success/" + id;
    }
}
