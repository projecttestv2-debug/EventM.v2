package com.campus.eventmanagement.dto;

import com.campus.eventmanagement.model.Event;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Event Response DTO
 * Response for event endpoints
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EventResponse {

    private Long id;
    private String title;
    private String description;
    private LocalDateTime date;
    private String venue;
    private String posterUrl;
    private String status;
    private String organizerName;
    private Long organizerId;
    private Integer registrationCount;
    private LocalDateTime createdAt;

    /**
     * Convert Event entity to EventResponse DTO
     */
    public static EventResponse fromEvent(Event event) {
        EventResponse response = new EventResponse();
        response.setId(event.getId());
        response.setTitle(event.getTitle());
        response.setDescription(event.getDescription());
        response.setDate(event.getDate());
        response.setVenue(event.getVenue());
        response.setPosterUrl(event.getPosterUrl());
        response.setStatus(event.getStatus().name());
        response.setOrganizerName(event.getOrganizer() != null ? event.getOrganizer().getUsername() : "N/A");
        response.setOrganizerId(event.getOrganizer() != null ? event.getOrganizer().getId() : null);
        response.setRegistrationCount(event.getRegistrations() != null ? event.getRegistrations().size() : 0);
        response.setCreatedAt(event.getCreatedAt());
        return response;
    }
}
