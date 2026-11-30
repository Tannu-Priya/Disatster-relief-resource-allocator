package com.helpinghand.relief.service;

import com.helpinghand.relief.dto.OperationalDtos.AuthResponse;
import com.helpinghand.relief.dto.OperationalDtos.LoginRequest;
import com.helpinghand.relief.dto.OperationalDtos.RegisterRequest;
import com.helpinghand.relief.exception.DuplicateEntityException;
import com.helpinghand.relief.exception.InvalidOperationException;
import com.helpinghand.relief.model.ReliefUser;
import com.helpinghand.relief.repository.ReliefUserRepository;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final ReliefUserRepository userRepository;

    public AuthService(ReliefUserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String email = request.email().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateEntityException("An account already exists for email: " + email);
        }

        ReliefUser user = new ReliefUser(
            request.firstName().trim(),
            request.lastName().trim(),
            email,
            hashPassword(request.password())
        );
        ReliefUser saved = userRepository.save(user);
        return new AuthResponse(
            saved.getId(),
            saved.getFirstName(),
            saved.getLastName(),
            saved.getEmail(),
            saved.getRole(),
            "Account created successfully!"
        );
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        ReliefUser user = userRepository.findByEmailIgnoreCase(request.email().trim())
            .orElseThrow(() -> new InvalidOperationException("Invalid credentials!"));

        if (!user.getPasswordHash().equals(hashPassword(request.password()))) {
            throw new InvalidOperationException("Invalid credentials!");
        }

        return new AuthResponse(
            user.getId(),
            user.getFirstName(),
            user.getLastName(),
            user.getEmail(),
            user.getRole(),
            "Login successful!"
        );
    }

    public static String hashPassword(String rawPassword) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(rawPassword.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 algorithm not available", e);
        }
    }
}
