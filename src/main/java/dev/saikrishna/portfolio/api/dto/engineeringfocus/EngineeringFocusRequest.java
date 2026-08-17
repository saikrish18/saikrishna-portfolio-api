package dev.saikrishna.portfolio.api.dto.engineeringfocus;

import jakarta.validation.constraints.NotBlank;
import java.util.List;
import java.util.UUID;

public record EngineeringFocusRequest(
    @NotBlank String title,
    String description,
    String icon,
    boolean featured,
    List<UUID> technologyIds
) {}
