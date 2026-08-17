package dev.saikrishna.portfolio.api.repository;

import dev.saikrishna.portfolio.api.entity.Media;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MediaRepository extends JpaRepository<Media, UUID> {
    List<Media> findAllByOrderByCreatedAtDesc();
}
