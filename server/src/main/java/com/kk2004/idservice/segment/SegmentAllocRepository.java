package com.kk2004.idservice.segment;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SegmentAllocRepository extends JpaRepository<SegmentAlloc, Long> {
    List<SegmentAlloc> findByProjectCode(String projectCode);

    Optional<SegmentAlloc> findByProjectCodeAndBizTag(String projectCode, String bizTag);
}
