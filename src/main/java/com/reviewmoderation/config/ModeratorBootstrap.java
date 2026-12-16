
package com.reviewmoderation.config;

import com.reviewmoderation.model.User;
import com.reviewmoderation.model.UserRole;
import com.reviewmoderation.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Locale;

@Configuration
public class ModeratorBootstrap {

    @Bean
    public CommandLineRunner createInitialModerator(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            @Value("${app.bootstrap.moderator.name:}") String name,
            @Value("${app.bootstrap.moderator.email:}") String email,
            @Value("${app.bootstrap.moderator.password:}") String password) {

        return args -> {
            if (email.isBlank()) {
                System.out.println("Moderator bootstrap skipped: email not configured.");
                return;
            }

            if (userRepository.countByRole(UserRole.MODERATOR) > 0) {
                System.out.println("Moderator already exists. Bootstrap skipped.");
                return;
            }

            String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);

            User user = userRepository.findByEmailIgnoreCase(normalizedEmail)
                    .orElse(null);

            if (user != null) {
                user.setRole(UserRole.MODERATOR);
                userRepository.save(user);
                System.out.println("Existing account promoted to MODERATOR.");
                return;
            }

            if (name.isBlank() || password.isBlank()) {
                throw new IllegalStateException(
                        "Moderator name and password are required to create a new account.");
            }

            User moderator = new User(
                    name.trim(),
                    normalizedEmail,
                    passwordEncoder.encode(password),
                    UserRole.MODERATOR
            );

            userRepository.save(moderator);
            System.out.println("Initial moderator account created successfully.");
        };
    }
}
