package com.portfolio.ticketing.user_management.internal.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.portfolio.ticketing.user_management.internal.entity.User;
import com.portfolio.ticketing.user_management.internal.entity.UserRole;
import com.portfolio.ticketing.user_management.internal.repository.UserRepository;

import jakarta.transaction.Transactional;

@Component
@ConditionalOnProperty(prefix = "app.seed.users", name = "enabled", havingValue = "true", matchIfMissing = true)
public class DemoUsersCommandLineRunner implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DemoUsersCommandLineRunner(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        createUserIfMissing("Jan", "Kowalski", "customer.demo@example.com", "CustomerPass2026!", UserRole.CUSTOMER);
        createUserIfMissing("Anna", "Nowak", "editor.demo@example.com", "EditorPass2026!", UserRole.EDITOR);
    }

    private void createUserIfMissing(
            String firstName,
            String lastName,
            String email,
            String rawPassword,
            UserRole role
    ) {
        String normalizedEmail = email.toLowerCase().trim();
        if (userRepository.existsByEmail(normalizedEmail)) {
            return;
        }

        String hashed = passwordEncoder.encode(rawPassword);
        User user = User.create(firstName, lastName, normalizedEmail, hashed, role);

        userRepository.save(user);
    }
}