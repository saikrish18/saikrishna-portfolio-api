package dev.saikrishna.portfolio.api.dto.common;

import jakarta.validation.constraints.NotEmpty;
import java.util.List;
import java.util.UUID;

/** Shared by every entity's reorder endpoint: the new full ordering, as a list of ids. */
public record ReorderRequest(@NotEmpty List<UUID> orderedIds) {}
