package com.wn.interceptor;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.wn.utils.JWTUtil;
import com.wn.utils.ResponseEntity;
import com.wn.utils.TokenEnum;
import com.wn.mapper.UserMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AuthInterceptorHandler implements HandlerInterceptor {

    @Autowired
    private UserMapper userMapper;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        response.setContentType("application/json;charset=utf-8");
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) return true;
        if ("GET".equalsIgnoreCase(request.getMethod())
                && request.getRequestURI().matches(".*/api/post/[0-9]+")) return true;
        if ("GET".equalsIgnoreCase(request.getMethod())
                && request.getRequestURI().matches(".*/api/match/[0-9]+")) return true;

        // 1. 获取token（支持两种方式：token头 或 Authorization头）
        String token = request.getHeader("token");
        if (token == null || token.isEmpty()) {
            token = request.getHeader("Authorization");
            if (token != null && token.startsWith("Bearer ")) {
                token = token.substring(7);
            }
        }

        ObjectMapper mapper = new ObjectMapper();
        ResponseEntity resp = new ResponseEntity();

        // 2. 判断token是否有值
        if (token != null && !token.trim().isEmpty()) {
            // 3. 校验token
            TokenEnum tokenEnum = JWTUtil.verify(token);

            if (TokenEnum.TOKENSUCCESS == tokenEnum) {
                Long userId = JWTUtil.getUserId(token);
                com.wn.entity.User user = userId == null ? null : userMapper.findById(userId);
                if (user == null || !Integer.valueOf(1).equals(user.getStatus())) {
                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    resp.code(401).msg("账号不存在或已禁用");
                    response.getWriter().write(mapper.writeValueAsString(resp));
                    return false;
                }
                request.setAttribute("authenticatedUserId", user.getId());
                request.setAttribute("authenticatedRole", user.getRole());
                if (requiresAdmin(request) && !"admin".equals(user.getRole())) {
                    response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                    resp.code(403).msg("需要管理员权限");
                    response.getWriter().write(mapper.writeValueAsString(resp));
                    return false;
                }
                // 检查是否需要续期
                long time = JWTUtil.getTokenRemainingTime(token);
                if (time <= 60000) { // 剩余少于1分钟，刷新token
                    String newToken = JWTUtil.refresh(token);
                    if (newToken != null) {
                        response.setHeader("token", newToken);
                        response.setHeader("Access-Control-Expose-Headers", "token");
                    }
                }
                return true;
            } else if (TokenEnum.TOKENEXPIRE == tokenEnum) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                resp.code(401).msg("token已过期，请重新登录");
                String jsonStr = mapper.writeValueAsString(resp);
                response.getWriter().write(jsonStr);
                return false;
            } else {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                resp.code(401).msg("非法token");
                String jsonStr = mapper.writeValueAsString(resp);
                response.getWriter().write(jsonStr);
                return false;
            }
        }

        // 4. 未登录
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        resp.code(401).msg("未登录，请先登录");
        String jsonStr = mapper.writeValueAsString(resp);
        response.getWriter().write(jsonStr);
        return false;
    }

    private boolean requiresAdmin(HttpServletRequest request) {
        String path = request.getRequestURI();
        String context = request.getContextPath();
        return path.startsWith(context + "/api/admin/")
                || path.equals(context + "/api/user/list")
                || path.startsWith(context + "/api/user/status/")
                || path.startsWith(context + "/api/user/points/")
                || path.equals(context + "/api/activity/add")
                || path.equals(context + "/api/activity/update")
                || path.matches(".*/api/activity/[0-9]+")
                || path.equals(context + "/api/match/sync");
    }
}
