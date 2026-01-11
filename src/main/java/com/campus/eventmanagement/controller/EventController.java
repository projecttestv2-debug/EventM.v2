package com.campus.eventmanagement.controller;

import com.campus.eventmanagement.dto.EventResponse;
import com.campus.eventmanagement.service.EventService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Event Controller
 * Handles public event endpoints
 */
@RestController
@RequestMapping("/events")
@RequiredArgsConstructor
public class EventController {

    private final EventService eventService;

    /**
     * Get all approved events
     * GET /events/approved
     * @return List of approved EventResponse
     */
    @GetMapping("/approved")
    @PreAuthorize("hasAnyRole('STUDENT', 'ADMIN', 'ORGANIZER')")
    public ResponseEntity<List<EventResponse>> getApprovedEvents() {
        List<EventResponse> events = eventService.getApprovedEvents();
        return ResponseEntity.ok(events);
    }
}
