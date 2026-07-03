package com.ticketbooking.controller;

import com.ticketbooking.dto.WaitlistRequest;
import com.ticketbooking.service.WaitlistService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/customer/waitlist")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:5173"})
public class WaitlistController {
    @Autowired
    private WaitlistService waitlistService;

    @PostMapping
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<Void> joinWaitlist(
            @RequestBody WaitlistRequest request,
            Authentication authentication) {
        waitlistService.joinWaitlist(authentication.getName(), request);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @DeleteMapping
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<Void> removeFromWaitlist(
            @RequestParam Long eventId,
            @RequestParam Long categoryId,
            Authentication authentication) {
        waitlistService.removeFromWaitlist(authentication.getName(), eventId, categoryId);
        return ResponseEntity.noContent().build();
    }
}
