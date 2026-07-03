package com.ticketbooking.repository;

import com.ticketbooking.entity.SeatHold;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface SeatHoldRepository extends JpaRepository<SeatHold, Long> {
    Optional<SeatHold> findByUserIdAndSeatIdAndEventId(Long userId, Long seatId, Long eventId);
    List<SeatHold> findByUserId(Long userId);
    List<SeatHold> findByEventId(Long eventId);
    List<SeatHold> findByActiveTrue();
    
    @Query("SELECT sh FROM SeatHold sh WHERE sh.active = true AND sh.holdExpiryTime < :currentTime")
    List<SeatHold> findExpiredHolds(@Param("currentTime") LocalDateTime currentTime);
}
