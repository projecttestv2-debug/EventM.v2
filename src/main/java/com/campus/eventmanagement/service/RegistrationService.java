package com.campus.eventmanagement.service;

import com.campus.eventmanagement.dto.RegisteredStudentResponse;
import com.campus.eventmanagement.exception.CustomException;
import com.campus.eventmanagement.model.Event;
import com.campus.eventmanagement.model.EventRegistration;
import com.campus.eventmanagement.model.User;
import com.campus.eventmanagement.repository.EventRepository;
import com.campus.eventmanagement.repository.RegistrationRepository;
import com.campus.eventmanagement.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Registration Service
 * Handles event registration business logic
 */
@Service
@RequiredArgsConstructor
public class RegistrationService {

    private final RegistrationRepository registrationRepository;
    private final EventRepository eventRepository;
    private final UserRepository userRepository;

    /**
     * Register student for event
     * @param eventId Event ID
     * @param studentUsername Student username
     * @return EventRegistration
     * @throws CustomException if registration fails
     */
    @Transactional
    public EventRegistration registerForEvent(Long eventId, String studentUsername) {
        // Find student
        User student = userRepository.findByUsername(studentUsername)
                .orElseThrow(() -> new CustomException("Student not found", HttpStatus.NOT_FOUND));

        // Find event
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new CustomException("Event not found", HttpStatus.NOT_FOUND));

        // Check if event is approved
        if (event.getStatus() != Event.EventStatus.APPROVED) {
            throw new CustomException("Cannot register for event that is not approved", HttpStatus.BAD_REQUEST);
        }

        // Check if student is already registered
        if (registrationRepository.existsByStudentAndEvent(student, event)) {
            throw new CustomException("Student is already registered for this event", HttpStatus.BAD_REQUEST);
        }

        // Create registration
        EventRegistration registration = new EventRegistration();
        registration.setStudent(student);
        registration.setEvent(event);
        registration.setRegisteredAt(LocalDateTime.now());

        // Save registration
        return registrationRepository.save(registration);
    }

    /**
     * Check if student is registered for event
     * @param eventId Event ID
     * @param studentUsername Student username
     * @return true if registered, false otherwise
     */
    public boolean isRegistered(Long eventId, String studentUsername) {
        User student = userRepository.findByUsername(studentUsername)
                .orElseThrow(() -> new CustomException("Student not found", HttpStatus.NOT_FOUND));

        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new CustomException("Event not found", HttpStatus.NOT_FOUND));

        return registrationRepository.existsByStudentAndEvent(student, event);
    }

    /**
     * Get all registered students for an event
     * @param eventId Event ID
     * @return List of RegisteredStudentResponse
     * @throws CustomException if event not found
     */
    public List<RegisteredStudentResponse> getRegisteredStudents(Long eventId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new CustomException("Event not found", HttpStatus.NOT_FOUND));

        List<EventRegistration> registrations = registrationRepository.findByEvent(event);
        return registrations.stream()
                .map(RegisteredStudentResponse::fromRegistration)
                .collect(Collectors.toList());
    }
}
