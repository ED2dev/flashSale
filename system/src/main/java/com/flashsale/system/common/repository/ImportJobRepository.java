package com.flashsale.system.common.repository;

import com.flashsale.system.common.enums.JobStatus;
import com.flashsale.system.common.entity.ImportJobEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ImportJobRepository extends JpaRepository<ImportJobEntity, UUID> {
    List<ImportJobEntity> findByRequestedByOrderByCreatedAtDesc(UUID requestedBy);
    List<ImportJobEntity> findByStatus(JobStatus status);
}
