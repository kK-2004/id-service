package com.kk2004.idservice.credential;

import com.kk2004.idservice.auth.CryptoService;
import com.kk2004.idservice.project.ProjectService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.util.HexFormat;
import java.util.List;

@Service
public class CredentialService {
    private final ProjectCredentialRepository credentialRepository;
    private final ProjectService projectService;
    private final CryptoService cryptoService;
    private final SecureRandom secureRandom = new SecureRandom();

    public CredentialService(ProjectCredentialRepository credentialRepository,
                             ProjectService projectService,
                             CryptoService cryptoService) {
        this.credentialRepository = credentialRepository;
        this.projectService = projectService;
        this.cryptoService = cryptoService;
    }

    public List<ProjectCredential> list(String projectCode) {
        return credentialRepository.findByProjectCode(projectCode);
    }

    @Transactional
    public CredentialDtos.CreateCredentialResponse create(String projectCode, CredentialDtos.CreateCredentialRequest request) {
        projectService.getEnabledOrAny(projectCode);
        String appKey = "ak_" + randomHex(16);
        String appSecret = "sk_" + randomHex(32);

        ProjectCredential credential = new ProjectCredential();
        credential.setProjectCode(projectCode);
        credential.setAppKey(appKey);
        credential.setAppSecretEncrypted(cryptoService.encrypt(appSecret));
        credential.setIpWhitelist(request.ipWhitelist());
        credentialRepository.save(credential);

        return new CredentialDtos.CreateCredentialResponse(projectCode, appKey, appSecret);
    }

    private String randomHex(int bytes) {
        byte[] value = new byte[bytes];
        secureRandom.nextBytes(value);
        return HexFormat.of().formatHex(value);
    }
}
