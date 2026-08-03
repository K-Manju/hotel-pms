package com.hotelpms.config;

import com.hotelpms.entity.Role;
import com.hotelpms.entity.User;
import com.hotelpms.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Seeds a default ADMIN account on first startup so the API is usable
 * immediately. Change/remove this in production.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (!userRepository.existsByUsername("admin")) {
            User admin = User.builder()
                    .username("admin")
                    .password(passwordEncoder.encode("Admin@123"))
                    .email("admin@hotelpms.com")
                    .fullName("System Administrator")
                    .role(Role.ROLE_ADMIN)
                    .enabled(true)
                    .build();
            userRepository.save(admin);
            log.info("==============================================================");
            log.info(" Default admin created -> username: admin | password: Admin@123");
            log.info(" Please change this password after first login.");
            log.info("==============================================================");
        }
    }
}
