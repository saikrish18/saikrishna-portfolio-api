package dev.saikrishna.portfolio.api.repository;

import dev.saikrishna.portfolio.api.entity.ContentStatus;
import dev.saikrishna.portfolio.api.entity.EngineeringFocus;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EngineeringFocusRepository extends JpaRepository<EngineeringFocus, UUID> {
    List<EngineeringFocus> findAllByStatusOrderByDisplayOrderAsc(ContentStatus status);
    List<EngineeringFocus> findAllByOrderByDisplayOrderAsc();
}
