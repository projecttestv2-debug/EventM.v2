package com.campus.eventmanagement.controller;

import com.campus.eventmanagement.dto.EventResponse;
import com.campus.eventmanagement.service.EventService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Admin Controller
 * Handles admin-only endpoints
 */
@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final EventService eventService;

    /**
     * Get all events (pending & approved)
     * GET /admin/events
     * @return List of EventResponse
     */
    @GetMapping("/events")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<EventResponse>> getAllEvents() {
        List<EventResponse> events = eventService.getAllEvents();
        return ResponseEntity.ok(events);
    }

    /**
     * Approve event
     * PUT /admin/approve/{eventId}
     * @param eventId Event ID
     * @return EventResponse
     */
    @PutMapping("/approve/{eventId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<EventResponse> approveEvent(@PathVariable Long eventId) {
        EventResponse response = eventService.approveEvent(eventId);
        return ResponseEntity.ok(response);
    }

    /**
     * Reject event
     * PUT /admin/reject/{eventId}
     * @param eventId Event ID
     * @return EventResponse
     */
    @PutMapping("/reject/{eventId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<EventResponse> rejectEvent(@PathVariable Long eventId) {
        EventResponse response = eventService.rejectEvent(eventId);
        return ResponseEntity.ok(response);
    }
}
