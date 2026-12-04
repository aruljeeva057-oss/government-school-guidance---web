package com.govschool.guidance.config;

import com.govschool.guidance.entity.AdminUser;
import com.govschool.guidance.repository.AdminUserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Creates the first admin on startup from environment variables.
 * There is NO public registration endpoint. The password is stored only as a BCrypt hash.
 */
@Component
public class AdminBootstrap implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(AdminBootstrap.class);

    private final AdminUserRepository repo;
    private final PasswordEncoder encoder;
    private final String username;
    private final String password;
    private final boolean reset;

    public AdminBootstrap(AdminUserRepository repo, PasswordEncoder encoder,
                          @Value("${app.admin.username}") String username,
                          @Value("${app.admin.password}") String password,
                          @Value("${app.admin.reset}") boolean reset) {
        this.repo = repo; this.encoder = encoder;
        this.username = username == null ? "" : username.trim();
        this.password = password == null ? "" : password;
        this.reset = reset;
    }

    @Override
    public void run(String... args) {
        boolean noAdmins = repo.count() == 0;
        if (username.isEmpty() || password.isEmpty()) {
            if (noAdmins) log.warn("No admin exists. Set ADMIN_USERNAME and ADMIN_PASSWORD and restart to create one.");
            return;
        }
        if (password.length() < 10) {
            log.error("ADMIN_PASSWORD must be at least 10 characters. Admin was not created/updated.");
            return;
        }
        var existing = repo.findByUsername(username);
        if (existing.isPresent() && reset) {
            AdminUser u = existing.get();
            u.setPasswordHash(encoder.encode(password));
            repo.save(u);
            log.info("Admin password reset for user '{}'. Remove ADMIN_RESET now.", username);
        } else if (noAdmins) {
            AdminUser u = new AdminUser();
            u.setUsername(username);
            u.setPasswordHash(encoder.encode(password));
            u.setRole("ADMIN");
            repo.save(u);
            log.info("First admin '{}' created.", username);
        }
    }
}
