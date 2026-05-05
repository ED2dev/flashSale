package com.flashsale.system.global.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;
import java.util.UUID;

@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
public class BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)  // ✅ sửa từ IDENTITY
    private UUID id;

    @CreatedDate
    @Column(name = "created_at", updatable = false)  // ✅ thêm @Column
    private Instant createdAt;                        // ✅ đổi tên camelCase

    @LastModifiedDate
    @Column(name = "updated_at")                     // ✅ thêm @Column
    private Instant updatedAt;
}
