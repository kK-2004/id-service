package com.kk2004.idservice.segment;

import com.kk2004.common.response.TransDTO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/projects/{projectCode}/segments")
public class SegmentController {
    private final SegmentService segmentService;

    public SegmentController(SegmentService segmentService) {
        this.segmentService = segmentService;
    }

    @GetMapping
    public TransDTO<List<SegmentAlloc>> list(@PathVariable String projectCode) {
        return TransDTO.success(segmentService.list(projectCode));
    }

    @PostMapping
    public TransDTO<SegmentAlloc> upsert(@PathVariable String projectCode,
                                            @Valid @RequestBody SegmentDtos.UpsertSegmentRequest request) {
        return TransDTO.success(segmentService.upsert(projectCode, request));
    }
}
