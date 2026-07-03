package com.ticketbooking.controller;

import com.ticketbooking.dto.VenueRequest;
import com.ticketbooking.dto.VenueResponse;
import com.ticketbooking.service.VenueService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/admin/venues")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:5173"})
public class AdminVenueController {
    @Autowired
    private VenueService venueService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<VenueResponse> createVenue(@RequestBody VenueRequest request) {
        venueService.createVenue(request);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<VenueResponse> updateVenue(@PathVariable Long id, @RequestBody VenueRequest request) {
        VenueResponse venue = venueService.updateVenue(id, request);
        return ResponseEntity.ok(venue);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteVenue(@PathVariable Long id) {
        venueService.deleteVenue(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public ResponseEntity<List<VenueResponse>> getAllVenues() {
        List<VenueResponse> venues = venueService.getAllActiveVenues();
        return ResponseEntity.ok(venues);
    }
}
