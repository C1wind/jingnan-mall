package com.jingnan.web;

import com.jingnan.common.BusinessException;
import com.jingnan.domain.CartItem;
import com.jingnan.service.CartService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

/**
 * 购物车：加入、修改数量、删除。
 */
@Controller
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping("/cart")
    public String cart(HttpSession session, Model model) {
        long userId = LoginInterceptor.uid(session);
        List<CartItem> items = cartService.items(userId);
        model.addAttribute("items", items);
        model.addAttribute("total", cartService.total(items));
        return "cart/index";
    }

    @PostMapping("/cart/add")
    public String add(@RequestParam long productId,
                      @RequestParam(defaultValue = "1") int quantity,
                      HttpSession session,
                      RedirectAttributes redirectAttributes) {
        try {
            cartService.add(LoginInterceptor.uid(session), productId, quantity);
            redirectAttributes.addFlashAttribute("ok", "已加入购物车");
        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/cart";
    }

    @PostMapping("/cart/update")
    public String update(@RequestParam long productId,
                         @RequestParam int quantity,
                         HttpSession session,
                         RedirectAttributes redirectAttributes) {
        try {
            cartService.updateQuantity(LoginInterceptor.uid(session), productId, quantity);
            redirectAttributes.addFlashAttribute("ok", "数量已更新");
        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/cart";
    }

    @PostMapping("/cart/remove")
    public String remove(@RequestParam long productId, HttpSession session, RedirectAttributes redirectAttributes) {
        cartService.remove(LoginInterceptor.uid(session), productId);
        redirectAttributes.addFlashAttribute("ok", "已从购物车移除");
        return "redirect:/cart";
    }
}


