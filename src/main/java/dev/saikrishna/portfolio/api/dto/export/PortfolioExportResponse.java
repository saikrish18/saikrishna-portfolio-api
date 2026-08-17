package dev.saikrishna.portfolio.api.dto.export;

import dev.saikrishna.portfolio.api.dto.aiexperience.AiExperienceResponse;
import dev.saikrishna.portfolio.api.dto.engineeringfocus.EngineeringFocusResponse;
import dev.saikrishna.portfolio.api.dto.experience.ExperienceResponse;
import dev.saikrishna.portfolio.api.dto.profile.ProfileResponse;
import dev.saikrishna.portfolio.api.dto.project.ProjectResponse;
import dev.saikrishna.portfolio.api.dto.skill.SkillResponse;
import dev.saikrishna.portfolio.api.dto.technology.TechnologyResponse;
import java.time.OffsetDateTime;
import java.util.List;

/**
 * Full content backup — every list is the admin (all-statuses) view, so drafts and archived
 * items round-trip too. Deliberately excludes `users`: no password hashes, no account data.
 */
public record PortfolioExportResponse(
    OffsetDateTime exportedAt,
    ProfileResponse profile,
    List<ProjectResponse> projects,
    List<TechnologyResponse> technologies,
    List<ExperienceResponse> experience,
    List<SkillResponse> skills,
    List<EngineeringFocusResponse> engineeringFocus,
    List<AiExperienceResponse> aiExperience
) {}
