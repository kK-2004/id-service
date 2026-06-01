package com.kk2004.idservice.auth;

import com.kk2004.common.response.TransDTO;
import com.kk2004.common.exception.BusinessException;
import com.kk2004.common.web.RequestContext;
import com.kk2004.idservice.config.IdServiceProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class AdminAuthFilter extends OncePerRequestFilter {
    private final IdServiceProperties properties;
    private final ObjectMapper objectMapper;

    public AdminAuthFilter(IdServiceProperties properties, ObjectMapper objectMapper) {
        this.properties = properties;
        this.objectMapper = objectMapper;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !request.getRequestURI().startsWith("/api/admin/");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String token = request.getHeader("X-Admin-Token");
        if (!properties.getAdmin().getToken().equals(token)) {
            writeUnauthorized(response, new BusinessException(401, "管理端未授权"));
            return;
        }
        filterChain.doFilter(request, response);
    }

    private void writeUnauthorized(HttpServletResponse response, BusinessException ex) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(objectMapper.writeValueAsString(TransDTO.failure(ex.getCode(), ex.getMessage())));
    }
}
