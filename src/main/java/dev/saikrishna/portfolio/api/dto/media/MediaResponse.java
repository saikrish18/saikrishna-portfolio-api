package dev.saikrishna.portfolio.api.dto.media;

import java.time.OffsetDateTime;
import java.util.UUID;

public record MediaResponse(
    UUID id,
    String fileName,
    String url,
    String mimeType,
    long sizeBytes,
    String altText,
    OffsetDateTime createdAt
) {}
