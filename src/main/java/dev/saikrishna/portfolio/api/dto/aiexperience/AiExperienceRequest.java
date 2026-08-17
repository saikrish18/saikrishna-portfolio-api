package dev.saikrishna.portfolio.api.dto.aiexperience;

import jakarta.validation.constraints.NotBlank;
import java.util.List;
import java.util.UUID;

public record AiExperienceRequest(
    @NotBlank String name,
    String description,
    String useCase,
    UUID projectId,
    List<UUID> technologyIds
) {}
