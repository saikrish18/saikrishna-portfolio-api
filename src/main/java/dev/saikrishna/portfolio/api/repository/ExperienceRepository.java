package dev.saikrishna.portfolio.api.repository;

import dev.saikrishna.portfolio.api.entity.ContentStatus;
import dev.saikrishna.portfolio.api.entity.Experience;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExperienceRepository extends JpaRepository<Experience, UUID> {
    List<Experience> findAllByStatusOrderByDisplayOrderAsc(ContentStatus status);
    List<Experience> findAllByOrderByDisplayOrderAsc();
}
