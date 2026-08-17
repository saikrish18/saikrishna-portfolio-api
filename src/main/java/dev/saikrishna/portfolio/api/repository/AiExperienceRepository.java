package dev.saikrishna.portfolio.api.repository;

import dev.saikrishna.portfolio.api.entity.AiExperience;
import dev.saikrishna.portfolio.api.entity.ContentStatus;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AiExperienceRepository extends JpaRepository<AiExperience, UUID> {
    List<AiExperience> findAllByStatusOrderByDisplayOrderAsc(ContentStatus status);
    List<AiExperience> findAllByOrderByDisplayOrderAsc();
}
