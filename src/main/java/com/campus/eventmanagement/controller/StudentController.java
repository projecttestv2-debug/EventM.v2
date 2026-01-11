package com.campus.eventmanagement.controller;

import com.campus.eventmanagement.service.RegistrationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Student Controller
 * Handles student endpoints
 */
@RestController
@RequestMapping("/student")
@RequiredArgsConstructor
public class StudentController {

    private final RegistrationService registrationService;

    /**
     * Register for event
     * POST /student/register/{eventId}
     * @param eventId Event ID
     * @param authentication Authentication object (contains username)
     * @return Success message
     */
    @PostMapping("/register/{eventId}")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<Map<String, String>> registerForEvent(
            @PathVariable Long eventId,
            Authentication authentication) {
        
        String studentUsername = authentication.getName();
        registrationService.registerForEvent(eventId, studentUsername);
        
        Map<String, String> response = new HashMap<>();
        response.put("message", "Successfully registered for the event");
        response.put("status", "success");
        
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
