package com.kk2004.idservice.segment;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public final class SegmentDtos {
    private SegmentDtos() {
    }

    public record UpsertSegmentRequest(
            @NotBlank(message = "业务标签不能为空") String bizTag,
            @Min(value = 0, message = "起始值不能小于 0") long initialValue,
            @Min(value = 1, message = "号段步长必须大于 0") int step
    ) {
    }
}
