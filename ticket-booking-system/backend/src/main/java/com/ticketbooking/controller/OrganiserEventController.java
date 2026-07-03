package com.ticketbooking.controller;

import com.ticketbooking.dto.EventPricingRequest;
import com.ticketbooking.dto.EventRequest;
import com.ticketbooking.dto.EventResponse;
import com.ticketbooking.service.EventService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/organiser/events")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:5173"})
public class OrganiserEventController {
    @Autowired
    private EventService eventService;

    @PostMapping
    @PreAuthorize("hasRole('ORGANISER')")
    public ResponseEntity<EventResponse> createEvent(@RequestBody EventRequest request, Authentication authentication) {
        EventResponse response = eventService.createEvent(authentication.getName(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/{eventId}/pricing")
    @PreAuthorize("hasRole('ORGANISER')")
    public ResponseEntity<Void> setEventPricing(@PathVariable Long eventId, @RequestBody List<EventPricingRequest> requests) {
        eventService.setEventPricing(eventId, requests);
        return ResponseEntity.ok().build();
    }

    @GetMapping
    @PreAuthorize("hasRole('ORGANISER')")
    public ResponseEntity<List<EventResponse>> getOrganizerEvents(Authentication authentication) {
        List<EventResponse> events = eventService.getEventsByOrganizer(authentication.getName());
        return ResponseEntity.ok(events);
    }

    @GetMapping("/{eventId}")
    public ResponseEntity<EventResponse> getEventById(@PathVariable Long eventId) {
        EventResponse response = eventService.getEventResponseById(eventId);
        return ResponseEntity.ok(response);
    }
}
