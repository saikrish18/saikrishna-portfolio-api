package dev.saikrishna.portfolio.api.dto.engineeringfocus;

import dev.saikrishna.portfolio.api.dto.technology.TechnologyResponse;
import dev.saikrishna.portfolio.api.entity.ContentStatus;
import java.util.List;
import java.util.UUID;

public record EngineeringFocusResponse(
    UUID id,
    String title,
    String description,
    String icon,
    boolean featured,
    int displayOrder,
    ContentStatus status,
    List<TechnologyResponse> technologies
) {}
