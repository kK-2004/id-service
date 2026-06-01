package com.kk2004.idservice.generator;

import com.kk2004.common.exception.BusinessException;
import com.kk2004.idservice.project.ProjectService;
import com.kk2004.idservice.segment.SegmentService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class IdGeneratorService {
    private final ProjectService projectService;
    private final SegmentService segmentService;

    public IdGeneratorService(ProjectService projectService, SegmentService segmentService) {
        this.projectService = projectService;
        this.segmentService = segmentService;
    }

    public long nextId(String projectCode, String bizTag) {
        projectService.getEnabled(projectCode);
        return segmentService.nextId(projectCode, bizTag);
    }

    public List<Long> nextIds(String projectCode, String bizTag, int count) {
        if (count < 1 || count > 1000) {
            throw new BusinessException(400, "count 必须在 1 到 1000 之间");
        }
        List<Long> ids = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            ids.add(nextId(projectCode, bizTag));
        }
        return ids;
    }
}
