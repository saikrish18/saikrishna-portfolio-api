package dev.saikrishna.portfolio.api.service;

import dev.saikrishna.portfolio.api.dto.export.PortfolioExportResponse;
import java.time.OffsetDateTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ExportService {

    private final ProfileService profileService;
    private final ProjectService projectService;
    private final TechnologyService technologyService;
    private final ExperienceService experienceService;
    private final SkillService skillService;
    private final EngineeringFocusService engineeringFocusService;
    private final AiExperienceService aiExperienceService;

    public ExportService(
        ProfileService profileService,
        ProjectService projectService,
        TechnologyService technologyService,
        ExperienceService experienceService,
        SkillService skillService,
        EngineeringFocusService engineeringFocusService,
        AiExperienceService aiExperienceService
    ) {
        this.profileService = profileService;
        this.projectService = projectService;
        this.technologyService = technologyService;
        this.experienceService = experienceService;
        this.skillService = skillService;
        this.engineeringFocusService = engineeringFocusService;
        this.aiExperienceService = aiExperienceService;
    }

    public PortfolioExportResponse export() {
        return new PortfolioExportResponse(
            OffsetDateTime.now(),
            profileService.get(),
            projectService.listAdmin(),
            technologyService.listAdmin(),
            experienceService.listAdmin(),
            skillService.listAdmin(),
            engineeringFocusService.listAdmin(),
            aiExperienceService.listAdmin()
        );
    }
}
