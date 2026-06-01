package com.kk2004.idservice.project;

import com.kk2004.common.exception.BusinessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProjectService {
    private final ProjectRepository projectRepository;

    public ProjectService(ProjectRepository projectRepository) {
        this.projectRepository = projectRepository;
    }

    public List<IdProject> list() {
        return projectRepository.findAll();
    }

    @Transactional
    public IdProject create(ProjectDtos.CreateProjectRequest request) {
        if (projectRepository.existsByProjectCode(request.projectCode())) {
            throw new BusinessException(400, "项目编码已存在");
        }
        IdProject project = new IdProject();
        project.setProjectCode(request.projectCode());
        project.setProjectName(request.projectName());
        project.setRemark(request.remark());
        return projectRepository.save(project);
    }

    @Transactional
    public IdProject update(String projectCode, ProjectDtos.UpdateProjectRequest request) {
        IdProject project = getEnabledOrAny(projectCode);
        project.setProjectName(request.projectName());
        project.setStatus(request.status());
        project.setRemark(request.remark());
        project.touch();
        return projectRepository.save(project);
    }

    public IdProject getEnabled(String projectCode) {
        IdProject project = getEnabledOrAny(projectCode);
        if (project.getStatus() != ProjectStatus.ENABLED) {
            throw new BusinessException(400, "项目已禁用");
        }
        return project;
    }

    public IdProject getEnabledOrAny(String projectCode) {
        return projectRepository.findByProjectCode(projectCode)
                .orElseThrow(() -> new BusinessException(404, "项目不存在"));
    }
}
