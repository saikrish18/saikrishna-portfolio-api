package dev.saikrishna.portfolio.api.repository;

import dev.saikrishna.portfolio.api.entity.Technology;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TechnologyRepository extends JpaRepository<Technology, UUID> {
    boolean existsByNameIgnoreCase(String name);
    List<Technology> findAllByArchivedFalseOrderByCategoryAscDisplayOrderAsc();
    List<Technology> findAllByOrderByCategoryAscDisplayOrderAsc();
}
