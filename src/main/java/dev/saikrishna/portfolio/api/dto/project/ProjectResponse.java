package dev.saikrishna.portfolio.api.dto.project;

import dev.saikrishna.portfolio.api.dto.technology.TechnologyResponse;
import dev.saikrishna.portfolio.api.entity.ContentStatus;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record ProjectResponse(
    UUID id,
    String title,
    String slug,
    String shortDescription,
    String description,
    String company,
    String role,
    LocalDate startDate,
    LocalDate endDate,
    String projectType,
    List<String> categories,
    boolean featured,
    ContentStatus status,
    int displayOrder,
    String liveUrl,
    String repositoryUrl,
    boolean isPrivate,
    CaseStudyResponse caseStudy,
    List<HighlightResponse> highlights,
    List<TechnologyResponse> technologies,
    List<ImageResponse> images
) {}
