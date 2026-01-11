package com.campus.eventmanagement.repository;

import com.campus.eventmanagement.model.Event;
import com.campus.eventmanagement.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Event Repository
 * JPA repository for Event entity
 */
@Repository
public interface EventRepository extends JpaRepository<Event, Long> {

    /**
     * Find all events by organizer
     * @param organizer Organizer user
     * @return List of events
     */
    List<Event> findByOrganizer(User organizer);

    /**
     * Find all events by status
     * @param status Event status
     * @return List of events
     */
    List<Event> findByStatus(Event.EventStatus status);

    /**
     * Find events by organizer and status
     * @param organizer Organizer user
     * @param status Event status
     * @return List of events
     */
    List<Event> findByOrganizerAndStatus(User organizer, Event.EventStatus status);

    /**
     * Find approved events ordered by date
     * @return List of approved events
     */
    @Query("SELECT e FROM Event e WHERE e.status = 'APPROVED' ORDER BY e.date ASC")
    List<Event> findApprovedEventsOrderByDate();

    /**
     * Find event by ID with organizer loaded
     * @param id Event ID
     * @return Optional Event
     */
    @Query("SELECT e FROM Event e JOIN FETCH e.organizer WHERE e.id = :id")
    Optional<Event> findByIdWithOrganizer(Long id);
}
