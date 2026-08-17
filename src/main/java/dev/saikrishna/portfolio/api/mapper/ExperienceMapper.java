package dev.saikrishna.portfolio.api.mapper;

import dev.saikrishna.portfolio.api.dto.experience.ExperienceRequest;
import dev.saikrishna.portfolio.api.dto.experience.ExperienceResponse;
import dev.saikrishna.portfolio.api.entity.Experience;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring", uses = ProjectMapper.class)
public interface ExperienceMapper {

    ExperienceResponse toResponse(Experience experience);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "displayOrder", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "projects", ignore = true)
    void applyRequest(ExperienceRequest request, @MappingTarget Experience experience);
}
