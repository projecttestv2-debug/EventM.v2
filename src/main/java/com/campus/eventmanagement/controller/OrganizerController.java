package com.campus.eventmanagement.controller;

import com.campus.eventmanagement.dto.EventRequest;
import com.campus.eventmanagement.dto.EventResponse;
import com.campus.eventmanagement.dto.RegisteredStudentResponse;
import com.campus.eventmanagement.model.Event;
import com.campus.eventmanagement.model.User;
import com.campus.eventmanagement.repository.EventRepository;
import com.campus.eventmanagement.repository.UserRepository;
import com.campus.eventmanagement.service.EventService;
import com.campus.eventmanagement.service.RegistrationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Organizer Controller
 * Handles organizer endpoints
 */
@RestController
@RequestMapping("/organizer")
@RequiredArgsConstructor
public class OrganizerController {

    private final EventService eventService;
    private final RegistrationService registrationService;
    private final EventRepository eventRepository;
    private final UserRepository userRepository;

    /**
     * Create new event
     * POST /organizer/events
     * @param eventRequest Event request DTO
     * @param authentication Authentication object (contains username)
     * @return EventResponse
     */
    @PostMapping("/events")
    @PreAuthorize("hasAnyRole('ORGANIZER', 'ADMIN')")
    public ResponseEntity<EventResponse> createEvent(
            @Valid @RequestBody EventRequest eventRequest,
            Authentication authentication) {
        
        String organizerUsername = authentication.getName();
        EventResponse response = eventService.createEvent(eventRequest, organizerUsername);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Get organizer's own events
     * GET /organizer/events
     * @param authentication Authentication object (contains username)
     * @return List of EventResponse
     */
    @GetMapping("/events")
    @PreAuthorize("hasAnyRole('ORGANIZER', 'ADMIN')")
    public ResponseEntity<List<EventResponse>> getMyEvents(Authentication authentication) {
        String organizerUsername = authentication.getName();
        List<EventResponse> events = eventService.getEventsByOrganizer(organizerUsername);
        return ResponseEntity.ok(events);
    }

    /**
     * Get registered students for an event (only for events owned by the organizer)
     * GET /organizer/events/{eventId}/students
     * @param eventId Event ID
     * @param authentication Authentication object (contains username)
     * @return List of RegisteredStudentResponse
     */
    @GetMapping("/events/{eventId}/students")
    @PreAuthorize("hasAnyRole('ORGANIZER', 'ADMIN')")
    public ResponseEntity<List<RegisteredStudentResponse>> getRegisteredStudents(
            @PathVariable Long eventId,
            Authentication authentication) {
        
        String organizerUsername = authentication.getName();
        User organizer = userRepository.findByUsername(organizerUsername)
                .orElseThrow(() -> new RuntimeException("Organizer not found"));
        
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found"));
        
        // Verify that the organizer owns this event (unless admin)
        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        
        if (!isAdmin && !event.getOrganizer().getId().equals(organizer.getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        
        List<RegisteredStudentResponse> students = registrationService.getRegisteredStudents(eventId);
        return ResponseEntity.ok(students);
    }
}
