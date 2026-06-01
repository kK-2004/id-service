package com.kk2004.idservice.segment;

import com.kk2004.common.exception.BusinessException;
import com.kk2004.idservice.project.ProjectService;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class SegmentService {
    private final SegmentAllocRepository segmentAllocRepository;
    private final ProjectService projectService;
    private final TransactionTemplate transactionTemplate;
    private final ConcurrentMap<String, SegmentBuffer> buffers = new ConcurrentHashMap<>();

    public SegmentService(SegmentAllocRepository segmentAllocRepository,
                          ProjectService projectService,
                          TransactionTemplate transactionTemplate) {
        this.segmentAllocRepository = segmentAllocRepository;
        this.projectService = projectService;
        this.transactionTemplate = transactionTemplate;
    }

    public List<SegmentAlloc> list(String projectCode) {
        return segmentAllocRepository.findByProjectCode(projectCode);
    }

    @Transactional
    public SegmentAlloc upsert(String projectCode, SegmentDtos.UpsertSegmentRequest request) {
        projectService.getEnabledOrAny(projectCode);
        SegmentAlloc alloc = segmentAllocRepository.findByProjectCodeAndBizTag(projectCode, request.bizTag())
                .orElseGet(SegmentAlloc::new);
        alloc.setProjectCode(projectCode);
        alloc.setBizTag(request.bizTag());
        alloc.setMaxId(request.initialValue());
        alloc.setStep(request.step());
        alloc.touch();
        buffers.remove(key(projectCode, request.bizTag()));
        return segmentAllocRepository.save(alloc);
    }

    public long nextId(String projectCode, String bizTag) {
        return buffers.computeIfAbsent(key(projectCode, bizTag), ignored -> new SegmentBuffer())
                .next(() -> loadNextSegment(projectCode, bizTag));
    }

    private SegmentRange loadNextSegment(String projectCode, String bizTag) {
        for (int i = 0; i < 3; i++) {
            try {
                return transactionTemplate.execute(status -> doLoadNextSegment(projectCode, bizTag));
            } catch (ObjectOptimisticLockingFailureException ignored) {
                Thread.yield();
            }
        }
        throw new BusinessException(409, "号段竞争繁忙，请重试");
    }

    private SegmentRange doLoadNextSegment(String projectCode, String bizTag) {
        SegmentAlloc alloc = segmentAllocRepository.findByProjectCodeAndBizTag(projectCode, bizTag)
                .orElseThrow(() -> new BusinessException(404, "号段配置不存在"));
        long start = alloc.getMaxId() + 1;
        long end = alloc.getMaxId() + alloc.getStep();
        alloc.setMaxId(end);
        alloc.touch();
        segmentAllocRepository.saveAndFlush(alloc);
        return new SegmentRange(start, end);
    }

    private String key(String projectCode, String bizTag) {
        return projectCode + ":" + bizTag;
    }

    private record SegmentRange(long start, long end) {
    }

    private static final class SegmentBuffer {
        private final AtomicLong current = new AtomicLong(1);
        private volatile long max = 0;

        long next(SegmentLoader loader) {
            long value = current.getAndIncrement();
            if (value <= max) {
                return value;
            }
            synchronized (this) {
                value = current.getAndIncrement();
                if (value <= max) {
                    return value;
                }
                SegmentRange range = loader.load();
                current.set(range.start() + 1);
                max = range.end();
                return range.start();
            }
        }
    }

    @FunctionalInterface
    private interface SegmentLoader {
        SegmentRange load();
    }
}
