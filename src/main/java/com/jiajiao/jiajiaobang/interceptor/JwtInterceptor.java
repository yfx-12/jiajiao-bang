package com.jiajiao.jiajiaobang.interceptor;

import com.jiajiao.jiajiaobang.utils.JwtUtils;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@Component
public class JwtInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String uri = request.getRequestURI();

        // 放行公开接口列表
        String[] publicUris = {
                "/api/user/login",
                "/api/user/register",
                "/api/demand/open",
                "/api/resume/all",
                "/api/dict/subjects",
                "/api/dict/grades"
        };
        for (String publicUri : publicUris) {
            if (uri.startsWith(publicUri)) {
                return true;
            }
        }

        // 获取请求头中的 Authorization
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            response.setStatus(401);
            response.setContentType("application/json");
            response.getWriter().write("{\"code\":401,\"message\":\"未登录或令牌无效\"}");
            return false;
        }

        String token = authHeader.substring(7);
        if (!JwtUtils.validateToken(token)) {
            response.setStatus(401);
            response.setContentType("application/json");
            response.getWriter().write("{\"code\":401,\"message\":\"令牌已过期或无效\"}");
            return false;
        }

        Integer userId = JwtUtils.getUserIdFromToken(token);
        Integer role = JwtUtils.getRoleFromToken(token);
        request.setAttribute("userId", userId);
        request.setAttribute("role", role);

        return true;
    }
}