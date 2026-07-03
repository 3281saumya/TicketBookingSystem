package com.ticketbooking.controller;

import com.ticketbooking.dto.SeatResponse;
import com.ticketbooking.service.SeatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/seats")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:5173"})
public class SeatController {
    @Autowired
    private SeatService seatService;

    @GetMapping("/venue/{venueId}")
    public ResponseEntity<List<SeatResponse>> getAllSeatsByVenue(@PathVariable Long venueId) {
        List<SeatResponse> seats = seatService.getAllSeatsByVenue(venueId);
        return ResponseEntity.ok(seats);
    }

    @GetMapping("/available")
    public ResponseEntity<List<SeatResponse>> getAvailableSeats(
            @RequestParam Long venueId,
            @RequestParam Long categoryId) {
        List<SeatResponse> seats = seatService.getAvailableSeatsByVenueAndCategory(venueId, categoryId);
        return ResponseEntity.ok(seats);
    }
}
