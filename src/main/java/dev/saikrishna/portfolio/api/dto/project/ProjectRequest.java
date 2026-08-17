package dev.saikrishna.portfolio.api.dto.project;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.hibernate.validator.constraints.URL;

public record ProjectRequest(
    @NotBlank String title,
    @NotBlank @Pattern(regexp = "^[a-z0-9]+(-[a-z0-9]+)*$", message = "must be lowercase letters, numbers, and hyphens only") String slug,
    String shortDescription,
    String description,
    String company,
    String role,
    LocalDate startDate,
    LocalDate endDate,
    String projectType,
    List<String> categories,
    boolean featured,
    @URL String liveUrl,
    @URL String repositoryUrl,
    boolean isPrivate,
    String caseStudyChallenge,
    String caseStudyArchitectureNote,
    List<String> caseStudyKeyAreas,
    String caseStudyDiagramKey,
    List<UUID> technologyIds
) {}
