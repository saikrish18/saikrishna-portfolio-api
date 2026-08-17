package dev.saikrishna.portfolio.api.mapper;

import dev.saikrishna.portfolio.api.dto.aiexperience.AiExperienceRequest;
import dev.saikrishna.portfolio.api.dto.aiexperience.AiExperienceResponse;
import dev.saikrishna.portfolio.api.dto.aiexperience.WorkflowStepResponse;
import dev.saikrishna.portfolio.api.entity.AiExperience;
import dev.saikrishna.portfolio.api.entity.AiExperienceWorkflowStep;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring", uses = { TechnologyMapper.class, ProjectMapper.class })
public interface AiExperienceMapper {

    AiExperienceResponse toResponse(AiExperience aiExperience);

    WorkflowStepResponse toWorkflowStepResponse(AiExperienceWorkflowStep step);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "displayOrder", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "project", ignore = true)
    @Mapping(target = "technologies", ignore = true)
    @Mapping(target = "workflowSteps", ignore = true)
    void applyRequest(AiExperienceRequest request, @MappingTarget AiExperience aiExperience);
}
