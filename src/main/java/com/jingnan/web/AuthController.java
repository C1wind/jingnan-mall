package com.jingnan.web;

import com.jingnan.common.BusinessException;
import com.jingnan.domain.User;
import com.jingnan.service.AuthService;
import com.jingnan.web.form.RegisterForm;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * 顾客注册 / 登录 / 注销。
 */
@Controller
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/login")
    public String loginPage(@RequestParam(required = false) String redirect, HttpSession session, Model model) {
        if (session.getAttribute(LoginInterceptor.SESSION_UID) != null) {
            return "redirect:/";
        }
        model.addAttribute("redirect", redirect);
        return "auth/login";
    }

    @PostMapping("/login")
    public String doLogin(@RequestParam String username,
                          @RequestParam String password,
                          @RequestParam(required = false) String redirect,
                          HttpSession session,
                          Model model) {
        try {
            User user = authService.login(username.trim(), password);
            LoginInterceptor.login(session, user);
            if (user.isAdmin()) {
                return "redirect:" + safeRedirect(redirect, "/admin");
            }
            return "redirect:" + safeRedirect(redirect, "/");
        } catch (BusinessException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("username", username);
            model.addAttribute("redirect", redirect);
            return "auth/login";
        }
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        if (!model.containsAttribute("form")) {
            model.addAttribute("form", new RegisterForm());
        }
        return "auth/register";
    }

    @PostMapping("/register")
    public String doRegister(@Valid @ModelAttribute("form") RegisterForm form,
                             BindingResult binding,
                             RedirectAttributes redirectAttributes) {
        if (binding.hasErrors()) {
            return "auth/register";
        }
        if (!form.getPassword().equals(form.getConfirmPassword())) {
            binding.rejectValue("confirmPassword", "mismatch", "两次输入的密码不一致");
            return "auth/register";
        }
        try {
            authService.register(form);
            redirectAttributes.addFlashAttribute("ok", "注册成功，请使用新账号登录");
            return "redirect:/login";
        } catch (BusinessException e) {
            // 邮箱重复提示挂在邮箱字段，其余（登录名重复）挂在登录名字段
            if (e.getMessage() != null && e.getMessage().contains("邮箱")) {
                binding.rejectValue("email", "duplicate", e.getMessage());
            } else {
                binding.rejectValue("username", "duplicate", e.getMessage());
            }
            return "auth/register";
        }
    }

    @PostMapping("/logout")
    public String logout(HttpSession session, RedirectAttributes redirectAttributes) {
        session.invalidate();
        redirectAttributes.addFlashAttribute("ok", "已安全退出登录");
        return "redirect:/";
    }

    /** 只允许站内相对路径，避免登录后被跳转到外部站点 */
    private String safeRedirect(String redirect, String fallback) {
        if (redirect == null || redirect.isBlank()) {
            return fallback;
        }
        if (!redirect.startsWith("/") || redirect.startsWith("//") || redirect.contains("://")) {
            return fallback;
        }
        return redirect;
    }
}


