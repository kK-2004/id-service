package com.kk2004.idservice.credential;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProjectCredentialRepository extends JpaRepository<ProjectCredential, Long> {
    List<ProjectCredential> findByProjectCode(String projectCode);

    Optional<ProjectCredential> findByAppKey(String appKey);
}
