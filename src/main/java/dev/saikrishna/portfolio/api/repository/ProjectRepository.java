package dev.saikrishna.portfolio.api.repository;

import dev.saikrishna.portfolio.api.entity.ContentStatus;
import dev.saikrishna.portfolio.api.entity.Project;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProjectRepository extends JpaRepository<Project, UUID> {
    boolean existsBySlugIgnoreCase(String slug);
    Optional<Project> findBySlugIgnoreCaseAndStatus(String slug, ContentStatus status);
    List<Project> findAllByStatusOrderByDisplayOrderAsc(ContentStatus status);
    List<Project> findAllByStatusAndFeaturedOrderByDisplayOrderAsc(ContentStatus status, boolean featured);
    List<Project> findAllByOrderByDisplayOrderAsc();
}
