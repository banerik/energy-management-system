package ro.utcluj.ds.deviceservice.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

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

        // swagger endpoints
        if (path.contains("/swagger-ui") || path.contains("/v3/api-docs")) {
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
        UUID userId = jwtUtil.extractUserId(token);
        request.setAttribute("authenticatedUserId", userId);
        request.setAttribute("authenticatedRole", role);

        // role checks
        if ("CLIENT".equalsIgnoreCase(role)) {
            // clients cannot modify devices
            if ("POST".equalsIgnoreCase(method) || "PUT".equalsIgnoreCase(method) || "DELETE".equalsIgnoreCase(method)) {
                sendError(response, HttpServletResponse.SC_FORBIDDEN, "Admin privileges are required for device modifications.", path);
                return;
            }

            // client can only view their own devices
            if (path.contains("/devices/user/")) {
                String requestedUserIdStr = path.substring(path.lastIndexOf("/") + 1);
                try {
                    UUID requestedUserId = UUID.fromString(requestedUserIdStr);
                    if (!requestedUserId.equals(userId)) {
                        sendError(response, HttpServletResponse.SC_FORBIDDEN, "Access to other accounts is restricted.", path);
                        return;
                    }
                } catch (IllegalArgumentException e) {
                    sendError(response, HttpServletResponse.SC_BAD_REQUEST, "Invalid user ID format supplied.", path);
                    return;
                }
            }
        }

        filterChain.doFilter(request, response);
    }

    private void sendError(HttpServletResponse response, int status, String message, String path) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json");
        String code = status == 401 ? "UNAUTHORIZED" : status == 403 ? "FORBIDDEN" : "BAD_REQUEST";
        String json = String.format("{\"timestamp\":\"%s\",\"path\":\"%s\",\"developerMessage\":\"%s\",\"errorCode\":\"%s\"}",
                java.time.LocalDateTime.now(), path, message, code);
        response.getWriter().write(json);
    }
}

