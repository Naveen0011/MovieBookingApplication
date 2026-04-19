package com.example.demo.security.infrastructure.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * Returns a clean 401 JSON response instead of a redirect when unauthenticated.
 */
@Component
public class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint {

    @Override
    public void commence(HttpServletRequest request,
                         HttpServletResponse response,
                         AuthenticationException authException) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);

        // Use the original URI if Spring forwarded to /error internally
        String path = (String) request.getAttribute("jakarta.servlet.forward.request_uri");
        if (path == null) path = request.getRequestURI();

        response.getWriter().write("""
                {"error": "Unauthorized", "message": "%s", "path": "%s", "hint": "Use POST /api/auth/login to get a token, then add 'Authorization: Bearer <token>' header"}
                """.formatted(authException.getMessage(), path));
    }
}

