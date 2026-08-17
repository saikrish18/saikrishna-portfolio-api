package dev.saikrishna.portfolio.api.dto.project;

import java.util.UUID;

public record HighlightResponse(UUID id, String text, int displayOrder) {}
