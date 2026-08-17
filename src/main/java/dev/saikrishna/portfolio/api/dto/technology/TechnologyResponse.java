package dev.saikrishna.portfolio.api.dto.technology;

import java.util.UUID;

public record TechnologyResponse(
    UUID id,
    String name,
    String category,
    String description,
    String icon,
    boolean featured,
    int displayOrder,
    boolean archived
) {}
