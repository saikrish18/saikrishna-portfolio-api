package dev.saikrishna.portfolio.api.mapper;

import dev.saikrishna.portfolio.api.dto.technology.TechnologyRequest;
import dev.saikrishna.portfolio.api.dto.technology.TechnologyResponse;
import dev.saikrishna.portfolio.api.entity.Technology;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface TechnologyMapper {

    TechnologyResponse toResponse(Technology technology);

    void applyRequest(TechnologyRequest request, @MappingTarget Technology technology);
}
