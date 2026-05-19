package com.quantpro.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.quantpro.api.ApiResponse;
import com.quantpro.entity.User;
import com.quantpro.repo.UserRepository;
import com.quantpro.security.JwtService;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.core.annotation.Order;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * 除白名单路径外，校验 {@code Authorization: Bearer}，解析 JWT 后将当前 {@link com.quantpro.entity.User} 放入 request 属性供 {@link CurrentUser} 注入。
 */
@Component
@Order(0)
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {

    /** JWT 解析与签名校验。 */
    private final JwtService jwtService;
    /** 根据 token 中的 uid 加载用户。 */
    private final UserRepository userRepository;
    /** 写出 JSON 401 响应体。 */
    private final ObjectMapper objectMapper;

    /**
     * 公开路径无需 token；其余路径必须携带有效 Bearer 且用户 {@code is_active=true}。
     */
    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {

        // 浏览器跨域预检必须放行，否则 H5 端会表现为「网络异常」
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            filterChain.doFilter(request, response);
            return;
        }

        String path = request.getServletPath();

        if (isPublic(path)) {
            filterChain.doFilter(request, response);
            return;
        }

        String auth = request.getHeader("Authorization");
        if (auth == null || !auth.startsWith("Bearer ")) {
            writeUnauthorized(request, response, "token 无效或已过期");
            return;
        }
        String token = auth.substring(7).trim();
        String uid = jwtService.parseSubject(token);
        if (uid == null) {
            writeUnauthorized(request, response, "token 无效或已过期");
            return;
        }
        User user = userRepository.findByUidAndActiveTrue(uid).orElse(null);
        if (user == null) {
            writeUnauthorized(request, response, "用户不存在");
            return;
        }
        request.setAttribute(CurrentUserArgumentResolver.ATTR, user);
        filterChain.doFilter(request, response);
    }

    /** 无需 Bearer Token 的路径（注意已含 {@code server.servlet.context-path} 之后的 servletPath）。 */
    private static boolean isPublic(String path) {
        if ("/".equals(path) || "/health".equals(path)) {
            return true;
        }
        if (path.startsWith("/auth/")) {
            return true;
        }
        // 用户端公告列表无需登录
        return "/notices".equals(path);
    }

    /** 返回 HTTP 401 与统一 JSON 结构（附带 CORS 头，避免浏览器吞掉响应）。 */
    private void writeUnauthorized(HttpServletRequest request, HttpServletResponse response, String message)
            throws IOException {
        applyCorsHeaders(request, response);
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        objectMapper.writeValue(response.getWriter(), ApiResponse.fail(401, message));
    }

    /** 跨域场景下为错误响应补上 Origin，否则前端只能看到网络失败。 */
    private static void applyCorsHeaders(HttpServletRequest request, HttpServletResponse response) {
        String origin = request.getHeader("Origin");
        if (origin == null || origin.isEmpty()) {
            return;
        }
        response.setHeader("Access-Control-Allow-Origin", origin);
        response.setHeader("Access-Control-Allow-Credentials", "true");
        response.setHeader("Vary", "Origin");
    }
}
