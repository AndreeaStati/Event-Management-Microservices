package com.tuiasi.pos.idmservice.security;

import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class AdminOnlyFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final TokenBlacklistService blacklist;

    public AdminOnlyFilter(JwtService jwtService, TokenBlacklistService blacklist) {
        this.jwtService = jwtService;
        this.blacklist = blacklist;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws ServletException, IOException {

        if ("OPTIONS".equalsIgnoreCase(req.getMethod())) {
            chain.doFilter(req, res);
            return;
        }

        String path = req.getRequestURI();

        if (!path.startsWith("/api/users")) {
            chain.doFilter(req, res);
            return;
        }
        res.setContentType("application/json");
        res.setCharacterEncoding("UTF-8");


        String auth = req.getHeader("Authorization");
        if (auth == null || !auth.startsWith("Bearer ")) {
            res.setStatus(401);
            res.getWriter().write("{\"error\":\"Missing Authorization\"}");
            return;
        }

        String token = auth.substring(7).trim();

        try {
            Claims c = jwtService.parseToken(token);

            if (blacklist.isBlacklisted(c.getId())) {
                res.setStatus(401);
                res.getWriter().write("{\"error\":\"Token blacklisted\"}");
                return;
            }

            String role = c.get("role", String.class);
            if (!"ADMIN".equals(role)) {
                res.setStatus(403);
                res.getWriter().write("{\"error\":\"Forbidden\"}");
                return;
            }

            chain.doFilter(req, res);
        } catch (Exception e) {
            res.setStatus(401);
            res.getWriter().write("{\"error\":\"Invalid token\"}");
        }
    }
}
