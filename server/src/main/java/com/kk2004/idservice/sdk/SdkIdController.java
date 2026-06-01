package com.kk2004.idservice.sdk;

import com.kk2004.common.response.TransDTO;
import com.kk2004.idservice.generator.IdGeneratorService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/sdk/id")
public class SdkIdController {
    private final IdGeneratorService idGeneratorService;

    public SdkIdController(IdGeneratorService idGeneratorService) {
        this.idGeneratorService = idGeneratorService;
    }

    @PostMapping("/next")
    public TransDTO<SdkDtos.IdResponse> next(@Valid @RequestBody SdkDtos.IdRequest request) {
        return TransDTO.success(new SdkDtos.IdResponse(List.of(
                idGeneratorService.nextId(request.projectCode(), request.bizTag())
        )));
    }

    @PostMapping("/batch")
    public TransDTO<SdkDtos.IdResponse> batch(@Valid @RequestBody SdkDtos.IdRequest request) {
        int count = request.count() == null ? 1 : request.count();
        return TransDTO.success(new SdkDtos.IdResponse(
                idGeneratorService.nextIds(request.projectCode(), request.bizTag(), count)
        ));
    }
}
