package dev.saikrishna.portfolio.api.repository;

import dev.saikrishna.portfolio.api.entity.AiExperienceWorkflowStep;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AiExperienceWorkflowStepRepository extends JpaRepository<AiExperienceWorkflowStep, UUID> {
}
