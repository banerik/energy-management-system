package ro.utcluj.ds.userservice.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@Order(1)
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String path = request.getRequestURI();
        String method = request.getMethod();

        // pre-flight requests
        if ("OPTIONS".equalsIgnoreCase(method)) {
            filterChain.doFilter(request, response);
            return;
        }

        // swagger and internal calls
        if (path.contains("/swagger-ui") || path.contains("/v3/api-docs") || path.contains("/internal/")) {
            filterChain.doFilter(request, response);
            return;
        }

        String authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            sendError(response, HttpServletResponse.SC_UNAUTHORIZED, "Missing or invalid authorization header.", path);
            return;
        }

        String token = authHeader.substring(7);
        if (!jwtUtil.validateToken(token)) {
            sendError(response, HttpServletResponse.SC_UNAUTHORIZED, "Token is invalid or expired.", path);
            return;
        }

        String role = jwtUtil.extractRole(token);
        request.setAttribute("authenticatedUserId", jwtUtil.extractUserId(token));
        request.setAttribute("authenticatedRole", role);

        // admin only for user management
        if (!"ADMIN".equalsIgnoreCase(role)) {
            sendError(response, HttpServletResponse.SC_FORBIDDEN, "Admin privileges are required for user management.", path);
            return;
        }

        filterChain.doFilter(request, response);
    }

    private void sendError(HttpServletResponse response, int status, String message, String path) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json");
        String code = status == 401 ? "UNAUTHORIZED" : "FORBIDDEN";
        String json = String.format("{\"timestamp\":\"%s\",\"path\":\"%s\",\"developerMessage\":\"%s\",\"errorCode\":\"%s\"}",
                java.time.LocalDateTime.now(), path, message, code);
        response.getWriter().write(json);
    }
}

