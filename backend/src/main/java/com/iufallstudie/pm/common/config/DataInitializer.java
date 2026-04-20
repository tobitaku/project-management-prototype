package com.iufallstudie.pm.common.config;

import com.iufallstudie.pm.user.domain.User;
import com.iufallstudie.pm.user.domain.UserRepository;
import com.iufallstudie.pm.user.domain.UserRole;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Component
@Profile("!test")
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);
    private static final String DEFAULT_ADMIN_EMAIL = "admin@pm.local";
    private static final String DEFAULT_ADMIN_PASSWORD = "admin12345";

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepository.findByEmailIgnoreCase(DEFAULT_ADMIN_EMAIL).isPresent()) {
            return;
        }
        User admin = new User();
        admin.setId(UUID.randomUUID());
        admin.setEmail(DEFAULT_ADMIN_EMAIL);
        admin.setPasswordHash(passwordEncoder.encode(DEFAULT_ADMIN_PASSWORD));
        admin.setFirstName("Default");
        admin.setLastName("Admin");
        admin.setRole(UserRole.ADMIN);
        admin.setCreatedAt(Instant.now());
        admin.setActive(true);
        userRepository.save(admin);
        log.warn("Default-Admin angelegt: {} / {} - vor Produktion ersetzen!",
                DEFAULT_ADMIN_EMAIL, DEFAULT_ADMIN_PASSWORD);
    }
}
