package com.example.blog.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.blog.dto.AuthResponseDTO;
import com.example.blog.dto.LoginRequestDTO;
import com.example.blog.entity.User;
import com.example.blog.exception.UnauthorizedException;
import com.example.blog.repository.UserRepository;
import com.example.blog.security.JwtService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthResponseDTO login(LoginRequestDTO request) {
        User user = userRepository.findByUsername(request.username()).orElseThrow(
                () -> new UnauthorizedException("Sai tên đăng nhập hoặc mật khẩu"));

        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new UnauthorizedException("Sai tên đăng nhập hoặc mật khẩu");
        }

        String token = jwtService.generateToken(user.getUsername());
        return new AuthResponseDTO(token, user.getUsername(), user.getRole().name());
    }

}
