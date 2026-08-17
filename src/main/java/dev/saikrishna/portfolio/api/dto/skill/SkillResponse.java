package dev.saikrishna.portfolio.api.dto.skill;

import dev.saikrishna.portfolio.api.entity.ContentStatus;
import java.util.UUID;

public record SkillResponse(
    UUID id,
    String name,
    String category,
    String description,
    boolean featured,
    int displayOrder,
    ContentStatus status
) {}
