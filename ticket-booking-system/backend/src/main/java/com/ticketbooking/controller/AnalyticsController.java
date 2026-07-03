package com.ticketbooking.controller;

import com.ticketbooking.service.BookingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;

@RestController
@RequestMapping("/organiser/analytics")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:5173"})
public class AnalyticsController {
    @Autowired
    private BookingService bookingService;

    @GetMapping("/event/{eventId}/revenue")
    @PreAuthorize("hasRole('ORGANISER')")
    public ResponseEntity<BigDecimal> getEventRevenue(@PathVariable Long eventId) {
        BigDecimal revenue = bookingService.getEventRevenue(eventId);
        return ResponseEntity.ok(revenue);
    }
}
