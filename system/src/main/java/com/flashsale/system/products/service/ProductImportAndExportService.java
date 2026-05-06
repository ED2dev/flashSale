package com.flashsale.system.products.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.flashsale.system.categories.entity.CategoryEntity;
import com.flashsale.system.categories.repository.CategoryRepository;
import com.flashsale.system.common.entity.ExportJobEntity;
import com.flashsale.system.common.entity.ImportJobEntity;
import com.flashsale.system.common.enums.ExportFormat;
import com.flashsale.system.common.enums.JobStatus;
import com.flashsale.system.common.helper.CsvHelper;
import com.flashsale.system.common.helper.ExcelHelper;
import com.flashsale.system.common.helper.FileStorageHelper;
import com.flashsale.system.common.repository.ExportJobRepository;
import com.flashsale.system.common.repository.ImportJobRepository;
import com.flashsale.system.products.entity.ProductEntity;
import com.flashsale.system.products.repository.ProductRepository;
import com.flashsale.system.products.service.impl.ProductImportAndExportServiceImpl;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.FileInputStream;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProductImportAndExportService implements ProductImportAndExportServiceImpl {

    private final ProductRepository productRepo;
    private final CategoryRepository categoryRepo;
    private final ExportJobRepository exportJobRepo;
    private final ImportJobRepository importJobRepo;
    private final ObjectMapper objectMapper;

    private static final String TYPE = "PRODUCT";
    private static final String[] HEADERS = {
            "ID", "Name", "Slug", "Description",
            "Original Price", "Stock Quantity", "Thumbnail URL",
            "Is Active", "Version", "Category Name"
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

            List<ProductEntity> products = productRepo.findAll();
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String fileName = "products_" + timestamp;
            ByteArrayInputStream stream;

            switch (format) {
                case CSV -> {
                    stream = CsvHelper.toCsv(products, HEADERS, this::toCsvRow);
                    fileName += ".csv";
                }
                case JSON -> {
                    stream = new ByteArrayInputStream(objectMapper.writeValueAsBytes(products));
                    fileName += ".json";
                }
                default -> {
                    stream = ExcelHelper.toExcel(products, HEADERS, this::toRow);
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

            List<ProductEntity> products = new ArrayList<>();
            List<String> errors = new ArrayList<>();

            try (Workbook workbook = new XSSFWorkbook(new FileInputStream(job.getTempFilePath()))) {
                Sheet sheet = workbook.getSheetAt(0);

                for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                    var row = sheet.getRow(i);
                    if (row == null) continue;

                    try {
                        String name = ExcelHelper.getCellValue(row, 1);
                        String slug = ExcelHelper.getCellValue(row, 2);
                        String description = ExcelHelper.getCellValue(row, 3);
                        String priceStr = ExcelHelper.getCellValue(row, 4);
                        String stockStr = ExcelHelper.getCellValue(row, 5);
                        String thumbnailUrl = ExcelHelper.getCellValue(row, 6);
                        String isActiveStr = ExcelHelper.getCellValue(row, 7);
                        String versionStr = ExcelHelper.getCellValue(row, 8);
                        String categoryName = ExcelHelper.getCellValue(row, 9);

                        // validate bắt buộc
                        if (name.isBlank()) throw new IllegalArgumentException("name không được để trống");
                        if (priceStr.isBlank()) throw new IllegalArgumentException("giá không được để trống");
                        if (stockStr.isBlank()) throw new IllegalArgumentException("số lượng không được để trống");

                        BigDecimal price = new BigDecimal(priceStr);
                        Integer stock = Integer.parseInt(stockStr);
                        Long version = versionStr.isBlank() ? 0L : Long.parseLong(versionStr);
                        Boolean isActive = isActiveStr.isBlank() ? true : Boolean.parseBoolean(isActiveStr);

                        CategoryEntity category = categoryRepo.findByName(categoryName)
                                .orElseThrow(() -> new IllegalArgumentException("category '" + categoryName + "' không tồn tại"));

                        ProductEntity product = ProductEntity.create(
                                name, slug, description, price, stock,
                                thumbnailUrl, isActive, version, category
                        );
                        products.add(product);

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
                productRepo.saveAll(products);
                job.setStatus(JobStatus.DONE);
                job.setTotalRecords(products.size());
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
    public Object[] toRow(ProductEntity p) {
        return new Object[]{
                p.getId(),
                p.getName(),
                p.getSlug(),
                p.getDescription(),
                p.getOriginalPrice(),
                p.getStockQuantity(),
                p.getThumbnailUrl(),
                p.getIsActive(),
                p.getVersion(),
                p.getCategory() != null ? p.getCategory().getName() : ""
        };
    }

    @Override
    public String[] toCsvRow(ProductEntity p) {
        return new String[]{
                String.valueOf(p.getId()),
                p.getName(),
                p.getSlug(),
                p.getDescription() != null ? p.getDescription() : "",
                String.valueOf(p.getOriginalPrice()),
                String.valueOf(p.getStockQuantity()),
                p.getThumbnailUrl() != null ? p.getThumbnailUrl() : "",
                String.valueOf(p.getIsActive()),
                String.valueOf(p.getVersion()),
                p.getCategory() != null ? p.getCategory().getName() : ""
        };
    }
}
