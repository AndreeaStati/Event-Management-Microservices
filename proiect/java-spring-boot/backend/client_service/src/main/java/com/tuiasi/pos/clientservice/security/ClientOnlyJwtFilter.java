package com.tuiasi.pos.clientservice.security;

import com.tuiasi.pos.clientservice.grpc.client.IdmGrpcClient;
import com.tuiasi.pos.idmproto.proto.ValidateTokenResponse;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class ClientOnlyJwtFilter extends OncePerRequestFilter {

    private final IdmGrpcClient idmGrpcClient;

    public ClientOnlyJwtFilter(IdmGrpcClient idmGrpcClient) {
        this.idmGrpcClient = idmGrpcClient;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {

        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            chain.doFilter(request, response);
            return;
        }

        String path = request.getRequestURI();

        if (!path.startsWith("/api/clients")) {
            chain.doFilter(request, response);
            return;
        }

        if (isPublic(path)) {
            chain.doFilter(request, response);
            return;
        }

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("{\"error\":\"Missing or invalid Authorization header\"}");
            return;
        }

        String token = authHeader.substring(7).trim();
        if (token.isEmpty()) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("{\"error\":\"Empty token\"}");
            return;
        }

        try {
            ValidateTokenResponse validation = idmGrpcClient.validateToken(token);

            if (!validation.getValid()) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.getWriter().write("{\"error\":\"" + safe(validation.getMessage(), "Invalid token") + "\"}");
                return;
            }

            String role = validation.getRole();
            if (!"CLIENT".equals(role)) {
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                response.getWriter().write("{\"error\":\"Forbidden: CLIENT role required\"}");
                return;
            }

            SecurityContextHolder.setUser(new AuthenticatedUser(validation.getUserId(), null, role));

            try {
                chain.doFilter(request, response);
            } finally {
                SecurityContextHolder.clear();
            }

        } catch (io.grpc.StatusRuntimeException grpcEx) {
            response.setStatus(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
            response.getWriter().write("{\"error\":\"IDM service unavailable\"}");
        }
    }

    private boolean isPublic(String path) {
        return path.startsWith("/v3/api-docs")
                || path.startsWith("/swagger-ui")
                || path.startsWith("/swagger-ui.html")
                || path.startsWith("/error")
                || path.startsWith("/actuator");
    }

    private String safe(String s, String fallback) {
        return (s == null || s.isBlank()) ? fallback : s.replace("\"", "\\\"");
    }
}
