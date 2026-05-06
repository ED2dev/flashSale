package com.flashsale.system.categories.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.flashsale.system.categories.entity.CategoryEntity;
import com.flashsale.system.categories.repository.CategoryRepository;
import com.flashsale.system.categories.service.impl.CategoryExportAndImporttServiceImpl;
import com.flashsale.system.common.entity.ExportJobEntity;
import com.flashsale.system.common.entity.ImportJobEntity;
import com.flashsale.system.common.enums.ExportFormat;
import com.flashsale.system.common.enums.JobStatus;
import com.flashsale.system.common.helper.CsvHelper;
import com.flashsale.system.common.helper.ExcelHelper;
import com.flashsale.system.common.helper.FileStorageHelper;
import com.flashsale.system.common.repository.ExportJobRepository;
import com.flashsale.system.common.repository.ImportJobRepository;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.FileInputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CategoryExportAndImportService implements CategoryExportAndImporttServiceImpl {

    private final CategoryRepository categoryRepo;
    private final ExportJobRepository exportJobRepo;
    private final ImportJobRepository importJobRepo;
    private final ObjectMapper objectMapper;

    private static final String TYPE = "CATEGORY";
    private static final String[] HEADERS = {
            "ID", "Name", "Slug", "Is Active", "Parent Name"
    };

    // ===================== EXPORT =====================

    @Override
    public UUID requestExport(ExportFormat format, UUID userId) {
        ExportJobEntity job = ExportJobEntity.builder()
                .type(TYPE)
                .format(format.name())
                .status(JobStatus.PENDING)
                .requestedBy(userId)
                .build();
        UUID jobId = exportJobRepo.save(job).getId();
        processExport(jobId, format);
        return jobId;
    }

    @Override
    @Async("importExportExecutor")
    public void processExport(UUID jobId, ExportFormat format) {
        ExportJobEntity job = exportJobRepo.findById(jobId).orElseThrow();
        try {
            job.setStatus(JobStatus.PROCESSING);
            exportJobRepo.save(job);

            List<CategoryEntity> categories = categoryRepo.findAll();
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String fileName = "categories_" + timestamp;
            ByteArrayInputStream stream;

            switch (format) {
                case CSV -> {
                    stream = CsvHelper.toCsv(categories, HEADERS, this::toCsvRow);
                    fileName += ".csv";
                }
                case JSON -> {
                    stream = new ByteArrayInputStream(objectMapper.writeValueAsBytes(categories));
                    fileName += ".json";
                }
                default -> {
                    stream = ExcelHelper.toExcel(categories, HEADERS, this::toRow);
                    fileName += ".xlsx";
                }
            }

            String filePath = FileStorageHelper.saveExportFile(stream, fileName);
            job.setFilePath(filePath);
            job.setFileName(fileName);
            job.setStatus(JobStatus.DONE);

        } catch (Exception e) {
            job.setStatus(JobStatus.FAILED);
            job.setErrorMessage(e.getMessage());
        }
        exportJobRepo.save(job);
    }

    @Override
    public ExportJobEntity getExportStatus(UUID jobId) {
        return exportJobRepo.findById(jobId)
                .orElseThrow(() -> new RuntimeException("Export job not found"));
    }

    @Override
    public ByteArrayInputStream downloadExport(UUID jobId) {
        ExportJobEntity job = exportJobRepo.findById(jobId)
                .orElseThrow(() -> new RuntimeException("Export job not found"));
        if (job.getStatus() != JobStatus.DONE) {
            throw new RuntimeException("File not ready yet, status: " + job.getStatus());
        }
        return FileStorageHelper.readFile(job.getFilePath());
    }

    // ===================== IMPORT =====================

    @Override
    public UUID requestImport(String tempFilePath, ExportFormat format, UUID userId) {
        ImportJobEntity job = ImportJobEntity.builder()
                .type(TYPE)
                .format(format.name())
                .status(JobStatus.PENDING)
                .tempFilePath(tempFilePath)
                .requestedBy(userId)
                .build();
        UUID jobId = importJobRepo.save(job).getId();
        processImport(jobId);
        return jobId;
    }

    @Override
    @Async("importExportExecutor")
    public void processImport(UUID jobId) {
        ImportJobEntity job = importJobRepo.findById(jobId).orElseThrow();
        try {
            job.setStatus(JobStatus.PROCESSING);
            importJobRepo.save(job);

            List<CategoryEntity> categories = new ArrayList<>();
            List<String> errors = new ArrayList<>();

            try (Workbook workbook = new XSSFWorkbook(new FileInputStream(job.getTempFilePath()))) {
                Sheet sheet = workbook.getSheetAt(0);

                for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                    var row = sheet.getRow(i);
                    if (row == null) continue;

                    try {
                        String name = ExcelHelper.getCellValue(row, 1);
                        String slug = ExcelHelper.getCellValue(row, 2);
                        String isActiveStr = ExcelHelper.getCellValue(row, 3);
                        String parentName = ExcelHelper.getCellValue(row, 4);

                        if (name.isBlank()) throw new IllegalArgumentException("name không được để trống");
                        if (slug.isBlank()) throw new IllegalArgumentException("slug không được để trống");

                        Boolean isActive = isActiveStr.isBlank() ? true : Boolean.parseBoolean(isActiveStr);

                        CategoryEntity parent = null;
                        if (!parentName.isBlank()) {
                            parent = categoryRepo.findByName(parentName)
                                    .orElseThrow(() -> new IllegalArgumentException("parent category '" + parentName + "' không tồn tại"));
                        }

                        CategoryEntity category = CategoryEntity.builder()
                                .name(name)
                                .slug(slug)
                                .isActive(isActive)
                                .parent(parent)
                                .build();

                        categories.add(category);

                    } catch (Exception e) {
                        errors.add("Dòng " + (i + 1) + ": " + e.getMessage());
                    }
                }
            }

            if (!errors.isEmpty()) {
                job.setStatus(JobStatus.FAILED);
                job.setFailedRecords(errors.size());
                job.setErrorMessage(String.join("\n", errors));
            } else {
                categoryRepo.saveAll(categories);
                job.setStatus(JobStatus.DONE);
                job.setTotalRecords(categories.size());
            }

        } catch (Exception e) {
            job.setStatus(JobStatus.FAILED);
            job.setErrorMessage(e.getMessage());
        }

        importJobRepo.save(job);
        FileStorageHelper.deleteTempFile(job.getTempFilePath());
    }

    @Override
    public ImportJobEntity getImportStatus(UUID jobId) {
        return importJobRepo.findById(jobId)
                .orElseThrow(() -> new RuntimeException("Import job not found"));
    }

    // ===================== MAPPER =====================

    @Override
    public Object[] toRow(CategoryEntity c) {
        return new Object[]{
                c.getId(),
                c.getName(),
                c.getSlug(),
                c.getIsActive(),
                c.getParent() != null ? c.getParent().getName() : ""
        };
    }

    @Override
    public String[] toCsvRow(CategoryEntity c) {
        return new String[]{
                String.valueOf(c.getId()),
                c.getName(),
                c.getSlug(),
                String.valueOf(c.getIsActive()),
                c.getParent() != null ? c.getParent().getName() : ""
        };
    }
}
