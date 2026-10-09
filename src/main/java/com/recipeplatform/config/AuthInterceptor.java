package com.recipeplatform.config;

import com.recipeplatform.model.User;
import com.recipeplatform.service.SettingService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Simple, viva-friendly authentication & authorization interceptor.
 * Protects admin endpoints and user dashboards using standard HttpSession.
 */
@Component
public class AuthInterceptor implements HandlerInterceptor {

    @Autowired
    private SettingService settingService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String uri = request.getRequestURI();
        HttpSession session = request.getSession();
        User loggedInUser = (User) session.getAttribute("loggedInUser");

        // 1. Maintenance Mode check (Admins can bypass maintenance mode)
        if (settingService.isMaintenanceMode()) {
            boolean isAllowedDuringMaintenance = uri.startsWith("/login") ||
                    uri.startsWith("/logout") ||
                    uri.startsWith("/maintenance") ||
                    uri.startsWith("/css/") ||
                    uri.startsWith("/js/") ||
                    uri.startsWith("/images/");

            if (!isAllowedDuringMaintenance) {
                if (loggedInUser == null || !loggedInUser.isAdmin()) {
                    response.sendRedirect(request.getContextPath() + "/maintenance");
                    return false;
                }
            }
        }

        // 2. Admin routes protection
        if (uri.startsWith("/admin")) {
            if (loggedInUser == null) {
                response.sendRedirect(request.getContextPath() + "/login?error=Admin login required");
                return false;
            }
            if (!loggedInUser.isAdmin()) {
                response.sendRedirect(request.getContextPath() + "/dashboard?error=Access denied. Admin rights required.");
                return false;
            }
        }

        // 3. User authenticated routes protection
        boolean isUserProtectedRoute = uri.equals("/dashboard") ||
                uri.startsWith("/share-recipe") ||
                uri.startsWith("/my-recipes") ||
                uri.startsWith("/profile") ||
                uri.startsWith("/recipes/edit/") ||
                uri.startsWith("/recipes/delete/") ||
                uri.startsWith("/recipes/rate") ||
                uri.startsWith("/recipes/comment");

        if (isUserProtectedRoute) {
            if (loggedInUser == null) {
                response.sendRedirect(request.getContextPath() + "/login?error=Please login to access this feature");
                return false;
            }
        }

        return true;
    }
}
