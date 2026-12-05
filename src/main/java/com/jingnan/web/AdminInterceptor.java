package com.jingnan.web;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * 后台拦截器：/admin/** 仅管理员可访问。
 */
@Component
public class AdminInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        HttpSession session = request.getSession();
        if (session.getAttribute(LoginInterceptor.SESSION_UID) == null) {
            String target = LoginInterceptor.redirectTarget(request);
            String loginUrl = request.getContextPath() + "/login";
            if (target != null) {
                loginUrl = loginUrl + "?redirect=" + URLEncoder.encode(target, StandardCharsets.UTF_8);
            }
            response.sendRedirect(loginUrl);
            return false;
        }
        if (!"ADMIN".equals(session.getAttribute("loginRole"))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return false;
        }
        return true;
    }
}
