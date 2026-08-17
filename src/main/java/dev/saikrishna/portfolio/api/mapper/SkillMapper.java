package dev.saikrishna.portfolio.api.mapper;

import dev.saikrishna.portfolio.api.dto.skill.SkillRequest;
import dev.saikrishna.portfolio.api.dto.skill.SkillResponse;
import dev.saikrishna.portfolio.api.entity.Skill;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface SkillMapper {
    SkillResponse toResponse(Skill skill);
    void applyRequest(SkillRequest request, @MappingTarget Skill skill);
}
