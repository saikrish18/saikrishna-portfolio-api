package dev.saikrishna.portfolio.api.dto.media;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record PresignRequest(
    @NotBlank String fileName,
    @NotBlank String mimeType,
    @Positive long sizeBytes
) {}
