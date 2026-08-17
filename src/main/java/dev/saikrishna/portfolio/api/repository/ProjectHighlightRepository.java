package dev.saikrishna.portfolio.api.repository;

import dev.saikrishna.portfolio.api.entity.ProjectHighlight;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProjectHighlightRepository extends JpaRepository<ProjectHighlight, UUID> {
}
