package dev.saikrishna.portfolio.api.repository;

import dev.saikrishna.portfolio.api.entity.ContentStatus;
import dev.saikrishna.portfolio.api.entity.Skill;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SkillRepository extends JpaRepository<Skill, UUID> {
    List<Skill> findAllByStatusOrderByDisplayOrderAsc(ContentStatus status);
    List<Skill> findAllByOrderByDisplayOrderAsc();
}
