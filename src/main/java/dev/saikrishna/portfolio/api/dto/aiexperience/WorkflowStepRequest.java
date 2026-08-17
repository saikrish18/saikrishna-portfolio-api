package dev.saikrishna.portfolio.api.dto.aiexperience;

import jakarta.validation.constraints.NotBlank;

public record WorkflowStepRequest(@NotBlank String label, @NotBlank String description, int displayOrder) {}
