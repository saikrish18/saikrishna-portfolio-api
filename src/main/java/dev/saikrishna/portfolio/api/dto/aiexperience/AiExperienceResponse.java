package dev.saikrishna.portfolio.api.dto.aiexperience;

import dev.saikrishna.portfolio.api.dto.project.ProjectSummaryResponse;
import dev.saikrishna.portfolio.api.dto.technology.TechnologyResponse;
import dev.saikrishna.portfolio.api.entity.ContentStatus;
import java.util.List;
import java.util.UUID;

public record AiExperienceResponse(
    UUID id,
    String name,
    String description,
    String useCase,
    ProjectSummaryResponse project,
    int displayOrder,
    ContentStatus status,
    List<TechnologyResponse> technologies,
    List<WorkflowStepResponse> workflowSteps
) {}
