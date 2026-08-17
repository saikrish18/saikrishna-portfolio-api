package dev.saikrishna.portfolio.api.service;

import dev.saikrishna.portfolio.api.audit.Audited;
import dev.saikrishna.portfolio.api.dto.common.ReorderRequest;
import dev.saikrishna.portfolio.api.dto.skill.SkillRequest;
import dev.saikrishna.portfolio.api.dto.skill.SkillResponse;
import dev.saikrishna.portfolio.api.entity.ContentStatus;
import dev.saikrishna.portfolio.api.entity.Skill;
import dev.saikrishna.portfolio.api.exception.ResourceNotFoundException;
import dev.saikrishna.portfolio.api.mapper.SkillMapper;
import dev.saikrishna.portfolio.api.repository.SkillRepository;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class SkillService {

    private final SkillRepository skillRepository;
    private final SkillMapper skillMapper;

    public SkillService(SkillRepository skillRepository, SkillMapper skillMapper) {
        this.skillRepository = skillRepository;
        this.skillMapper = skillMapper;
    }

    public List<SkillResponse> listPublic() {
        return skillRepository.findAllByStatusOrderByDisplayOrderAsc(ContentStatus.PUBLISHED).stream()
            .map(skillMapper::toResponse)
            .toList();
    }

    public List<SkillResponse> listAdmin() {
        return skillRepository.findAllByOrderByDisplayOrderAsc().stream().map(skillMapper::toResponse).toList();
    }

    public SkillResponse getAdmin(UUID id) {
        return skillMapper.toResponse(findOrThrow(id));
    }

    @Transactional
    @Audited(action = "CREATE", entityType = "Skill")
    public SkillResponse create(SkillRequest request) {
        var skill = new Skill();
        skillMapper.applyRequest(request, skill);
        return skillMapper.toResponse(skillRepository.save(skill));
    }

    @Transactional
    @Audited(action = "UPDATE", entityType = "Skill")
    public SkillResponse update(UUID id, SkillRequest request) {
        var skill = findOrThrow(id);
        skillMapper.applyRequest(request, skill);
        return skillMapper.toResponse(skill);
    }

    @Transactional
    @Audited(action = "PUBLISH", entityType = "Skill")
    public SkillResponse publish(UUID id) {
        var skill = findOrThrow(id);
        skill.setStatus(ContentStatus.PUBLISHED);
        return skillMapper.toResponse(skill);
    }

    @Transactional
    @Audited(action = "UNPUBLISH", entityType = "Skill")
    public SkillResponse unpublish(UUID id) {
        var skill = findOrThrow(id);
        skill.setStatus(ContentStatus.DRAFT);
        return skillMapper.toResponse(skill);
    }

    @Transactional
    @Audited(action = "ARCHIVE", entityType = "Skill")
    public void archive(UUID id) {
        findOrThrow(id).setStatus(ContentStatus.ARCHIVED);
    }

    @Transactional
    @Audited(action = "FEATURE", entityType = "Skill")
    public SkillResponse feature(UUID id) {
        var skill = findOrThrow(id);
        skill.setFeatured(true);
        return skillMapper.toResponse(skill);
    }

    @Transactional
    @Audited(action = "UNFEATURE", entityType = "Skill")
    public SkillResponse unfeature(UUID id) {
        var skill = findOrThrow(id);
        skill.setFeatured(false);
        return skillMapper.toResponse(skill);
    }

    @Transactional
    public void reorder(ReorderRequest request) {
        var orderedIds = request.orderedIds();
        for (int i = 0; i < orderedIds.size(); i++) {
            findOrThrow(orderedIds.get(i)).setDisplayOrder(i);
        }
    }

    private Skill findOrThrow(UUID id) {
        return skillRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("No skill with id " + id));
    }
}
