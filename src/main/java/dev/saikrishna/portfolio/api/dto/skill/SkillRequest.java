package dev.saikrishna.portfolio.api.dto.skill;

import jakarta.validation.constraints.NotBlank;

public record SkillRequest(
    @NotBlank String name,
    @NotBlank String category,
    String description,
    boolean featured,
    int displayOrder
) {}
