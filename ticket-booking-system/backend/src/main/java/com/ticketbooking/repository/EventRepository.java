package com.ticketbooking.repository;

import com.ticketbooking.entity.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface EventRepository extends JpaRepository<Event, Long> {
    List<Event> findByActiveTrue();
    List<Event> findByActiveAndEventDateTimeAfter(Boolean active, LocalDateTime dateTime);
    List<Event> findByOrganizerId(Long organizerId);
    List<Event> findByVenueId(Long venueId);
    
    @Query("SELECT e FROM Event e WHERE e.active = true AND LOWER(e.title) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Event> searchByTitle(@Param("keyword") String keyword);
}
