package com.kk2004.idservice.project;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ProjectRepository extends JpaRepository<IdProject, Long> {
    Optional<IdProject> findByProjectCode(String projectCode);

    boolean existsByProjectCode(String projectCode);
}
