package com.campus.eventmanagement.service;

import com.campus.eventmanagement.dto.AuthResponse;
import com.campus.eventmanagement.dto.LoginRequest;
import com.campus.eventmanagement.dto.RegisterRequest;
import com.campus.eventmanagement.exception.CustomException;
import com.campus.eventmanagement.model.User;
import com.campus.eventmanagement.repository.UserRepository;
import com.campus.eventmanagement.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Authentication Service
 * Handles user authentication and registration
 */
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    /**
     * Authenticate user and generate JWT token
     * @param loginRequest Login request DTO
     * @return AuthResponse with token and user info
     * @throws CustomException if authentication fails
     */
    public AuthResponse login(LoginRequest loginRequest) {
        User user = userRepository.findByUsername(loginRequest.getUsername())
                .orElseThrow(() -> new CustomException("Invalid username or password", HttpStatus.UNAUTHORIZED));

        // Verify password
        if (!passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())) {
            throw new CustomException("Invalid username or password", HttpStatus.UNAUTHORIZED);
        }

        // Generate JWT token
        String token = jwtUtil.generateToken(user.getUsername(), user.getRole().name());

        // Return authentication response
        return new AuthResponse(
                token,
                user.getRole().name(),
                user.getUsername(),
                user.getEmail(),
                user.getId()
        );
    }

    /**
     * Register new user
     * @param registerRequest Register request DTO
     * @return AuthResponse with token and user info
     * @throws CustomException if registration fails
     */
    @Transactional
    public AuthResponse register(RegisterRequest registerRequest) {
        // Check if username already exists
        if (userRepository.existsByUsername(registerRequest.getUsername())) {
            throw new CustomException("Username already exists", HttpStatus.BAD_REQUEST);
        }

        // Check if email already exists
        if (userRepository.existsByEmail(registerRequest.getEmail())) {
            throw new CustomException("Email already exists", HttpStatus.BAD_REQUEST);
        }

        // Create new user
        User user = new User();
        user.setUsername(registerRequest.getUsername());
        user.setEmail(registerRequest.getEmail());
        user.setPassword(passwordEncoder.encode(registerRequest.getPassword()));
        
        try {
            user.setRole(registerRequest.getRoleEnum());
        } catch (IllegalArgumentException e) {
            throw new CustomException("Invalid role. Must be ADMIN, ORGANIZER, or STUDENT", HttpStatus.BAD_REQUEST);
        }

        // Save user
        User savedUser = userRepository.save(user);

        // Generate JWT token
        String token = jwtUtil.generateToken(savedUser.getUsername(), savedUser.getRole().name());

        // Return authentication response
        return new AuthResponse(
                token,
                savedUser.getRole().name(),
                savedUser.getUsername(),
                savedUser.getEmail(),
                savedUser.getId()
        );
    }
}
