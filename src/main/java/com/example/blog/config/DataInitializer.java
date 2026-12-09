package com.example.blog.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.example.blog.entity.Role;
import com.example.blog.entity.User;
import com.example.blog.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${admin.username}")
    private String adminUsername;

    @Value("${admin.password}")
    private String adminPassword;

    @Value("${app.seed-reader:false}")
    private boolean seedReader;

    @Override
    public void run(String... args) {
        createIfMissing(adminUsername, adminPassword, Role.ADMIN);
        // Tài khoản USER chỉ để thử lỗi 403 (đăng nhập được nhưng không đủ quyền)
        if (seedReader) {
            createIfMissing("reader", "reader123", Role.USER);
        }
    }

    private void createIfMissing(String username, String rawPassword, Role role) {
        if (userRepository.findByUsername(username).isEmpty()) {
            userRepository.save(User.builder()
                    .username(username)
                    .password(passwordEncoder.encode(rawPassword))
                    .role(role)
                    .build());
        }
    }

}
