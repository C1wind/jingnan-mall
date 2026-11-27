package com.jingnan.web;

import com.jingnan.domain.User;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * 登录拦截器：购物车、结算等页面必须登录后访问。
 */
@Component
public class LoginInterceptor implements HandlerInterceptor {

    public static final String SESSION_UID = "uid";
    public static final String SESSION_USER = "loginUser";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        HttpSession session = request.getSession();
        if (session.getAttribute(SESSION_UID) != null) {
            return true;
        }
        String target = request.getRequestURI();
        String query = request.getQueryString();
        if (query != null && !query.isBlank()) {
            target = target + "?" + query;
        }
        response.sendRedirect(request.getContextPath() + "/login?redirect="
                + URLEncoder.encode(target, StandardCharsets.UTF_8));
        return false;
    }

    /** 登录成功后写入会话 */
    public static void login(HttpSession session, User user) {
        session.setAttribute(SESSION_UID, user.getId());
        session.setAttribute("loginRole", user.getRole());
        session.setAttribute("loginNickname", user.getNickname());
    }

    /** 从会话中取出当前登录用户 ID（拦截器保证已登录） */
    public static long uid(HttpSession session) {
        return ((Number) session.getAttribute(SESSION_UID)).longValue();
    }
}


