package com.ticketbooking.repository;

import com.ticketbooking.entity.Waitlist;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface WaitlistRepository extends JpaRepository<Waitlist, Long> {
    List<Waitlist> findByEventIdAndSeatCategoryIdAndActiveTrue(Long eventId, Long seatCategoryId);
    
    @Query("SELECT w FROM Waitlist w WHERE w.event.id = :eventId AND w.seatCategory.id = :categoryId AND w.active = true ORDER BY w.queuePosition ASC")
    List<Waitlist> findQueueForEventCategory(@Param("eventId") Long eventId, @Param("categoryId") Long categoryId);
    
    Optional<Waitlist> findByUserIdAndEventIdAndSeatCategoryId(Long userId, Long eventId, Long seatCategoryId);
    
    List<Waitlist> findByUserId(Long userId);
    
    List<Waitlist> findByOfferExpiryTimeIsNotNullAndActiveTrue();
}
