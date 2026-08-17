package dev.saikrishna.portfolio.api.service;

import dev.saikrishna.portfolio.api.audit.Audited;
import dev.saikrishna.portfolio.api.dto.common.ReorderRequest;
import dev.saikrishna.portfolio.api.dto.technology.TechnologyRequest;
import dev.saikrishna.portfolio.api.dto.technology.TechnologyResponse;
import dev.saikrishna.portfolio.api.entity.Technology;
import dev.saikrishna.portfolio.api.exception.DuplicateResourceException;
import dev.saikrishna.portfolio.api.exception.ResourceNotFoundException;
import dev.saikrishna.portfolio.api.mapper.TechnologyMapper;
import dev.saikrishna.portfolio.api.repository.TechnologyRepository;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class TechnologyService {

    private final TechnologyRepository technologyRepository;
    private final TechnologyMapper technologyMapper;

    public TechnologyService(TechnologyRepository technologyRepository, TechnologyMapper technologyMapper) {
        this.technologyRepository = technologyRepository;
        this.technologyMapper = technologyMapper;
    }

    public List<TechnologyResponse> listPublic() {
        return technologyRepository.findAllByArchivedFalseOrderByCategoryAscDisplayOrderAsc().stream()
            .map(technologyMapper::toResponse)
            .toList();
    }

    public List<TechnologyResponse> listAdmin() {
        return technologyRepository.findAllByOrderByCategoryAscDisplayOrderAsc().stream()
            .map(technologyMapper::toResponse)
            .toList();
    }

    public TechnologyResponse getAdmin(UUID id) {
        return technologyMapper.toResponse(findOrThrow(id));
    }

    @Transactional
    @Audited(action = "CREATE", entityType = "Technology")
    public TechnologyResponse create(TechnologyRequest request) {
        if (technologyRepository.existsByNameIgnoreCase(request.name())) {
            throw new DuplicateResourceException("A technology named '" + request.name() + "' already exists.");
        }
        var technology = new Technology();
        technologyMapper.applyRequest(request, technology);
        return technologyMapper.toResponse(technologyRepository.save(technology));
    }

    @Transactional
    @Audited(action = "UPDATE", entityType = "Technology")
    public TechnologyResponse update(UUID id, TechnologyRequest request) {
        var technology = findOrThrow(id);
        if (!technology.getName().equalsIgnoreCase(request.name())
            && technologyRepository.existsByNameIgnoreCase(request.name())) {
            throw new DuplicateResourceException("A technology named '" + request.name() + "' already exists.");
        }
        technologyMapper.applyRequest(request, technology);
        return technologyMapper.toResponse(technology);
    }

    @Transactional
    @Audited(action = "ARCHIVE", entityType = "Technology")
    public void archive(UUID id) {
        var technology = findOrThrow(id);
        technology.setArchived(true);
    }

    @Transactional
    @Audited(action = "FEATURE", entityType = "Technology")
    public TechnologyResponse feature(UUID id) {
        var technology = findOrThrow(id);
        technology.setFeatured(true);
        return technologyMapper.toResponse(technology);
    }

    @Transactional
    @Audited(action = "UNFEATURE", entityType = "Technology")
    public TechnologyResponse unfeature(UUID id) {
        var technology = findOrThrow(id);
        technology.setFeatured(false);
        return technologyMapper.toResponse(technology);
    }

    @Transactional
    public void reorder(ReorderRequest request) {
        var orderedIds = request.orderedIds();
        for (int i = 0; i < orderedIds.size(); i++) {
            findOrThrow(orderedIds.get(i)).setDisplayOrder(i);
        }
    }

    private Technology findOrThrow(UUID id) {
        return technologyRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("No technology with id " + id));
    }
}
