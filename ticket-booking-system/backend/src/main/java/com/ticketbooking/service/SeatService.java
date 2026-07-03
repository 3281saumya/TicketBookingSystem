package com.ticketbooking.service;

import com.ticketbooking.dto.SeatResponse;
import com.ticketbooking.entity.Seat;
import com.ticketbooking.entity.SeatStatus;
import com.ticketbooking.repository.SeatRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class SeatService {
    @Autowired
    private SeatRepository seatRepository;

    public Seat getSeatById(Long id) {
        return seatRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Seat not found"));
    }

    public List<SeatResponse> getAvailableSeatsByVenueAndCategory(Long venueId, Long categoryId) {
        return seatRepository.findAvailableSeatsByVenueAndCategory(venueId, categoryId, SeatStatus.AVAILABLE)
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    public List<SeatResponse> getAllSeatsByVenue(Long venueId) {
        return seatRepository.findByVenueId(venueId)
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    public void updateSeatStatus(Long seatId, SeatStatus status) {
        Seat seat = getSeatById(seatId);
        seat.setStatus(status);
        seatRepository.save(seat);
    }

    private SeatResponse convertToResponse(Seat seat) {
        return new SeatResponse(
                seat.getId(),
                seat.getSeatNumber(),
                seat.getStatus(),
                seat.getSeatCategory().getName()
        );
    }
}
