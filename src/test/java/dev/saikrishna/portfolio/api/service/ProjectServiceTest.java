package dev.saikrishna.portfolio.api.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import dev.saikrishna.portfolio.api.dto.project.HighlightRequest;
import dev.saikrishna.portfolio.api.dto.project.ProjectRequest;
import dev.saikrishna.portfolio.api.dto.project.ProjectResponse;
import dev.saikrishna.portfolio.api.entity.ContentStatus;
import dev.saikrishna.portfolio.api.entity.Project;
import dev.saikrishna.portfolio.api.exception.DuplicateResourceException;
import dev.saikrishna.portfolio.api.exception.ResourceNotFoundException;
import dev.saikrishna.portfolio.api.mapper.ProjectMapper;
import dev.saikrishna.portfolio.api.repository.MediaRepository;
import dev.saikrishna.portfolio.api.repository.ProjectHighlightRepository;
import dev.saikrishna.portfolio.api.repository.ProjectImageRepository;
import dev.saikrishna.portfolio.api.repository.ProjectRepository;
import dev.saikrishna.portfolio.api.repository.TechnologyRepository;
import dev.saikrishna.portfolio.api.security.PreviewTokenService;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Pure unit tests: repositories and the mapper are mocked, so these run without a Spring
 * context or a database and exercise only ProjectService's own logic.
 */
@ExtendWith(MockitoExtension.class)
class ProjectServiceTest {

    @Mock private ProjectRepository projectRepository;
    @Mock private ProjectHighlightRepository projectHighlightRepository;
    @Mock private ProjectImageRepository projectImageRepository;
    @Mock private TechnologyRepository technologyRepository;
    @Mock private MediaRepository mediaRepository;
    @Mock private ProjectMapper projectMapper;
    @Mock private PreviewTokenService previewTokenService;

    private ProjectService projectService;

    @BeforeEach
    void setUp() {
        projectService = new ProjectService(
            projectRepository, projectHighlightRepository, projectImageRepository,
            technologyRepository, mediaRepository, projectMapper, previewTokenService);
    }

    private ProjectRequest requestWithSlug(String slug) {
        return new ProjectRequest(
            "Title", slug, "short", "long", "Company", "Role", null, null, "Type",
            List.of(), false, null, null, false, null, null, List.of(), null, List.of());
    }

    @Test
    void create_withDuplicateSlug_throwsAndNeverSaves() {
        when(projectRepository.existsBySlugIgnoreCase("taken-slug")).thenReturn(true);

        assertThatThrownBy(() -> projectService.create(requestWithSlug("taken-slug")))
            .isInstanceOf(DuplicateResourceException.class);

        verify(projectRepository, never()).save(any());
    }

    @Test
    void create_withNewSlug_savesAndReturnsMappedResponse() {
        when(projectRepository.existsBySlugIgnoreCase("new-slug")).thenReturn(false);
        var saved = new Project();
        when(projectRepository.save(any(Project.class))).thenReturn(saved);
        var expectedResponse = mockResponseFor(saved);
        when(projectMapper.toResponse(saved)).thenReturn(expectedResponse);

        var result = projectService.create(requestWithSlug("new-slug"));

        assertThat(result).isEqualTo(expectedResponse);
        verify(projectMapper).applyRequest(any(ProjectRequest.class), any(Project.class));
    }

    @Test
    void update_whenSlugUnchanged_doesNotTreatItAsADuplicate() {
        var existing = new Project();
        existing.setId(UUID.randomUUID());
        existing.setSlug("same-slug");
        when(projectRepository.findById(existing.getId())).thenReturn(Optional.of(existing));
        when(projectMapper.toResponse(existing)).thenReturn(mockResponseFor(existing));

        projectService.update(existing.getId(), requestWithSlug("same-slug"));

        verify(projectRepository, never()).existsBySlugIgnoreCase(any());
    }

    @Test
    void update_whenSlugChangesToOneAlreadyTaken_throws() {
        var existing = new Project();
        existing.setId(UUID.randomUUID());
        existing.setSlug("old-slug");
        when(projectRepository.findById(existing.getId())).thenReturn(Optional.of(existing));
        when(projectRepository.existsBySlugIgnoreCase("new-slug")).thenReturn(true);

        assertThatThrownBy(() -> projectService.update(existing.getId(), requestWithSlug("new-slug")))
            .isInstanceOf(DuplicateResourceException.class);
    }

