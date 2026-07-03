package com.ticketbooking.controller;

import com.ticketbooking.dto.HoldSeatsRequest;
import com.ticketbooking.dto.SeatHoldResponse;
import com.ticketbooking.service.SeatHoldService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/customer/seat-holds")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:5173"})
public class SeatHoldController {
    @Autowired
    private SeatHoldService seatHoldService;

    @PostMapping
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<List<SeatHoldResponse>> holdSeats(
            @RequestBody HoldSeatsRequest request,
            Authentication authentication) {
        List<SeatHoldResponse> holds = new ArrayList<>();
        for (Long seatId : request.getSeatIds()) {
            SeatHoldResponse hold = seatHoldService.holdSeat(authentication.getName(), seatId, request.getEventId());
            holds.add(hold);
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(holds);
    }

    @GetMapping
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<List<SeatHoldResponse>> getUserHolds(Authentication authentication) {
        List<SeatHoldResponse> holds = seatHoldService.getUserHolds(authentication.getName());
        return ResponseEntity.ok(holds);
    }

    @DeleteMapping("/{holdId}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<Void> releaseSeat(@PathVariable Long holdId) {
        seatHoldService.releaseSeat(holdId);
        return ResponseEntity.noContent().build();
    }
}
