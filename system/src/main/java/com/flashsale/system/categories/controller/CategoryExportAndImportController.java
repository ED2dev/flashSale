package com.flashsale.system.categories.controller;

import com.flashsale.system.common.response.ApiResponse;
import com.flashsale.system.common.entity.ExportJobEntity;
import com.flashsale.system.common.entity.ImportJobEntity;
import com.flashsale.system.common.enums.ExportFormat;
import com.flashsale.system.common.helper.FileStorageHelper;
import com.flashsale.system.categories.service.CategoryExportAndImportService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.util.UUID;

@RestController
//@RequestMapping("/api/v1/admin/categories")
@RequestMapping("/api/v1/categories")
@RequiredArgsConstructor
//@PreAuthorize("hasRole('ADMIN')")
public class CategoryExportAndImportController {

    private final CategoryExportAndImportService service;

    @PostMapping("/export")
    public ResponseEntity<ApiResponse<UUID>> requestExport(
            @RequestParam(defaultValue = "EXCEL") ExportFormat format
    ) {
        UUID jobId = service.requestExport(format, getCurrentUserId());
        return ResponseEntity.ok(ApiResponse.success(jobId));
    }

    @GetMapping("/export/{jobId}")
    public ResponseEntity<ApiResponse<ExportJobEntity>> getExportStatus(
            @PathVariable UUID jobId
    ) {
        return ResponseEntity.ok(ApiResponse.success(service.getExportStatus(jobId)));
    }

    @GetMapping("/export/{jobId}/download")
    public ResponseEntity<Resource> downloadExport(@PathVariable UUID jobId) {
        ExportJobEntity job = service.getExportStatus(jobId);
        ByteArrayInputStream stream = service.downloadExport(jobId);

        String contentType = getContentType(job.getFormat());

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + job.getFileName())
                .contentType(MediaType.parseMediaType(contentType))
                .body(new InputStreamResource(stream));
    }

    @PostMapping("/import")
    public ResponseEntity<ApiResponse<UUID>> requestImport(
            @RequestParam("file") MultipartFile file,
            @RequestParam(defaultValue = "EXCEL") ExportFormat format
    ) {
        String tempPath = FileStorageHelper.saveTempFile(file);
        UUID jobId = service.requestImport(tempPath, format, getCurrentUserId());
        return ResponseEntity.ok(ApiResponse.success(jobId));
    }

    @GetMapping("/import/{jobId}")
    public ResponseEntity<ApiResponse<ImportJobEntity>> getImportStatus(
            @PathVariable UUID jobId
    ) {
        return ResponseEntity.ok(ApiResponse.success(service.getImportStatus(jobId)));
    }

    private String getContentType(String format) {
        return switch (format) {
            case "CSV" -> "text/csv";
            case "JSON" -> "application/json";
            default -> "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
        };
    }

    private UUID getCurrentUserId() {
        return UUID.randomUUID(); // TODO: lấy từ SecurityContextHolder
    }}
