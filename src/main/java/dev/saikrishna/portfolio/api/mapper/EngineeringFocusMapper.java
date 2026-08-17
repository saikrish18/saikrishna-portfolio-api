package dev.saikrishna.portfolio.api.mapper;

import dev.saikrishna.portfolio.api.dto.engineeringfocus.EngineeringFocusRequest;
import dev.saikrishna.portfolio.api.dto.engineeringfocus.EngineeringFocusResponse;
import dev.saikrishna.portfolio.api.entity.EngineeringFocus;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring", uses = TechnologyMapper.class)
public interface EngineeringFocusMapper {

    EngineeringFocusResponse toResponse(EngineeringFocus engineeringFocus);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "displayOrder", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "technologies", ignore = true)
    void applyRequest(EngineeringFocusRequest request, @MappingTarget EngineeringFocus engineeringFocus);
}
