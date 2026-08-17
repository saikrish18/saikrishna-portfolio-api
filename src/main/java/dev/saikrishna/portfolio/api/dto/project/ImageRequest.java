package dev.saikrishna.portfolio.api.dto.project;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record ImageRequest(@NotNull UUID mediaId, int displayOrder) {}
