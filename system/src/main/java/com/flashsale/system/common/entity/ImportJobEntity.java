package com.flashsale.system.common.entity;

import com.flashsale.system.common.enums.JobStatus;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "import_jobs")
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ImportJobEntity extends BaseEntity{
    private String type;            // PRODUCT, CATEGORY

    private String format;          // EXCEL, CSV, JSON

    @Enumerated(EnumType.STRING)
    private JobStatus status;       // PENDING, PROCESSING, DONE, FAILED

    private String tempFilePath;    // file tạm chờ xử lý

    private Integer totalRecords;   // số record import thành công

    private Integer failedRecords;  // số record lỗi

    @Column(columnDefinition = "TEXT")
    private String errorMessage;    // chi tiết lỗi từng dòng

    @Column(name = "requested_by")
    private UUID requestedBy;}
