package dev.saikrishna.portfolio.api.service;

import dev.saikrishna.portfolio.api.audit.Audited;
import dev.saikrishna.portfolio.api.dto.aiexperience.AiExperienceRequest;
import dev.saikrishna.portfolio.api.dto.aiexperience.AiExperienceResponse;
import dev.saikrishna.portfolio.api.dto.aiexperience.WorkflowStepRequest;
import dev.saikrishna.portfolio.api.dto.aiexperience.WorkflowStepResponse;
import dev.saikrishna.portfolio.api.dto.common.ReorderRequest;
import dev.saikrishna.portfolio.api.entity.AiExperience;
import dev.saikrishna.portfolio.api.entity.AiExperienceWorkflowStep;
import dev.saikrishna.portfolio.api.entity.ContentStatus;
import dev.saikrishna.portfolio.api.entity.Project;
import dev.saikrishna.portfolio.api.entity.Technology;
import dev.saikrishna.portfolio.api.exception.ResourceNotFoundException;
import dev.saikrishna.portfolio.api.mapper.AiExperienceMapper;
import dev.saikrishna.portfolio.api.repository.AiExperienceRepository;
import dev.saikrishna.portfolio.api.repository.AiExperienceWorkflowStepRepository;
import dev.saikrishna.portfolio.api.repository.ProjectRepository;
import dev.saikrishna.portfolio.api.repository.TechnologyRepository;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class AiExperienceService {

    private final AiExperienceRepository aiExperienceRepository;
    private final AiExperienceWorkflowStepRepository workflowStepRepository;
    private final TechnologyRepository technologyRepository;
    private final ProjectRepository projectRepository;
    private final AiExperienceMapper aiExperienceMapper;

    public AiExperienceService(
        AiExperienceRepository aiExperienceRepository,
        AiExperienceWorkflowStepRepository workflowStepRepository,
        TechnologyRepository technologyRepository,
        ProjectRepository projectRepository,
        AiExperienceMapper aiExperienceMapper
    ) {
        this.aiExperienceRepository = aiExperienceRepository;
        this.workflowStepRepository = workflowStepRepository;
        this.technologyRepository = technologyRepository;
        this.projectRepository = projectRepository;
        this.aiExperienceMapper = aiExperienceMapper;
    }

    public List<AiExperienceResponse> listPublic() {
        return aiExperienceRepository.findAllByStatusOrderByDisplayOrderAsc(ContentStatus.PUBLISHED).stream()
            .map(aiExperienceMapper::toResponse)
            .toList();
    }

    public List<AiExperienceResponse> listAdmin() {
        return aiExperienceRepository.findAllByOrderByDisplayOrderAsc().stream().map(aiExperienceMapper::toResponse).toList();
    }

    public AiExperienceResponse getAdmin(UUID id) {
        return aiExperienceMapper.toResponse(findOrThrow(id));
    }

    @Transactional
    @Audited(action = "CREATE", entityType = "AiExperience")
    public AiExperienceResponse create(AiExperienceRequest request) {
        var entity = new AiExperience();
        aiExperienceMapper.applyRequest(request, entity);
        entity.setProject(resolveProject(request.projectId()));
        entity.setTechnologies(resolveTechnologies(request.technologyIds()));
        return aiExperienceMapper.toResponse(aiExperienceRepository.save(entity));
    }

    @Transactional
    @Audited(action = "UPDATE", entityType = "AiExperience")
    public AiExperienceResponse update(UUID id, AiExperienceRequest request) {
        var entity = findOrThrow(id);
        aiExperienceMapper.applyRequest(request, entity);
        entity.setProject(resolveProject(request.projectId()));
        entity.setTechnologies(resolveTechnologies(request.technologyIds()));
        return aiExperienceMapper.toResponse(entity);
    }

    @Transactional
    @Audited(action = "PUBLISH", entityType = "AiExperience")
    public AiExperienceResponse publish(UUID id) {
        var entity = findOrThrow(id);
        entity.setStatus(ContentStatus.PUBLISHED);
        return aiExperienceMapper.toResponse(entity);
    }

    @Transactional
    @Audited(action = "UNPUBLISH", entityType = "AiExperience")
    public AiExperienceResponse unpublish(UUID id) {
        var entity = findOrThrow(id);
        entity.setStatus(ContentStatus.DRAFT);
        return aiExperienceMapper.toResponse(entity);
    }

    @Transactional
    @Audited(action = "ARCHIVE", entityType = "AiExperience")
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

    @Transactional
    public WorkflowStepResponse addWorkflowStep(UUID aiExperienceId, WorkflowStepRequest request) {
        var entity = findOrThrow(aiExperienceId);
        var step = new AiExperienceWorkflowStep();
        step.setLabel(request.label());
        step.setDescription(request.description());
        step.setDisplayOrder(request.displayOrder());
        entity.addWorkflowStep(step);
        // Persist directly through its own repository — saving via the already-managed parent
        // would go through merge(), which cascades a *copy* of a new child rather than mutating
        // this instance, leaving its generated id null (see the identical ProjectHighlight fix).
        workflowStepRepository.save(step);
        return aiExperienceMapper.toWorkflowStepResponse(step);
    }

    @Transactional
    public WorkflowStepResponse updateWorkflowStep(UUID aiExperienceId, UUID stepId, WorkflowStepRequest request) {
        var step = findWorkflowStepOrThrow(aiExperienceId, stepId);
        step.setLabel(request.label());
        step.setDescription(request.description());
        step.setDisplayOrder(request.displayOrder());
        return aiExperienceMapper.toWorkflowStepResponse(step);
    }

    @Transactional
    public void deleteWorkflowStep(UUID aiExperienceId, UUID stepId) {
        var entity = findOrThrow(aiExperienceId);
        var step = findWorkflowStepOrThrow(aiExperienceId, stepId);
        entity.removeWorkflowStep(step);
    }

    private AiExperienceWorkflowStep findWorkflowStepOrThrow(UUID aiExperienceId, UUID stepId) {
        var entity = findOrThrow(aiExperienceId);
        return entity.getWorkflowSteps().stream()
            .filter(s -> s.getId().equals(stepId))
            .findFirst()
            .orElseThrow(() -> new ResourceNotFoundException("No workflow step " + stepId + " on AI experience " + aiExperienceId));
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

    private Project resolveProject(UUID projectId) {
        if (projectId == null) {
            return null;
        }
        return projectRepository.findById(projectId)
            .orElseThrow(() -> new ResourceNotFoundException("No project with id " + projectId));
    }

    private AiExperience findOrThrow(UUID id) {
        return aiExperienceRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("No AI experience entry with id " + id));
    }
}
