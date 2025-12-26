package com.billmint.app.service;

import com.billmint.app.dto.AuthResponse;
import com.billmint.app.dto.LoginRequest;
import com.billmint.app.dto.RegisterRequest;
import com.billmint.app.exception.BadRequestException;
import com.billmint.app.exception.UnauthorizedException;
import com.billmint.app.model.User;
import com.billmint.app.repository.UserRepository;
import com.billmint.app.security.JwtUtil;
import com.billmint.app.security.TokenBlacklistService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final TokenBlacklistService tokenBlacklistService;

    public AuthService(UserRepository userRepository, JwtUtil jwtUtil, TokenBlacklistService tokenBlacklistService) {
        this.userRepository = userRepository;
        this.passwordEncoder = new BCryptPasswordEncoder();
        this.jwtUtil = jwtUtil;
        this.tokenBlacklistService = tokenBlacklistService;
    }

    public AuthResponse register(RegisterRequest req) {
        if (userRepository.existsByEmail(req.getEmail())) {
            throw new BadRequestException("Email already registered: " + req.getEmail());
        }

        String userId = UUID.randomUUID().toString();
        String passwordHash = passwordEncoder.encode(req.getPassword());

        User user = new User(userId, req.getName().trim(), req.getEmail().trim().toLowerCase(), passwordHash);
        userRepository.save(user);

        String token = jwtUtil.generateToken(user);
        return AuthResponse.from(token, user);
    }

    public AuthResponse login(LoginRequest req) {
        User user = userRepository.findByEmail(req.getEmail())
                .orElseThrow(() -> new UnauthorizedException("Invalid email or password"));

        if (!passwordEncoder.matches(req.getPassword(), user.getPasswordHash())) {
            throw new UnauthorizedException("Invalid email or password");
        }

        String token = jwtUtil.generateToken(user);
        return AuthResponse.from(token, user);
    }

    public void logout(String token) {
        if (token != null && jwtUtil.validateToken(token)) {
            tokenBlacklistService.blacklistToken(token);
        }
    }
}
