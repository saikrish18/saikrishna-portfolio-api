package dev.saikrishna.portfolio.api.dto.experience;

import dev.saikrishna.portfolio.api.dto.project.ProjectSummaryResponse;
import dev.saikrishna.portfolio.api.entity.ContentStatus;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record ExperienceResponse(
    UUID id,
    String company,
    String jobTitle,
    LocalDate startDate,
    LocalDate endDate,
    boolean current,
    String location,
    String description,
    int displayOrder,
    ContentStatus status,
    List<ProjectSummaryResponse> projects
) {}
