package com.campus.eventmanagement.controller;

import com.campus.eventmanagement.dto.EventRequest;
import com.campus.eventmanagement.dto.EventResponse;
import com.campus.eventmanagement.service.EventService;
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
}
