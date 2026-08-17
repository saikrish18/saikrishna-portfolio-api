package dev.saikrishna.portfolio.api.dto.technology;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TechnologyRequest(
    @NotBlank @Size(max = 100) String name,
    @NotBlank @Size(max = 100) String category,
    @Size(max = 500) String description,
    String icon,
    boolean featured,
    int displayOrder
) {}
