package dev.saikrishna.portfolio.api.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.saikrishna.portfolio.api.exception.ApiError;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

/** Returned when a valid, authenticated token lacks the required role (e.g. non-admin hitting /admin/**). */
@Component
public class RestAccessDeniedHandler implements AccessDeniedHandler {

    private final ObjectMapper objectMapper;

    public RestAccessDeniedHandler(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response, AccessDeniedException accessDeniedException)
        throws java.io.IOException {
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        var error = ApiError.of(403, "Forbidden", "You don't have permission to perform this action.", request.getRequestURI());
        objectMapper.writeValue(response.getWriter(), error);
    }
}
