package dev.saikrishna.portfolio.api.repository;

import dev.saikrishna.portfolio.api.entity.ProjectImage;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProjectImageRepository extends JpaRepository<ProjectImage, UUID> {
}
