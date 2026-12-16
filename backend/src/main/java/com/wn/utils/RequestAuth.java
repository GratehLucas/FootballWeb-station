package com.wn.utils;
import jakarta.servlet.http.HttpServletRequest;
public final class RequestAuth {
    private RequestAuth() {}
    public static Long userId(HttpServletRequest request) {
        Object userId = request.getAttribute("authenticatedUserId");
        return userId instanceof Long ? (Long) userId : null;
    }
    public static String role(HttpServletRequest request) {
        Object role = request.getAttribute("authenticatedRole");
        return role instanceof String ? (String) role : null;
    }
    public static boolean isAdmin(HttpServletRequest request) {
        return "admin".equals(role(request));
    }
}
