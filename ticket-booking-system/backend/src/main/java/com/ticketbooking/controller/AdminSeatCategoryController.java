package com.ticketbooking.controller;

import com.ticketbooking.dto.SeatCategoryRequest;
import com.ticketbooking.dto.SeatCategoryResponse;
import com.ticketbooking.service.SeatCategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/admin/seat-categories")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:5173"})
public class AdminSeatCategoryController {
    @Autowired
    private SeatCategoryService seatCategoryService;

    @PostMapping("/venue/{venueId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<SeatCategoryResponse> createSeatCategory(
            @PathVariable Long venueId,
            @RequestBody SeatCategoryRequest request) {
        SeatCategoryResponse response = seatCategoryService.createSeatCategory(venueId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/venue/{venueId}")
    public ResponseEntity<List<SeatCategoryResponse>> getSeatCategoriesByVenue(@PathVariable Long venueId) {
        List<SeatCategoryResponse> categories = seatCategoryService.getSeatCategoriesByVenue(venueId);
        return ResponseEntity.ok(categories);
    }
}
