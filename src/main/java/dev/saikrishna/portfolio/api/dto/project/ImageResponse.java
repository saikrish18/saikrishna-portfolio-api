package dev.saikrishna.portfolio.api.dto.project;

import java.util.UUID;

public record ImageResponse(UUID id, String url, String altText, int displayOrder) {}
