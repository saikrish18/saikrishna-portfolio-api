package dev.saikrishna.portfolio.api.service;

import dev.saikrishna.portfolio.api.dto.audit.AuditLogResponse;
import dev.saikrishna.portfolio.api.entity.AuditLog;
import dev.saikrishna.portfolio.api.repository.AuditLogRepository;
import dev.saikrishna.portfolio.api.repository.UserRepository;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;
    private final UserRepository userRepository;

    public AuditLogService(AuditLogRepository auditLogRepository, UserRepository userRepository) {
        this.auditLogRepository = auditLogRepository;
        this.userRepository = userRepository;
    }

    public Page<AuditLogResponse> list(Pageable pageable) {
        return auditLogRepository.findAllByOrderByCreatedAtDesc(pageable).map(this::toResponse);
    }

    @Transactional
    public void record(String action, String entityType, UUID entityId) {
        var log = new AuditLog();
        log.setUserId(currentUserId());
        log.setAction(action);
        log.setEntityType(entityType);
        log.setEntityId(entityId);
        auditLogRepository.save(log);
    }

    private AuditLogResponse toResponse(AuditLog log) {
        String email = log.getUserId() == null
            ? null
            : userRepository.findById(log.getUserId()).map(u -> u.getEmail()).orElse(null);
        return new AuditLogResponse(
            log.getId(), log.getUserId(), email, log.getAction(), log.getEntityType(), log.getEntityId(), log.getCreatedAt());
    }

    private UUID currentUserId() {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getName() == null) {
            return null;
        }
        try {
            return UUID.fromString(authentication.getName());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
