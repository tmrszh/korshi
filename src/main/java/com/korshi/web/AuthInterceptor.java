package com.korshi.web;

import com.korshi.model.User;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.servlet.HandlerInterceptor;

/** Redirects unauthenticated users to the login page for protected paths. */
public class AuthInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        HttpSession session = request.getSession(false);
        User currentUser = session == null ? null : (User) session.getAttribute(SessionKeys.CURRENT_USER);
        if (currentUser == null) {
            response.sendRedirect(request.getContextPath() + "/auth/login");
            return false;
        }
        if (request.getRequestURI().contains("/admin/") && currentUser.getRole() != com.korshi.model.enums.Role.ADMIN) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return false;
        }
        return true;
    }
}
