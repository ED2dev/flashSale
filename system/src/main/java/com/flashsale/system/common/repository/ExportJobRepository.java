package com.flashsale.system.common.repository;

import com.flashsale.system.common.enums.JobStatus;
import com.flashsale.system.common.entity.ExportJobEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ExportJobRepository extends JpaRepository<ExportJobEntity, UUID> {
    List<ExportJobEntity> findByRequestedByOrderByCreatedAtDesc(UUID requestedBy);
    List<ExportJobEntity> findByStatus(JobStatus status);
}
