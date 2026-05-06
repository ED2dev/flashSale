package com.flashsale.system.categories.service.impl;

import com.flashsale.system.categories.entity.CategoryEntity;
import com.flashsale.system.common.entity.ExportJobEntity;
import com.flashsale.system.common.entity.ImportJobEntity;
import com.flashsale.system.common.enums.ExportFormat;

import java.io.ByteArrayInputStream;
import java.util.UUID;

public interface CategoryExportAndImporttServiceImpl {
    UUID requestExport(ExportFormat format, UUID userId);
    void processExport(UUID jobId, ExportFormat format);
    ExportJobEntity getExportStatus(UUID jobId);
    ByteArrayInputStream downloadExport(UUID jobId);
    UUID requestImport(String tempFilePath, ExportFormat format, UUID userId);
    void processImport(UUID jobId);
    ImportJobEntity getImportStatus(UUID jobId);
    Object[] toRow(CategoryEntity c);
    String[] toCsvRow(CategoryEntity c);

}
