package com.flashsale.system.products.controller;

import com.flashsale.system.common.response.ApiResponse;
import com.flashsale.system.common.entity.ExportJobEntity;
import com.flashsale.system.common.entity.ImportJobEntity;
import com.flashsale.system.common.enums.ExportFormat;
import com.flashsale.system.common.helper.FileStorageHelper;
import com.flashsale.system.products.service.ProductImportAndExportService;
import com.flashsale.system.users.enity.UserEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.util.UUID;

@RestController
//@RequestMapping("/api/v1/admin/products")
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
//@PreAuthorize("hasRole('ADMIN')")
public class ProductExportAndImportController {
    private ProductImportAndExportService service;

    // Yêu cầu export → nhận jobId ngay
    @PostMapping("/export")
    public ResponseEntity<ApiResponse<UUID>> requestExport(
            @RequestParam(defaultValue = "EXCEL") ExportFormat format
    ) {
        UUID userId = getCurrentUserId();
        UUID jobId = service.requestExport(format, userId);
        return ResponseEntity.ok(ApiResponse.success(jobId));
    }

    // Check trạng thái export
    @GetMapping("/export/{jobId}")
    public ResponseEntity<ApiResponse<ExportJobEntity>> getExportStatus(
            @PathVariable UUID jobId
    ) {
        return ResponseEntity.ok(ApiResponse.success(service.getExportStatus(jobId)));
    }

    // Tải file khi DONE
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

    // Upload file import → nhận jobId ngay
    @PostMapping("/import")
    public ResponseEntity<ApiResponse<UUID>> requestImport(
            @RequestParam("file") MultipartFile file,
            @RequestParam(defaultValue = "EXCEL") ExportFormat format
    ) {
        String tempPath = FileStorageHelper.saveTempFile(file);
        UUID jobId = service.requestImport(tempPath, format, getCurrentUserId());
        return ResponseEntity.ok(ApiResponse.success(jobId));
    }

    // Check trạng thái import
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
        // TODO: lấy từ SecurityContextHolder
//        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
//        UserEntity user = (UserEntity) auth.getPrincipal();
//        return user.getId();
        return UUID.randomUUID();
    }

}
