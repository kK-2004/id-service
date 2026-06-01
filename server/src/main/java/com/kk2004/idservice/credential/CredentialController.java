package com.kk2004.idservice.credential;

import com.kk2004.common.response.TransDTO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/projects/{projectCode}/credentials")
public class CredentialController {
    private final CredentialService credentialService;

    public CredentialController(CredentialService credentialService) {
        this.credentialService = credentialService;
    }

    @GetMapping
    public TransDTO<List<ProjectCredential>> list(@PathVariable String projectCode) {
        return TransDTO.success(credentialService.list(projectCode));
    }

    @PostMapping
    public TransDTO<CredentialDtos.CreateCredentialResponse> create(
            @PathVariable String projectCode,
            @RequestBody CredentialDtos.CreateCredentialRequest request) {
        return TransDTO.success(credentialService.create(projectCode, request));
    }
}