    @Test
    void publish_setsStatusToPublished() {
        var project = new Project();
        project.setId(UUID.randomUUID());
        project.setStatus(ContentStatus.DRAFT);
        when(projectRepository.findById(project.getId())).thenReturn(Optional.of(project));
        when(projectMapper.toResponse(project)).thenReturn(mockResponseFor(project));

        projectService.publish(project.getId());

        assertThat(project.getStatus()).isEqualTo(ContentStatus.PUBLISHED);
    }

    @Test
    void unpublish_setsStatusBackToDraft() {
        var project = new Project();
        project.setId(UUID.randomUUID());
        project.setStatus(ContentStatus.PUBLISHED);
        when(projectRepository.findById(project.getId())).thenReturn(Optional.of(project));
        when(projectMapper.toResponse(project)).thenReturn(mockResponseFor(project));

        projectService.unpublish(project.getId());

        assertThat(project.getStatus()).isEqualTo(ContentStatus.DRAFT);
    }

    @Test
    void archive_setsStatusToArchived() {
        var project = new Project();
        project.setId(UUID.randomUUID());
        project.setStatus(ContentStatus.PUBLISHED);
        when(projectRepository.findById(project.getId())).thenReturn(Optional.of(project));

        projectService.archive(project.getId());

        assertThat(project.getStatus()).isEqualTo(ContentStatus.ARCHIVED);
    }

    @Test
    void feature_and_unfeature_toggleTheFlag() {
        var project = new Project();
        project.setId(UUID.randomUUID());
        project.setFeatured(false);
        when(projectRepository.findById(project.getId())).thenReturn(Optional.of(project));
        when(projectMapper.toResponse(project)).thenReturn(mockResponseFor(project));

        projectService.feature(project.getId());
        assertThat(project.isFeatured()).isTrue();

        projectService.unfeature(project.getId());
        assertThat(project.isFeatured()).isFalse();
    }

    @Test
    void archive_withUnknownId_throwsResourceNotFound() {
        var missingId = UUID.randomUUID();
        when(projectRepository.findById(missingId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> projectService.archive(missingId))
            .isInstanceOf(ResourceNotFoundException.class);
    }

    /**
     * Regression test for the merge-vs-persist bug: saving a new child through an
     * already-managed parent's collection would go through save() -> merge() and cascade a
     * *copy*, leaving the generated id null on the object we return. The fix persists the
     * child directly through its own repository instead of project.save() — this test locks
     * that in so nobody "simplifies" it back to project.save() and reintroduces the bug.
     */
    @Test
    void addHighlight_persistsThroughItsOwnRepository_notThroughProjectSave() {
        var project = new Project();
        project.setId(UUID.randomUUID());
        when(projectRepository.findById(project.getId())).thenReturn(Optional.of(project));

        projectService.addHighlight(project.getId(), new HighlightRequest("text", 0));

        verify(projectHighlightRepository).save(any());
        verify(projectRepository, never()).save(any());
    }

    @Test
    void create_withUnknownTechnologyId_throwsResourceNotFound() {
        when(projectRepository.existsBySlugIgnoreCase(any())).thenReturn(false);
        var unknownId = UUID.randomUUID();
        when(technologyRepository.findAllById(List.of(unknownId))).thenReturn(List.of());

        var request = new ProjectRequest(
            "Title", "slug", null, null, null, null, null, null, null,
            List.of(), false, null, null, false, null, null, List.of(), null, List.of(unknownId));

        assertThatThrownBy(() -> projectService.create(request))
            .isInstanceOf(ResourceNotFoundException.class);
    }

    private ProjectResponse mockResponseFor(Project project) {
        return new ProjectResponse(
            project.getId(), project.getTitle(), project.getSlug(), null, null, null, null,
            null, null, null, List.of(), project.isFeatured(), project.getStatus(), 0,
            null, null, false, null, List.of(), List.of(), List.of());
    }
}
