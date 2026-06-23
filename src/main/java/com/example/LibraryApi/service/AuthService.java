package com.example.LibraryApi.service.impl;

import com.example.LibraryApi.entity.UserEntity;
import com.example.LibraryApi.repository.UserRepository;
import com.example.LibraryApi.web.dto.AuthDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);
    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public AuthDto.AuthResponse register(AuthDto.RegisterRequest request) {
        if (userRepository.existsByUsername(request.username())) {
            throw new IllegalArgumentException("Имя пользователя уже занято");
        }
        if (userRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("Email уже используется");
        }

        String hashed = passwordEncoder.encode(request.password());
        UserEntity user = new UserEntity(request.username(), request.email(), hashed);

        String token = generateToken();
        user.setSessionToken(token);

        UserEntity saved = userRepository.save(user);
        log.info("Registered new user: {}", saved.getUsername());

        return toResponse(saved, token);
    }

    public AuthDto.AuthResponse login(AuthDto.LoginRequest request) {
        UserEntity user = userRepository.findByUsername(request.username())
                .orElseThrow(() -> new IllegalArgumentException("Неверный логин или пароль"));

        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new IllegalArgumentException("Неверный логин или пароль");
        }

        // Rotate token on each login
        String token = generateToken();
        user.setSessionToken(token);
        userRepository.save(user);
        log.info("User logged in: {}", user.getUsername());

        return toResponse(user, token);
    }

    @Transactional(readOnly = true)
    public Optional<UserEntity> findByToken(String token) {
        return userRepository.findBySessionToken(token);
    }

    private String generateToken() {
        return UUID.randomUUID().toString().replace("-", "") +
               UUID.randomUUID().toString().replace("-", "");
    }

    private AuthDto.AuthResponse toResponse(UserEntity user, String token) {
        return new AuthDto.AuthResponse(
                token,
                new AuthDto.UserInfo(user.getId(), user.getUsername(),
                                     user.getEmail(), user.getAvatarUrl())
        );
    }
}
