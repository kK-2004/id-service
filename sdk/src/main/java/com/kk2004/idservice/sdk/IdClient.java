package com.kk2004.idservice.sdk;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.time.Duration;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;

public class IdClient {
    private final String endpoint;
    private final String appKey;
    private final String appSecret;
    private final String projectCode;
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final SecureRandom secureRandom = new SecureRandom();

    private IdClient(Builder builder) {
        this.endpoint = trimTrailingSlash(builder.endpoint);
        this.appKey = builder.appKey;
        this.appSecret = builder.appSecret;
        this.projectCode = builder.projectCode;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(builder.timeout)
                .build();
    }

    public static Builder builder() {
        return new Builder();
    }

    public long nextId(String bizTag) {
        return nextIds(bizTag, 1).get(0);
    }

    public List<Long> nextIds(String bizTag, int count) {
        try {
            String path = count == 1 ? "/api/sdk/id/next" : "/api/sdk/id/batch";
            String body = objectMapper.writeValueAsString(Map.of(
                    "projectCode", projectCode,
                    "bizTag", bizTag,
                    "count", count
            ));
            String timestamp = Long.toString(System.currentTimeMillis());
            String nonce = randomNonce();
            String canonical = "POST\n" + path + "\n" + timestamp + "\n" + nonce + "\n" + body;
            String signature = hmacSha256(appSecret, canonical);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(endpoint + path))
                    .timeout(Duration.ofSeconds(5))
                    .header("Content-Type", "application/json")
                    .header("X-App-Key", appKey)
                    .header("X-Timestamp", timestamp)
                    .header("X-Nonce", nonce)
                    .header("X-Signature", signature)
                    .POST(HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            JsonNode root = objectMapper.readTree(response.body());
            boolean success = root.path("success").asBoolean(false)
                    || root.path("code").asInt(-1) == 0
                    || root.path("code").asInt(-1) == 200;
            if (response.statusCode() >= 400 || !success) {
                throw new IdClientException(root.path("message").asText("发号失败"));
            }
            return objectMapper.readerForListOf(Long.class)
                    .readValue(root.path("data").path("ids"));
        } catch (IdClientException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new IdClientException("调用发号服务失败", ex);
        }
    }

    private String randomNonce() {
        byte[] value = new byte[16];
        secureRandom.nextBytes(value);
        return HexFormat.of().formatHex(value);
    }

    private String hmacSha256(String secret, String value) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        return HexFormat.of().formatHex(mac.doFinal(value.getBytes(StandardCharsets.UTF_8)));
    }

    private String trimTrailingSlash(String value) {
        if (value.endsWith("/")) {
            return value.substring(0, value.length() - 1);
        }
        return value;
    }

    public static class Builder {
        private String endpoint;
        private String appKey;
        private String appSecret;
        private String projectCode;
        private Duration timeout = Duration.ofSeconds(3);

        public Builder endpoint(String endpoint) {
            this.endpoint = endpoint;
            return this;
        }

        public Builder appKey(String appKey) {
            this.appKey = appKey;
            return this;
        }

        public Builder appSecret(String appSecret) {
            this.appSecret = appSecret;
            return this;
        }

        public Builder projectCode(String projectCode) {
            this.projectCode = projectCode;
            return this;
        }

        public Builder timeout(Duration timeout) {
            this.timeout = timeout;
            return this;
        }

        public IdClient build() {
            require(endpoint, "endpoint");
            require(appKey, "appKey");
            require(appSecret, "appSecret");
            require(projectCode, "projectCode");
            return new IdClient(this);
        }

        private void require(String value, String name) {
            if (value == null || value.isBlank()) {
                throw new IllegalArgumentException(name + " 不能为空");
            }
        }
    }
}
