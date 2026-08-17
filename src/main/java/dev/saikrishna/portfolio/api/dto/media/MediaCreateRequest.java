package dev.saikrishna.portfolio.api.dto.media;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

/** Registers a Media row after the browser has already PUT the file to storageKey. */
public record MediaCreateRequest(
    @NotBlank String fileName,
    @NotBlank String storageKey,
    @NotBlank String mimeType,
    @Positive long sizeBytes,
    String altText
) {}
