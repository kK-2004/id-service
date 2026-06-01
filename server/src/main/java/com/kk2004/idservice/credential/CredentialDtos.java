package com.kk2004.idservice.credential;

public final class CredentialDtos {
    private CredentialDtos() {
    }

    public record CreateCredentialRequest(String ipWhitelist) {
    }

    public record CreateCredentialResponse(String projectCode, String appKey, String appSecret) {
    }
}
