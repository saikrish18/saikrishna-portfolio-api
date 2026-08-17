package dev.saikrishna.portfolio.api.service;

import dev.saikrishna.portfolio.api.audit.Audited;
import dev.saikrishna.portfolio.api.dto.common.ReorderRequest;
import dev.saikrishna.portfolio.api.dto.project.HighlightRequest;
import dev.saikrishna.portfolio.api.dto.project.HighlightResponse;
import dev.saikrishna.portfolio.api.dto.project.ImageRequest;
import dev.saikrishna.portfolio.api.dto.project.ImageResponse;
import dev.saikrishna.portfolio.api.dto.project.PreviewTokenResponse;
import dev.saikrishna.portfolio.api.dto.project.ProjectRequest;
import dev.saikrishna.portfolio.api.dto.project.ProjectResponse;
import dev.saikrishna.portfolio.api.entity.ContentStatus;
import dev.saikrishna.portfolio.api.entity.Project;
import dev.saikrishna.portfolio.api.entity.ProjectHighlight;
import dev.saikrishna.portfolio.api.entity.ProjectImage;
import dev.saikrishna.portfolio.api.entity.Technology;
import dev.saikrishna.portfolio.api.exception.DuplicateResourceException;
import dev.saikrishna.portfolio.api.exception.ResourceNotFoundException;
import dev.saikrishna.portfolio.api.mapper.ProjectMapper;
import dev.saikrishna.portfolio.api.repository.MediaRepository;
import dev.saikrishna.portfolio.api.repository.ProjectHighlightRepository;
import dev.saikrishna.portfolio.api.repository.ProjectImageRepository;
import dev.saikrishna.portfolio.api.repository.ProjectRepository;
import dev.saikrishna.portfolio.api.repository.TechnologyRepository;
import dev.saikrishna.portfolio.api.security.PreviewTokenService;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final ProjectHighlightRepository projectHighlightRepository;
    private final ProjectImageRepository projectImageRepository;
    private final TechnologyRepository technologyRepository;
    private final MediaRepository mediaRepository;
    private final ProjectMapper projectMapper;
    private final PreviewTokenService previewTokenService;

    public ProjectService(
        ProjectRepository projectRepository,
        ProjectHighlightRepository projectHighlightRepository,
        ProjectImageRepository projectImageRepository,
        TechnologyRepository technologyRepository,
        MediaRepository mediaRepository,
        ProjectMapper projectMapper,
        PreviewTokenService previewTokenService
    ) {
        this.projectRepository = projectRepository;
        this.projectHighlightRepository = projectHighlightRepository;
        this.projectImageRepository = projectImageRepository;
        this.technologyRepository = technologyRepository;
        this.mediaRepository = mediaRepository;
        this.projectMapper = projectMapper;
        this.previewTokenService = previewTokenService;
    }

    public List<ProjectResponse> listPublic(Boolean featured, String previewToken) {
        var projects = featured != null
            ? projectRepository.findAllByStatusAndFeaturedOrderByDisplayOrderAsc(ContentStatus.PUBLISHED, featured)
            : projectRepository.findAllByStatusOrderByDisplayOrderAsc(ContentStatus.PUBLISHED);
        var responses = new ArrayList<>(projects.stream().map(projectMapper::toResponse).toList());
        if (previewToken != null && !previewToken.isBlank()) {
            var previewId = previewTokenService.resolveProjectId(previewToken);
            if (previewId != null && responses.stream().noneMatch(p -> p.id().equals(previewId))) {
                projectRepository.findById(previewId).ifPresent(p -> responses.add(projectMapper.toResponse(p)));
            }
        }
        return responses;
    }

    @Transactional
    public PreviewTokenResponse generatePreviewToken(UUID id) {
        findOrThrow(id);
        var token = previewTokenService.issueForProject(id);
        return new PreviewTokenResponse(token, previewTokenService.expirationOf(token));
    }

    public ProjectResponse getPublicBySlug(String slug) {
        var project = projectRepository.findBySlugIgnoreCaseAndStatus(slug, ContentStatus.PUBLISHED)
            .orElseThrow(() -> new ResourceNotFoundException("No published project with slug " + slug));
        return projectMapper.toResponse(project);
    }

    public List<ProjectResponse> listAdmin() {
        return projectRepository.findAllByOrderByDisplayOrderAsc().stream().map(projectMapper::toResponse).toList();
    }

    public ProjectResponse getAdmin(UUID id) {
        return projectMapper.toResponse(findOrThrow(id));
    }

    @Transactional
    @Audited(action = "CREATE", entityType = "Project")
    public ProjectResponse create(ProjectRequest request) {
        if (projectRepository.existsBySlugIgnoreCase(request.slug())) {
            throw new DuplicateResourceException("A project with slug '" + request.slug() + "' already exists.");
        }
        var project = new Project();
        projectMapper.applyRequest(request, project);
        project.setTechnologies(resolveTechnologies(request.technologyIds()));
        return projectMapper.toResponse(projectRepository.save(project));
    }

    @Transactional
    @Audited(action = "UPDATE", entityType = "Project")
    public ProjectResponse update(UUID id, ProjectRequest request) {
        var project = findOrThrow(id);
        if (!project.getSlug().equalsIgnoreCase(request.slug())
            && projectRepository.existsBySlugIgnoreCase(request.slug())) {
            throw new DuplicateResourceException("A project with slug '" + request.slug() + "' already exists.");
        }
        projectMapper.applyRequest(request, project);
        project.setTechnologies(resolveTechnologies(request.technologyIds()));
        return projectMapper.toResponse(project);
    }

    @Transactional
    @Audited(action = "PUBLISH", entityType = "Project")
    public ProjectResponse publish(UUID id) {
        var project = findOrThrow(id);
        project.setStatus(ContentStatus.PUBLISHED);
        return projectMapper.toResponse(project);
    }

    @Transactional
    @Audited(action = "UNPUBLISH", entityType = "Project")
    public ProjectResponse unpublish(UUID id) {
        var project = findOrThrow(id);
        project.setStatus(ContentStatus.DRAFT);
        return projectMapper.toResponse(project);
    }

    @Transactional
    @Audited(action = "ARCHIVE", entityType = "Project")
    public void archive(UUID id) {
        findOrThrow(id).setStatus(ContentStatus.ARCHIVED);
    }

    @Transactional
    @Audited(action = "FEATURE", entityType = "Project")
    public ProjectResponse feature(UUID id) {
        var project = findOrThrow(id);
        project.setFeatured(true);
        return projectMapper.toResponse(project);
    }

    @Transactional
    @Audited(action = "UNFEATURE", entityType = "Project")
    public ProjectResponse unfeature(UUID id) {
        var project = findOrThrow(id);
        project.setFeatured(false);
        return projectMapper.toResponse(project);
    }

    @Transactional
    public void reorder(ReorderRequest request) {
        var orderedIds = request.orderedIds();
        for (int i = 0; i < orderedIds.size(); i++) {
            findOrThrow(orderedIds.get(i)).setDisplayOrder(i);
        }
    }

    @Transactional
    public HighlightResponse addHighlight(UUID projectId, HighlightRequest request) {
        var project = findOrThrow(projectId);
        var highlight = new ProjectHighlight();
        highlight.setText(request.text());
        highlight.setDisplayOrder(request.displayOrder());
        project.addHighlight(highlight);
        // Saving via the parent (already-managed, so save() calls merge()) cascades a *copy*
        // of a new child entity rather than mutating this exact instance in place — the DB
        // row gets a correct id, but this `highlight` reference never sees it. Persisting it
        // directly through its own repository calls persist() instead, which does mutate
        // this instance in place, so the generated UUID actually lands on it before we return.
        projectHighlightRepository.save(highlight);
        return projectMapper.toHighlightResponse(highlight);
    }

    @Transactional
    public HighlightResponse updateHighlight(UUID projectId, UUID highlightId, HighlightRequest request) {
        var highlight = findHighlightOrThrow(projectId, highlightId);
        highlight.setText(request.text());
        highlight.setDisplayOrder(request.displayOrder());
        return projectMapper.toHighlightResponse(highlight);
    }

    @Transactional
    public void deleteHighlight(UUID projectId, UUID highlightId) {
        var project = findOrThrow(projectId);
        var highlight = findHighlightOrThrow(projectId, highlightId);
        project.removeHighlight(highlight);
    }

    private ProjectHighlight findHighlightOrThrow(UUID projectId, UUID highlightId) {
        var project = findOrThrow(projectId);
        return project.getHighlights().stream()
            .filter(h -> h.getId().equals(highlightId))
            .findFirst()
            .orElseThrow(() -> new ResourceNotFoundException(
                "No highlight " + highlightId + " on project " + projectId));
    }

    @Transactional
    public ImageResponse addImage(UUID projectId, ImageRequest request) {
        var project = findOrThrow(projectId);
        var media = mediaRepository.findById(request.mediaId())
            .orElseThrow(() -> new ResourceNotFoundException("No media with id " + request.mediaId()));
        var image = new ProjectImage();
        image.setMedia(media);
        image.setDisplayOrder(request.displayOrder());
        project.addImage(image);
        // Same reasoning as addHighlight: persist directly through its own repository so the
        // generated id lands on this exact instance instead of a merge-cascaded copy.
        projectImageRepository.save(image);
        return projectMapper.toImageResponse(image);
    }

    @Transactional
    public void deleteImage(UUID projectId, UUID imageId) {
        var project = findOrThrow(projectId);
        var image = findImageOrThrow(projectId, imageId);
        project.removeImage(image);
    }

    private ProjectImage findImageOrThrow(UUID projectId, UUID imageId) {
        var project = findOrThrow(projectId);
        return project.getImages().stream()
            .filter(i -> i.getId().equals(imageId))
            .findFirst()
            .orElseThrow(() -> new ResourceNotFoundException("No image " + imageId + " on project " + projectId));
    }

    private Set<Technology> resolveTechnologies(List<UUID> technologyIds) {
        if (technologyIds == null || technologyIds.isEmpty()) {
            return new LinkedHashSet<>();
        }
        var found = technologyRepository.findAllById(technologyIds);
        if (found.size() != technologyIds.size()) {
            throw new ResourceNotFoundException("One or more technology ids do not exist.");
        }
        return new LinkedHashSet<>(found);
    }

    private Project findOrThrow(UUID id) {
        return projectRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("No project with id " + id));
    }
}
