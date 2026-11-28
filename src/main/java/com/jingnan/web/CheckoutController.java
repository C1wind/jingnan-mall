package com.jingnan.web;

import com.jingnan.common.BusinessException;
import com.jingnan.domain.CartItem;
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
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

/**
 * 结算：确认收货信息、生成订单并进入收银台。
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
            return "redirect:/orders/" + orderId + "/pay";
        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/cart";
        }
    }
}
