package org.example.ordersystem.common.interceptor;

import org.example.ordersystem.common.annotation.RequireAdmin;
import org.example.ordersystem.common.annotation.RequireUser;
import org.example.ordersystem.common.constant.RoleConstant;
import org.example.ordersystem.common.exception.BusinessException;
import org.example.ordersystem.common.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.lang.reflect.Method;

/**
 * 认证拦截器
 */
@Component
public class AuthInterceptor implements HandlerInterceptor {

    @Autowired
    private JwtUtil jwtUtil;

    @Value("${jwt.header}")
    private String tokenHeader;

    @Value("${jwt.prefix}")
    private String tokenPrefix;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 如果不是映射到方法直接通过
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }

        HandlerMethod handlerMethod = (HandlerMethod) handler;
        Method method = handlerMethod.getMethod();
        Class<?> beanType = handlerMethod.getBeanType();

        // 检查是否需要用户认证（同时支持方法级和类级注解）
        RequireUser requireUser = method.getAnnotation(RequireUser.class);
        RequireAdmin requireAdmin = method.getAnnotation(RequireAdmin.class);
        if (requireUser == null) {
            requireUser = beanType.getAnnotation(RequireUser.class);
        }
        if (requireAdmin == null) {
            requireAdmin = beanType.getAnnotation(RequireAdmin.class);
        }

        // 如果不需要认证，直接通过
        if (requireUser == null && requireAdmin == null) {
            return true;
        }

        // 获取Token
        String token = request.getHeader(tokenHeader);
        if (token == null || !token.startsWith(tokenPrefix)) {
            throw new BusinessException(401, "未登录或Token无效");
        }

        token = token.substring(tokenPrefix.length()).trim();

        // 验证Token
        if (!jwtUtil.validateToken(token)) {
            throw new BusinessException(401, "Token已过期");
        }

        // 获取角色
        String role = jwtUtil.getRoleFromToken(token);

        // 检查角色权限
        if (requireAdmin != null && !RoleConstant.ROLE_ADMIN.equals(role)) {
            throw new BusinessException(403, "需要管理员权限");
        }

        if (requireUser != null && !RoleConstant.ROLE_USER.equals(role)) {
            throw new BusinessException(403, "需要用户权限");
        }

        // 将用户ID和角色存入request
        Long userId = jwtUtil.getUserIdFromToken(token);
        request.setAttribute("userId", userId);
        if (RoleConstant.ROLE_ADMIN.equals(role)) {
            request.setAttribute("adminId", userId);
        }
        request.setAttribute("role", role);

        return true;
    }
}
