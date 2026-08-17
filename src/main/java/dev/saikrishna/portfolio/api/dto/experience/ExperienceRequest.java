package dev.saikrishna.portfolio.api.dto.experience;

import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record ExperienceRequest(
    @NotBlank String company,
    @NotBlank String jobTitle,
    LocalDate startDate,
    LocalDate endDate,
    boolean current,
    String location,
    String description,
    List<UUID> projectIds
) {}
