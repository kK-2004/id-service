package com.kk2004.idservice.auth;

import com.kk2004.common.response.TransDTO;
import com.kk2004.common.exception.BusinessException;
import com.kk2004.idservice.config.IdServiceProperties;
import com.kk2004.idservice.credential.ProjectCredential;
import com.kk2004.idservice.credential.ProjectCredentialRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class SdkAuthFilter extends OncePerRequestFilter {
    private final ProjectCredentialRepository credentialRepository;
    private final CryptoService cryptoService;
    private final IdServiceProperties properties;
    private final ObjectMapper objectMapper;
    private final Map<String, Long> nonceCache = new ConcurrentHashMap<>();

    public SdkAuthFilter(ProjectCredentialRepository credentialRepository,
                         CryptoService cryptoService,
                         IdServiceProperties properties,
                         ObjectMapper objectMapper) {
        this.credentialRepository = credentialRepository;
        this.cryptoService = cryptoService;
        this.properties = properties;
        this.objectMapper = objectMapper;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !request.getRequestURI().startsWith("/api/sdk/");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        CachedBodyHttpServletRequest wrapped = new CachedBodyHttpServletRequest(request);
        try {
            verify(wrapped);
            filterChain.doFilter(wrapped, response);
        } catch (BusinessException ex) {
            writeUnauthorized(response, ex);
        }
    }

    private void verify(CachedBodyHttpServletRequest request) {
        String appKey = requireHeader(request, "X-App-Key");
        String timestamp = requireHeader(request, "X-Timestamp");
        String nonce = requireHeader(request, "X-Nonce");
        String signature = requireHeader(request, "X-Signature");

        long requestTime;
        try {
            requestTime = Long.parseLong(timestamp);
        } catch (NumberFormatException ex) {
            throw new BusinessException(401, "时间戳格式错误");
        }
        long now = Instant.now().toEpochMilli();
        long tolerance = properties.getSecurity().getTimestampToleranceMillis();
        if (Math.abs(now - requestTime) > tolerance) {
            throw new BusinessException(401, "请求已过期");
        }
        cleanupNonce(now - tolerance);
        String nonceKey = appKey + ":" + nonce;
        if (nonceCache.putIfAbsent(nonceKey, now) != null) {
            throw new BusinessException(401, "重复请求");
        }

        ProjectCredential credential = credentialRepository.findByAppKey(appKey)
                .orElseThrow(() -> new BusinessException(401, "无效 appKey"));
        if (!"ENABLED".equals(credential.getStatus())) {
            throw new BusinessException(401, "凭证已禁用");
        }

        String canonical = request.getMethod() + "\n"
                + request.getRequestURI() + "\n"
                + timestamp + "\n"
                + nonce + "\n"
                + projectScopedBody(request.bodyAsString(), credential.getProjectCode());
        String expected = cryptoService.hmacSha256(cryptoService.decrypt(credential.getAppSecretEncrypted()), canonical);
        if (!cryptoService.constantTimeEquals(expected, signature)) {
            throw new BusinessException(401, "签名错误");
        }
    }

    private String projectScopedBody(String body, String projectCode) {
        try {
            JsonNode node = objectMapper.readTree(body);
            String requestProjectCode = node.path("projectCode").asText();
            if (!projectCode.equals(requestProjectCode)) {
                throw new BusinessException(401, "凭证无权访问该项目");
            }
        } catch (BusinessException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new BusinessException(401, "请求体格式错误");
        }
        return body;
    }

    private void writeUnauthorized(HttpServletResponse response, BusinessException ex) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(objectMapper.writeValueAsString(TransDTO.failure(ex.getCode(), ex.getMessage())));
    }

    private String requireHeader(HttpServletRequest request, String name) {
        String value = request.getHeader(name);
        if (value == null || value.isBlank()) {
            throw new BusinessException(401, "缺少请求头 " + name);
        }
        return value;
    }

    private void cleanupNonce(long expireBefore) {
        nonceCache.entrySet().removeIf(entry -> entry.getValue() < expireBefore);
    }
}
