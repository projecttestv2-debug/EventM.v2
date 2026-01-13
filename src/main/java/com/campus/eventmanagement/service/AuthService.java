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

    // Hard-coded admin credentials - only ONE admin account allowed
    private static final String ADMIN_USERNAME = "Admin";
    private static final String ADMIN_PASSWORD = "EventManagement@admin17131";
    private static final String ADMIN_EMAIL = "contact.kuvi@gmail.com";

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
        // Special handling for admin account
        if (ADMIN_USERNAME.equals(loginRequest.getUsername())) {
            // Verify admin credentials exactly
            if (!ADMIN_PASSWORD.equals(loginRequest.getPassword())) {
                throw new CustomException("Invalid username or password", HttpStatus.UNAUTHORIZED);
            }
            
            // Check if admin user exists in database, create if not (only one admin allowed)
            User adminUser = userRepository.findByUsername(ADMIN_USERNAME)
                    .orElseGet(() -> {
                        // Ensure no other admin exists
                        if (userRepository.existsByRole(User.Role.ADMIN)) {
                            throw new CustomException("Admin account already exists", HttpStatus.CONFLICT);
                        }
                        User newAdmin = new User();
                        newAdmin.setUsername(ADMIN_USERNAME);
                        newAdmin.setEmail(ADMIN_EMAIL);
                        newAdmin.setPassword(passwordEncoder.encode(ADMIN_PASSWORD));
                        newAdmin.setRole(User.Role.ADMIN);
                        return userRepository.save(newAdmin);
                    });
            
            // Verify admin email matches
            if (!ADMIN_EMAIL.equals(adminUser.getEmail())) {
                throw new CustomException("Invalid admin account configuration", HttpStatus.UNAUTHORIZED);
            }
            
            // Verify admin role
            if (adminUser.getRole() != User.Role.ADMIN) {
                throw new CustomException("Invalid admin account configuration", HttpStatus.UNAUTHORIZED);
            }
            
            // Generate JWT token
            String token = jwtUtil.generateToken(adminUser.getUsername(), adminUser.getRole().name());
            
            return new AuthResponse(
                    token,
                    adminUser.getRole().name(),
                    adminUser.getUsername(),
                    adminUser.getEmail(),
                    adminUser.getId()
            );
        }
        
        // Regular user login
        User user = userRepository.findByUsername(loginRequest.getUsername())
                .orElseThrow(() -> new CustomException("Invalid username or password", HttpStatus.UNAUTHORIZED));

        // Prevent non-admin users from logging in with admin username
        if (ADMIN_USERNAME.equalsIgnoreCase(user.getUsername()) && user.getRole() != User.Role.ADMIN) {
            throw new CustomException("Invalid username or password", HttpStatus.UNAUTHORIZED);
        }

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
        // Prevent admin registration - only ONE admin account allowed
        User.Role requestedRole;
        try {
            requestedRole = registerRequest.getRoleEnum();
        } catch (IllegalArgumentException e) {
            throw new CustomException("Invalid role. Must be ORGANIZER or STUDENT", HttpStatus.BAD_REQUEST);
        }
        
        if (requestedRole == User.Role.ADMIN) {
            throw new CustomException("Admin registration is not allowed", HttpStatus.FORBIDDEN);
        }
        
        // Prevent registration with admin username
        if (ADMIN_USERNAME.equalsIgnoreCase(registerRequest.getUsername())) {
            throw new CustomException("This username is reserved", HttpStatus.BAD_REQUEST);
        }
        
        // Prevent registration with admin email
        if (ADMIN_EMAIL.equalsIgnoreCase(registerRequest.getEmail())) {
            throw new CustomException("This email is reserved", HttpStatus.BAD_REQUEST);
        }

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
        user.setRole(requestedRole);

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
