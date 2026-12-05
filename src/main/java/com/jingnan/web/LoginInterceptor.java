package com.jingnan.web;

import com.jingnan.domain.User;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.net.URI;
import java.net.URISyntaxException;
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
        String target = redirectTarget(request);
        String loginUrl = request.getContextPath() + "/login";
        if (target != null) {
            loginUrl = loginUrl + "?redirect=" + URLEncoder.encode(target, StandardCharsets.UTF_8);
        }
        response.sendRedirect(loginUrl);
        return false;
    }

    /**
     * 登录后要跳回的页面。
     * GET 请求用当前地址；POST 请求改用来源页面，避免跳回只有 POST 映射的地址而出现 405。
     * 找不到合适的来源页时返回 null，登录后按角色进入默认首页。
     */
    static String redirectTarget(HttpServletRequest request) {
        if ("GET".equalsIgnoreCase(request.getMethod())) {
            String target = request.getRequestURI();
            String query = request.getQueryString();
            return (query == null || query.isBlank()) ? target : target + "?" + query;
        }
        String referer = request.getHeader("Referer");
        if (referer == null || referer.isBlank()) {
            return null;
        }
        try {
            URI uri = new URI(referer);
            if (uri.getHost() != null && !uri.getHost().equalsIgnoreCase(request.getServerName())) {
                return null;
            }
            String path = uri.getPath();
            if (path == null || !path.startsWith(request.getContextPath() + "/")
                    || path.equals(request.getRequestURI())) {
                return null;
            }
            return uri.getQuery() == null ? path : path + "?" + uri.getQuery();
        } catch (URISyntaxException e) {
            return null;
        }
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


