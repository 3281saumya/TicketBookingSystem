package com.ticketbooking.repository;

import com.ticketbooking.entity.Seat;
import com.ticketbooking.entity.SeatStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface SeatRepository extends JpaRepository<Seat, Long> {
    Optional<Seat> findBySeatNumberAndVenueId(String seatNumber, Long venueId);
    List<Seat> findByVenueIdAndStatus(Long venueId, SeatStatus status);
    List<Seat> findBySeatCategoryIdAndStatus(Long seatCategoryId, SeatStatus status);
    List<Seat> findByVenueId(Long venueId);
    
    @Query("SELECT s FROM Seat s WHERE s.venue.id = :venueId AND s.status = :status AND s.seatCategory.id = :categoryId")
    List<Seat> findAvailableSeatsByVenueAndCategory(@Param("venueId") Long venueId, 
                                                     @Param("categoryId") Long categoryId, 
                                                     @Param("status") SeatStatus status);
}
