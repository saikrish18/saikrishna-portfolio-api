package dev.saikrishna.portfolio.api.repository;

import dev.saikrishna.portfolio.api.entity.Profile;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProfileRepository extends JpaRepository<Profile, UUID> {
}
