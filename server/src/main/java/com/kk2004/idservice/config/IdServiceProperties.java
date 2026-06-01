package com.kk2004.idservice.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "id-service")
public class IdServiceProperties {
    private final Admin admin = new Admin();
    private final Security security = new Security();

    public Admin getAdmin() {
        return admin;
    }

    public Security getSecurity() {
        return security;
    }

    public static class Admin {
        private String token = "dev-admin-token";

        public String getToken() {
            return token;
        }

        public void setToken(String token) {
            this.token = token;
        }
    }

    public static class Security {
        private String secretKey = "change-me-32-byte-local-dev-key!";
        private long timestampToleranceMillis = 300_000;

        public String getSecretKey() {
            return secretKey;
        }

        public void setSecretKey(String secretKey) {
            this.secretKey = secretKey;
        }

        public long getTimestampToleranceMillis() {
            return timestampToleranceMillis;
        }

        public void setTimestampToleranceMillis(long timestampToleranceMillis) {
            this.timestampToleranceMillis = timestampToleranceMillis;
        }
    }
}
