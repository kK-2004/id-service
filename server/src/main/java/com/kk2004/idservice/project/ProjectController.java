package com.kk2004.idservice.project;

import com.kk2004.common.response.TransDTO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/projects")
public class ProjectController {
    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @GetMapping
    public TransDTO<List<IdProject>> list() {
        return TransDTO.success(projectService.list());
    }

    @PostMapping
    public TransDTO<IdProject> create(@Valid @RequestBody ProjectDtos.CreateProjectRequest request) {
        return TransDTO.success(projectService.create(request));
    }

    @PutMapping("/{projectCode}")
    public TransDTO<IdProject> update(@PathVariable String projectCode,
                                         @Valid @RequestBody ProjectDtos.UpdateProjectRequest request) {
        return TransDTO.success(projectService.update(projectCode, request));
    }
}
