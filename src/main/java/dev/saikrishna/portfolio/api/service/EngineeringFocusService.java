package dev.saikrishna.portfolio.api.service;

import dev.saikrishna.portfolio.api.audit.Audited;
import dev.saikrishna.portfolio.api.dto.common.ReorderRequest;
import dev.saikrishna.portfolio.api.dto.engineeringfocus.EngineeringFocusRequest;
import dev.saikrishna.portfolio.api.dto.engineeringfocus.EngineeringFocusResponse;
import dev.saikrishna.portfolio.api.entity.ContentStatus;
import dev.saikrishna.portfolio.api.entity.EngineeringFocus;
import dev.saikrishna.portfolio.api.entity.Technology;
import dev.saikrishna.portfolio.api.exception.ResourceNotFoundException;
import dev.saikrishna.portfolio.api.mapper.EngineeringFocusMapper;
import dev.saikrishna.portfolio.api.repository.EngineeringFocusRepository;
import dev.saikrishna.portfolio.api.repository.TechnologyRepository;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class EngineeringFocusService {

    private final EngineeringFocusRepository engineeringFocusRepository;
    private final TechnologyRepository technologyRepository;
    private final EngineeringFocusMapper engineeringFocusMapper;

    public EngineeringFocusService(
        EngineeringFocusRepository engineeringFocusRepository,
        TechnologyRepository technologyRepository,
        EngineeringFocusMapper engineeringFocusMapper
    ) {
        this.engineeringFocusRepository = engineeringFocusRepository;
        this.technologyRepository = technologyRepository;
        this.engineeringFocusMapper = engineeringFocusMapper;
    }

    public List<EngineeringFocusResponse> listPublic() {
        return engineeringFocusRepository.findAllByStatusOrderByDisplayOrderAsc(ContentStatus.PUBLISHED).stream()
            .map(engineeringFocusMapper::toResponse)
            .toList();
    }

    public List<EngineeringFocusResponse> listAdmin() {
        return engineeringFocusRepository.findAllByOrderByDisplayOrderAsc().stream()
            .map(engineeringFocusMapper::toResponse)
            .toList();
    }

    public EngineeringFocusResponse getAdmin(UUID id) {
        return engineeringFocusMapper.toResponse(findOrThrow(id));
    }

    @Transactional
    @Audited(action = "CREATE", entityType = "EngineeringFocus")
    public EngineeringFocusResponse create(EngineeringFocusRequest request) {
        var entity = new EngineeringFocus();
        engineeringFocusMapper.applyRequest(request, entity);
        entity.setTechnologies(resolveTechnologies(request.technologyIds()));
        return engineeringFocusMapper.toResponse(engineeringFocusRepository.save(entity));
    }

    @Transactional
    @Audited(action = "UPDATE", entityType = "EngineeringFocus")
    public EngineeringFocusResponse update(UUID id, EngineeringFocusRequest request) {
        var entity = findOrThrow(id);
        engineeringFocusMapper.applyRequest(request, entity);
        entity.setTechnologies(resolveTechnologies(request.technologyIds()));
        return engineeringFocusMapper.toResponse(entity);
    }

    @Transactional
    @Audited(action = "PUBLISH", entityType = "EngineeringFocus")
    public EngineeringFocusResponse publish(UUID id) {
        var entity = findOrThrow(id);
        entity.setStatus(ContentStatus.PUBLISHED);
        return engineeringFocusMapper.toResponse(entity);
    }

    @Transactional
    @Audited(action = "UNPUBLISH", entityType = "EngineeringFocus")
    public EngineeringFocusResponse unpublish(UUID id) {
        var entity = findOrThrow(id);
        entity.setStatus(ContentStatus.DRAFT);
        return engineeringFocusMapper.toResponse(entity);
    }

    @Transactional
    @Audited(action = "ARCHIVE", entityType = "EngineeringFocus")
    public void archive(UUID id) {
        findOrThrow(id).setStatus(ContentStatus.ARCHIVED);
    }

    @Transactional
    @Audited(action = "FEATURE", entityType = "EngineeringFocus")
    public EngineeringFocusResponse feature(UUID id) {
        var entity = findOrThrow(id);
        entity.setFeatured(true);
        return engineeringFocusMapper.toResponse(entity);
    }

    @Transactional
    @Audited(action = "UNFEATURE", entityType = "EngineeringFocus")
    public EngineeringFocusResponse unfeature(UUID id) {
        var entity = findOrThrow(id);
        entity.setFeatured(false);
        return engineeringFocusMapper.toResponse(entity);
    }

    @Transactional
    public void reorder(ReorderRequest request) {
        var orderedIds = request.orderedIds();
        for (int i = 0; i < orderedIds.size(); i++) {
            findOrThrow(orderedIds.get(i)).setDisplayOrder(i);
        }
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

    private EngineeringFocus findOrThrow(UUID id) {
        return engineeringFocusRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("No engineering focus entry with id " + id));
    }
}
