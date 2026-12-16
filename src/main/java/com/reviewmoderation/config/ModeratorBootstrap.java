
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
                System.out.println(
                        "Moderator bootstrap skipped: email not configured.");
                return;
            }

            String normalizedEmail =
                    email.trim().toLowerCase(Locale.ROOT);

            User user = userRepository
                    .findByEmailIgnoreCase(normalizedEmail)
                    .orElse(null);

            if (user != null) {

                if (user.getRole() == UserRole.MODERATOR) {
                    System.out.println(
                            "Configured account is already a MODERATOR.");
                    return;
                }

                user.setRole(UserRole.MODERATOR);
                userRepository.save(user);

                System.out.println(
                        "Configured account promoted to MODERATOR.");
                return;
            }

            if (name.isBlank() || password.isBlank()) {
                System.out.println(
                        "Moderator account not found. Name and password "
                        + "are required to create it.");
                return;
            }

            User moderator = new User(
                    name.trim(),
                    normalizedEmail,
                    passwordEncoder.encode(password),
                    UserRole.MODERATOR
            );

            userRepository.save(moderator);

            System.out.println(
                    "Initial moderator account created successfully.");
        };
    }
}
