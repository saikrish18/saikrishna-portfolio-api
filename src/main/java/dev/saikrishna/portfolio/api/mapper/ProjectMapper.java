package dev.saikrishna.portfolio.api.mapper;

import dev.saikrishna.portfolio.api.dto.project.CaseStudyResponse;
import dev.saikrishna.portfolio.api.dto.project.HighlightResponse;
import dev.saikrishna.portfolio.api.dto.project.ImageResponse;
import dev.saikrishna.portfolio.api.dto.project.ProjectRequest;
import dev.saikrishna.portfolio.api.dto.project.ProjectResponse;
import dev.saikrishna.portfolio.api.dto.project.ProjectSummaryResponse;
import dev.saikrishna.portfolio.api.entity.Project;
import dev.saikrishna.portfolio.api.entity.ProjectHighlight;
import dev.saikrishna.portfolio.api.entity.ProjectImage;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring", uses = TechnologyMapper.class)
public interface ProjectMapper {

    @Mapping(target = "isPrivate", source = "privateProject")
    @Mapping(target = "caseStudy", expression = "java(toCaseStudy(project))")
    ProjectResponse toResponse(Project project);

    HighlightResponse toHighlightResponse(ProjectHighlight highlight);

    @Mapping(target = "url", source = "media.url")
    @Mapping(target = "altText", source = "media.altText")
    ImageResponse toImageResponse(ProjectImage image);

    ProjectSummaryResponse toSummary(Project project);

    @Mapping(target = "privateProject", source = "isPrivate")
    @Mapping(target = "categories", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "caseStudyKeyAreas", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "displayOrder", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "highlights", ignore = true)
    @Mapping(target = "technologies", ignore = true)
    @Mapping(target = "images", ignore = true)
    void applyRequest(ProjectRequest request, @MappingTarget Project project);

    default CaseStudyResponse toCaseStudy(Project project) {
        boolean hasCaseStudy = project.getCaseStudyChallenge() != null
            || project.getCaseStudyArchitectureNote() != null
            || project.getCaseStudyDiagramKey() != null
            || (project.getCaseStudyKeyAreas() != null && !project.getCaseStudyKeyAreas().isEmpty());

        if (!hasCaseStudy) {
            return null;
        }
        return new CaseStudyResponse(
            project.getCaseStudyChallenge(),
            project.getCaseStudyArchitectureNote(),
            project.getCaseStudyKeyAreas(),
            project.getCaseStudyDiagramKey()
        );
    }
}
