package dev.saikrishna.portfolio.api.dto.aiexperience;

import java.util.UUID;

public record WorkflowStepResponse(UUID id, String label, String description, int displayOrder) {}
