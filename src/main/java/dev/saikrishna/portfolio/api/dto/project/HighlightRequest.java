package dev.saikrishna.portfolio.api.dto.project;

import jakarta.validation.constraints.NotBlank;

public record HighlightRequest(@NotBlank String text, int displayOrder) {}
