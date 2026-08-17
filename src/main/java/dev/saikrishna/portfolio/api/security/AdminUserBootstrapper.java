package dev.saikrishna.portfolio.api.security;

import dev.saikrishna.portfolio.api.entity.Role;
import dev.saikrishna.portfolio.api.entity.User;
import dev.saikrishna.portfolio.api.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Creates the single admin user from environment variables on first startup only.
 * Credentials are never hardcoded or seeded via SQL migration (see the plan's §7 requirement) —
 * whoever deploys this sets ADMIN_EMAIL/ADMIN_PASSWORD, and this runs once until a user exists.
 */
@Component
public class AdminUserBootstrapper implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminUserBootstrapper.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${admin.bootstrap.email:}")
    private String adminEmail;

    @Value("${admin.bootstrap.password:}")
    private String adminPassword;

    public AdminUserBootstrapper(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (userRepository.count() > 0) {
            return;
        }

        if (adminEmail.isBlank() || adminPassword.isBlank()) {
            log.warn("No admin user exists and ADMIN_EMAIL/ADMIN_PASSWORD are not set — "
                + "no one will be able to log in until you set them and restart.");
            return;
        }

        var user = new User();
        user.setEmail(adminEmail);
        user.setPasswordHash(passwordEncoder.encode(adminPassword));
        user.setRole(Role.ADMIN);
        userRepository.save(user);
        log.info("Bootstrapped initial admin user: {}", adminEmail);
    }
}
