package dev.saikrishna.portfolio.api.dto.audit;

import java.time.OffsetDateTime;
import java.util.UUID;

public record AuditLogResponse(
    UUID id,
    UUID userId,
    String userEmail,
    String action,
    String entityType,
    UUID entityId,
    OffsetDateTime createdAt
) {}
