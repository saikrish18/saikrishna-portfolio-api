package dev.saikrishna.portfolio.api.service;

import dev.saikrishna.portfolio.api.audit.Audited;
import dev.saikrishna.portfolio.api.dto.common.ReorderRequest;
import dev.saikrishna.portfolio.api.dto.experience.ExperienceRequest;
import dev.saikrishna.portfolio.api.dto.experience.ExperienceResponse;
import dev.saikrishna.portfolio.api.entity.ContentStatus;
import dev.saikrishna.portfolio.api.entity.Experience;
import dev.saikrishna.portfolio.api.entity.Project;
import dev.saikrishna.portfolio.api.exception.ResourceNotFoundException;
import dev.saikrishna.portfolio.api.mapper.ExperienceMapper;
import dev.saikrishna.portfolio.api.repository.ExperienceRepository;
import dev.saikrishna.portfolio.api.repository.ProjectRepository;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ExperienceService {

    private final ExperienceRepository experienceRepository;
    private final ProjectRepository projectRepository;
    private final ExperienceMapper experienceMapper;

    public ExperienceService(
        ExperienceRepository experienceRepository,
        ProjectRepository projectRepository,
        ExperienceMapper experienceMapper
    ) {
        this.experienceRepository = experienceRepository;
        this.projectRepository = projectRepository;
        this.experienceMapper = experienceMapper;
    }

    public List<ExperienceResponse> listPublic() {
        return experienceRepository.findAllByStatusOrderByDisplayOrderAsc(ContentStatus.PUBLISHED).stream()
            .map(experienceMapper::toResponse)
            .toList();
    }

    public List<ExperienceResponse> listAdmin() {
        return experienceRepository.findAllByOrderByDisplayOrderAsc().stream().map(experienceMapper::toResponse).toList();
    }

    public ExperienceResponse getAdmin(UUID id) {
        return experienceMapper.toResponse(findOrThrow(id));
    }

    @Transactional
    @Audited(action = "CREATE", entityType = "Experience")
    public ExperienceResponse create(ExperienceRequest request) {
        var entity = new Experience();
        experienceMapper.applyRequest(request, entity);
        entity.setProjects(resolveProjects(request.projectIds()));
        return experienceMapper.toResponse(experienceRepository.save(entity));
    }

    @Transactional
    @Audited(action = "UPDATE", entityType = "Experience")
    public ExperienceResponse update(UUID id, ExperienceRequest request) {
        var entity = findOrThrow(id);
        experienceMapper.applyRequest(request, entity);
        entity.setProjects(resolveProjects(request.projectIds()));
        return experienceMapper.toResponse(entity);
    }

    @Transactional
    @Audited(action = "PUBLISH", entityType = "Experience")
    public ExperienceResponse publish(UUID id) {
        var entity = findOrThrow(id);
        entity.setStatus(ContentStatus.PUBLISHED);
        return experienceMapper.toResponse(entity);
    }

    @Transactional
    @Audited(action = "UNPUBLISH", entityType = "Experience")
    public ExperienceResponse unpublish(UUID id) {
        var entity = findOrThrow(id);
        entity.setStatus(ContentStatus.DRAFT);
        return experienceMapper.toResponse(entity);
    }

    @Transactional
    @Audited(action = "ARCHIVE", entityType = "Experience")
    public void archive(UUID id) {
        findOrThrow(id).setStatus(ContentStatus.ARCHIVED);
    }

    @Transactional
    public void reorder(ReorderRequest request) {
        var orderedIds = request.orderedIds();
        for (int i = 0; i < orderedIds.size(); i++) {
            findOrThrow(orderedIds.get(i)).setDisplayOrder(i);
        }
    }

    private Set<Project> resolveProjects(List<UUID> projectIds) {
        if (projectIds == null || projectIds.isEmpty()) {
            return new LinkedHashSet<>();
        }
        var found = projectRepository.findAllById(projectIds);
        if (found.size() != projectIds.size()) {
            throw new ResourceNotFoundException("One or more project ids do not exist.");
        }
        return new LinkedHashSet<>(found);
    }

    private Experience findOrThrow(UUID id) {
        return experienceRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("No experience entry with id " + id));
    }
}
