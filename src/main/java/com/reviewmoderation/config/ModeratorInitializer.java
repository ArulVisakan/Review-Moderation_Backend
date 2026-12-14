package com.reviewmoderation.config;

import com.reviewmoderation.model.User;
import com.reviewmoderation.model.UserRole;
import com.reviewmoderation.repository.UserRepository;
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Seeds the first MODERATOR account at startup if none exists yet.
 * Public registration always creates USER accounts.
 */
@Component
@ConditionalOnProperty(name = "app.moderator.seed.enabled", havingValue = "true", matchIfMissing = true)
public class ModeratorInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(ModeratorInitializer.class);
    private static final String DEV_PASSWORD = "Moderator@123";

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final String name;
    private final String email;
    private final String password;

    public ModeratorInitializer(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            @Value("${app.moderator.name}") String name,
            @Value("${app.moderator.email}") String email,
            @Value("${app.moderator.password}") String password) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.name = name.trim();
        this.email = email.trim().toLowerCase(Locale.ROOT);
        this.password = password;
    }

    @Override
    public void run(String... args) {
        if (userRepository.countByRole(UserRole.MODERATOR) > 0) {
            return;
        }
        if (userRepository.existsByEmailIgnoreCase(email)) {
            log.warn("No MODERATOR exists and {} is already a USER account. Promote it or set MODERATOR_EMAIL.", email);
            return;
        }
        userRepository.save(new User(name, email, passwordEncoder.encode(password), UserRole.MODERATOR));
        log.info("Created default MODERATOR account {}", email);
        if (DEV_PASSWORD.equals(password)) {
            log.warn("Default MODERATOR is using the development password. Set MODERATOR_PASSWORD in production.");
        }
    }
}
