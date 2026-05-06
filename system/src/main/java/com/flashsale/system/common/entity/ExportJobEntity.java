package com.flashsale.system.common.entity;

import com.flashsale.system.common.enums.JobStatus;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "export_jobs")
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ExportJobEntity extends BaseEntity{
    private String type;           // PRODUCT, CATEGORY

    private String format;         // EXCEL, CSV, JSON

    @Enumerated(EnumType.STRING)
    private JobStatus status;      // PENDING, PROCESSING, DONE, FAILED

    private String filePath;       // đường dẫn file khi DONE

    private String fileName;       // tên file để download

    private String errorMessage;   // lỗi nếu FAILED

    @Column(name = "requested_by")
    private UUID requestedBy;
}
