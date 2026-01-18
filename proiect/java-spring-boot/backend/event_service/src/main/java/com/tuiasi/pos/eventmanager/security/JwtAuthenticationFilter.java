package com.tuiasi.pos.eventmanager.security;

import com.tuiasi.pos.eventmanager.grpc.client.IdmGrpcClient;
import com.tuiasi.pos.idmproto.proto.ValidateTokenResponse;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final IdmGrpcClient idmGrpcClient;

    public JwtAuthenticationFilter(IdmGrpcClient idmGrpcClient) {
        this.idmGrpcClient = idmGrpcClient;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String path = request.getRequestURI();
        String method = request.getMethod();

        if ("POST".equals(method) && path.equals("/api/auth/login")) {
            filterChain.doFilter(request, response);
            return;
        }

        if ("GET".equals(method) &&
                (path.startsWith("/api/event-manager/events") ||
                        path.startsWith("/api/event-manager/packets") ||
                        path.startsWith("/api/event-manager/event-packets"))) {
            filterChain.doFilter(request, response);
            return;
        }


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
                response.getWriter().write("{\"error\":\"" + validation.getMessage() + "\"}");
                return;
            }

            AuthenticatedUser user = new AuthenticatedUser(
                    validation.getUserId(),
                    null,
                    validation.getRole()
            );

            String role = validation.getRole();

            boolean isTicketWrite =
                    "PUT".equals(method) && path.startsWith("/api/event-manager/tickets/");

            if (isTicketWrite && !(role.equals("SERVICE") || role.equals("ADMIN"))) {
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                response.getWriter().write("{\"error\":\"Insufficient role\"}");
                return;
            }
            SecurityContextHolder.setUser(user);

            filterChain.doFilter(request, response);

        } catch (io.grpc.StatusRuntimeException grpcEx) {
            response.setStatus(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
            response.getWriter().write("{\"error\":\"IDM service unavailable\"}");

        } catch (Exception e) {
            e.printStackTrace(); // TEMP
            //response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            //response.getWriter().write("{\"error\":\"Authentication failed\"}");
            throw e;
        }
        finally {
            SecurityContextHolder.clear();
        }

    }
}