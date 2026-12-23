package edu.cju.pms.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import edu.cju.pms.common.AuthContext;
import edu.cju.pms.common.Result;
import edu.cju.pms.entity.sys.SysUser;
import edu.cju.pms.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AuthInterceptor implements HandlerInterceptor {
    private final AuthService authService;
    private final ObjectMapper objectMapper;

    public AuthInterceptor(AuthService authService, ObjectMapper objectMapper) {
        this.authService = authService;
        this.objectMapper = objectMapper;
    }

    @Override
    public boolean preHandle(HttpServletRequest req, HttpServletResponse resp, Object handler) throws Exception {
        if ("OPTIONS".equalsIgnoreCase(req.getMethod())) {
            return true;
        }
        String uri = req.getRequestURI();
        if (!uri.startsWith("/api/")
                || uri.equals("/api/health")
                || uri.equals("/api/auth/login")
                || uri.equals("/api/auth/logout")
                || uri.startsWith("/api/files/download/")) {
            return true;
        }
        String token = req.getHeader("X-Auth-Token");
        if (token == null || token.isBlank()) {
            String authHeader = req.getHeader("Authorization");
            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                token = authHeader.substring(7);
            }
        }
        SysUser user = authService.validateToken(token);
        if (user == null) {
            resp.setStatus(401);
            resp.setContentType("application/json;charset=UTF-8");
            resp.getWriter().write(objectMapper.writeValueAsString(Result.fail(401, "未登录或登录已过期，请重新登录")));
            return false;
        }
        AuthContext.set(user);
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest req, HttpServletResponse resp, Object handler, Exception ex) {
        AuthContext.clear();
    }
}
