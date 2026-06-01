package com.kk2004.idservice.project;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public final class ProjectDtos {
    private ProjectDtos() {
    }

    public record CreateProjectRequest(
            @NotBlank(message = "项目编码不能为空") String projectCode,
            @NotBlank(message = "项目名称不能为空") String projectName,
            String remark
    ) {
    }

    public record UpdateProjectRequest(
            @NotBlank(message = "项目名称不能为空") String projectName,
            @NotNull(message = "状态不能为空") ProjectStatus status,
            String remark
    ) {
    }
}
