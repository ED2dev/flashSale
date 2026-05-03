package com.flashsale.system.global.entity;

import java.time.Instant;
import java.util.UUID;

public class BaseDTO {
    private UUID id;
    private Instant created_at;
    private Instant updated_at;
    private String created_by;
    private String updated_by;
}
