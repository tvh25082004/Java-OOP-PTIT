package com.example.lms.config;

import com.example.lms.user.entity.User;
import com.example.lms.user.enums.Role;
import com.example.lms.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class SetupLocalData implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        // Chỉ tạo tự động khi database (bảng User) đang trống (0 bản ghi)
        if (userRepository.count() == 0) {
            log.info("Database is empty. Populating with mock local users...");
            
            User user = User.builder()
                    .username("user")
                    .email("user@example.com")
                    .password(passwordEncoder.encode("password@123"))
                    .role(Role.USER)
                    .build();

            User admin = User.builder()
                    .username("admin")
                    .email("admin@example.com")
                    .password(passwordEncoder.encode("password@123"))
                    .role(Role.ADMIN)
                    .build();

            User superAdmin = User.builder()
                    .username("superadmin")
                    .email("superadmin@example.com")
                    .password(passwordEncoder.encode("password@123"))
                    .role(Role.SUPERADMIN)
                    .build();

            userRepository.saveAll(List.of(user, admin, superAdmin));
            log.info("Successfully created 3 mock users: 'user', 'admin', 'superadmin' (Password: password@123)");
        } else {
            log.info("Database already contains users. Skipping local setup.");
        }
    }
}
