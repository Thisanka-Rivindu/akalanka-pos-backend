package lk.acpt.akalanka_hotel_pos_backend.config;

import lk.acpt.akalanka_hotel_pos_backend.entity.User;
import lk.acpt.akalanka_hotel_pos_backend.entity.enums.Role;
import lk.acpt.akalanka_hotel_pos_backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Creates the data the app needs on first start. */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    static final String DEFAULT_ADMIN_USERNAME = "admin";
    static final String DEFAULT_ADMIN_PASSWORD = "admin123";

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        seedAdmin();
    }

    private void seedAdmin() {
        if (userRepository.count() > 0) {
            return;
        }
        userRepository.save(User.builder()
                .fullName("Administrator")
                .username(DEFAULT_ADMIN_USERNAME)
                .passwordHash(passwordEncoder.encode(DEFAULT_ADMIN_PASSWORD))
                .role(Role.ADMIN)
                .active(true)
                .mustChangePassword(true)
                .build());
        log.info("Created default admin user '{}' (password must be changed on first login)", DEFAULT_ADMIN_USERNAME);
    }
}
