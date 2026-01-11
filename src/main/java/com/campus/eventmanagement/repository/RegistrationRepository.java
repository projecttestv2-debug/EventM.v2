package com.campus.eventmanagement.repository;

import com.campus.eventmanagement.model.Event;
import com.campus.eventmanagement.model.EventRegistration;
import com.campus.eventmanagement.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Event Registration Repository
 * JPA repository for EventRegistration entity
 */
@Repository
public interface RegistrationRepository extends JpaRepository<EventRegistration, Long> {

    /**
     * Find registration by student and event
     * @param student Student user
     * @param event Event
     * @return Optional EventRegistration
     */
    Optional<EventRegistration> findByStudentAndEvent(User student, Event event);

    /**
     * Check if student is already registered for event
     * @param student Student user
     * @param event Event
     * @return true if registered, false otherwise
     */
    boolean existsByStudentAndEvent(User student, Event event);

    /**
     * Find all registrations by student
     * @param student Student user
     * @return List of registrations
     */
    List<EventRegistration> findByStudent(User student);

    /**
     * Find all registrations for an event
     * @param event Event
     * @return List of registrations
     */
    List<EventRegistration> findByEvent(Event event);

    /**
     * Count registrations for an event
     * @param event Event
     * @return Number of registrations
     */
    long countByEvent(Event event);
}
