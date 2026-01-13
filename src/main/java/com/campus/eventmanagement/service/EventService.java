package com.campus.eventmanagement.service;

import com.campus.eventmanagement.dto.EventRequest;
import com.campus.eventmanagement.dto.EventResponse;
import com.campus.eventmanagement.exception.CustomException;
import com.campus.eventmanagement.model.Event;
import com.campus.eventmanagement.model.User;
import com.campus.eventmanagement.repository.EventRepository;
import com.campus.eventmanagement.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Event Service
 * Handles event-related business logic
 */
@Service
@RequiredArgsConstructor
public class EventService {

    private final EventRepository eventRepository;
    private final UserRepository userRepository;

    /**
     * Create new event
     * @param eventRequest Event request DTO
     * @param organizerUsername Organizer username
     * @return EventResponse
     * @throws CustomException if event creation fails
     */
    @Transactional
    public EventResponse createEvent(EventRequest eventRequest, String organizerUsername) {
        // Find organizer
        User organizer = userRepository.findByUsername(organizerUsername)
                .orElseThrow(() -> new CustomException("Organizer not found", HttpStatus.NOT_FOUND));

        // Validate event date is in the future
        if (eventRequest.getDate().isBefore(LocalDateTime.now())) {
            throw new CustomException("Event date must be in the future", HttpStatus.BAD_REQUEST);
        }

        // Create event
        Event event = new Event();
        event.setTitle(eventRequest.getTitle());
        event.setDescription(eventRequest.getDescription());
        event.setDate(eventRequest.getDate());
        event.setVenue(eventRequest.getVenue());
        event.setPosterUrl(eventRequest.getPosterUrl());
        event.setStatus(Event.EventStatus.PENDING);
        event.setOrganizer(organizer);
        event.setCreatedAt(LocalDateTime.now());
        event.setUpdatedAt(LocalDateTime.now());

        // Save event
        Event savedEvent = eventRepository.save(event);

        // Return event response
        return EventResponse.fromEvent(savedEvent);
    }

    /**
     * Get all events (for admin)
     * @return List of EventResponse
     */
    public List<EventResponse> getAllEvents() {
        List<Event> events = eventRepository.findAll();
        return events.stream()
                .map(EventResponse::fromEvent)
                .collect(Collectors.toList());
    }

    /**
     * Get events by organizer
     * @param organizerUsername Organizer username
     * @return List of EventResponse
     */
    public List<EventResponse> getEventsByOrganizer(String organizerUsername) {
        User organizer = userRepository.findByUsername(organizerUsername)
                .orElseThrow(() -> new CustomException("Organizer not found", HttpStatus.NOT_FOUND));

        List<Event> events = eventRepository.findByOrganizer(organizer);
        return events.stream()
                .map(EventResponse::fromEvent)
                .collect(Collectors.toList());
    }

    /**
     * Get approved events
     * @return List of EventResponse
     */
    public List<EventResponse> getApprovedEvents() {
        List<Event> events = eventRepository.findApprovedEventsOrderByDate();
        return events.stream()
                .map(EventResponse::fromEvent)
                .collect(Collectors.toList());
    }

    /**
     * Approve event
     * @param eventId Event ID
     * @return EventResponse
     * @throws CustomException if event not found or cannot be approved
     */
    @Transactional
    public EventResponse approveEvent(Long eventId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new CustomException("Event not found", HttpStatus.NOT_FOUND));

        event.setStatus(Event.EventStatus.APPROVED);
        event.setUpdatedAt(LocalDateTime.now());

        Event updatedEvent = eventRepository.save(event);
        return EventResponse.fromEvent(updatedEvent);
    }

    /**
     * Reject event
     * @param eventId Event ID
     * @return EventResponse
     * @throws CustomException if event not found
     */
    @Transactional
    public EventResponse rejectEvent(Long eventId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new CustomException("Event not found", HttpStatus.NOT_FOUND));

        event.setStatus(Event.EventStatus.REJECTED);
        event.setUpdatedAt(LocalDateTime.now());

        Event updatedEvent = eventRepository.save(event);
        return EventResponse.fromEvent(updatedEvent);
    }

    /**
     * Get event by ID
     * @param eventId Event ID
     * @return EventResponse
     * @throws CustomException if event not found
     */
    public EventResponse getEventById(Long eventId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new CustomException("Event not found", HttpStatus.NOT_FOUND));
        return EventResponse.fromEvent(event);
    }
}
