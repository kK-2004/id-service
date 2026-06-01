package com.kk2004.idservice.sdk;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

import java.util.List;

public final class SdkDtos {
    private SdkDtos() {
    }

    public record IdRequest(
            @NotBlank(message = "项目编码不能为空") String projectCode,
            @NotBlank(message = "业务标签不能为空") String bizTag,
            @Min(value = 1, message = "数量最少为 1") @Max(value = 1000, message = "数量最多为 1000") Integer count
    ) {
    }

    public record IdResponse(List<Long> ids) {
    }
}
