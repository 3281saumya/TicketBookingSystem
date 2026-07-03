package com.ticketbooking.repository;

import com.ticketbooking.entity.EventSeatPrice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface EventSeatPriceRepository extends JpaRepository<EventSeatPrice, Long> {
    List<EventSeatPrice> findByEventId(Long eventId);
    Optional<EventSeatPrice> findByEventIdAndSeatCategoryId(Long eventId, Long seatCategoryId);
}
