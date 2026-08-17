package dev.saikrishna.portfolio.api.audit;

import dev.saikrishna.portfolio.api.service.AuditLogService;
import java.lang.reflect.Method;
import java.util.UUID;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * Records one audit_logs row per successful {@link Audited} method call.
 * Order is set well below the default transactional advisor's (Integer.MAX_VALUE), so this
 * advice wraps outside it — proceed() only returns after the underlying @Transactional method
 * has committed, meaning a rolled-back change never produces a phantom audit entry.
 */
@Aspect
@Component
@Order(100)
public class AuditAspect {

    private final AuditLogService auditLogService;

    public AuditAspect(AuditLogService auditLogService) {
        this.auditLogService = auditLogService;
    }

    @Around("@annotation(audited)")
    public Object around(ProceedingJoinPoint joinPoint, Audited audited) throws Throwable {
        Object result = joinPoint.proceed();
        UUID entityId = extractEntityId(joinPoint, result);
        auditLogService.record(audited.action(), audited.entityType(), entityId);
        return result;
    }

    private UUID extractEntityId(ProceedingJoinPoint joinPoint, Object result) {
        for (Object arg : joinPoint.getArgs()) {
            if (arg instanceof UUID uuid) {
                return uuid;
            }
        }
        return extractIdFromResponse(result);
    }

    private UUID extractIdFromResponse(Object result) {
        if (result == null) {
            return null;
        }
        try {
            Method idAccessor = result.getClass().getMethod("id");
            Object value = idAccessor.invoke(result);
            return value instanceof UUID uuid ? uuid : null;
        } catch (ReflectiveOperationException e) {
            return null;
        }
    }
}
