package com.kk2004.idservice.credential;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "id_project_credential")
public class ProjectCredential {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "project_code", nullable = false, length = 64)
    private String projectCode;

    @Column(name = "app_key", nullable = false, unique = true, length = 128)
    private String appKey;

    @JsonIgnore
    @Column(name = "app_secret_encrypted", nullable = false, length = 1024)
    private String appSecretEncrypted;

    @Column(nullable = false, length = 32)
    private String status = "ENABLED";

    @Column(name = "ip_whitelist", length = 1024)
    private String ipWhitelist;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    public Long getId() {
        return id;
    }

    public String getProjectCode() {
        return projectCode;
    }

    public void setProjectCode(String projectCode) {
        this.projectCode = projectCode;
    }

    public String getAppKey() {
        return appKey;
    }

    public void setAppKey(String appKey) {
        this.appKey = appKey;
    }

    public String getAppSecretEncrypted() {
        return appSecretEncrypted;
    }

    public void setAppSecretEncrypted(String appSecretEncrypted) {
        this.appSecretEncrypted = appSecretEncrypted;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getIpWhitelist() {
        return ipWhitelist;
    }

    public void setIpWhitelist(String ipWhitelist) {
        this.ipWhitelist = ipWhitelist;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
