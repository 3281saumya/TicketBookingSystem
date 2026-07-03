package com.ticketbooking.service;

import com.ticketbooking.dto.VenueRequest;
import com.ticketbooking.dto.VenueResponse;
import com.ticketbooking.entity.Venue;
import com.ticketbooking.repository.VenueRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class VenueService {
    @Autowired
    private VenueRepository venueRepository;

    public Venue createVenue(VenueRequest request) {
        Venue venue = new Venue();
        venue.setName(request.getName());
        venue.setCity(request.getCity());
        venue.setAddress(request.getAddress());
        venue.setTotalSeats(request.getTotalSeats());
        venue.setActive(true);
        venue.setCreatedAt(LocalDateTime.now());
        return venueRepository.save(venue);
    }

    public Venue getVenueById(Long id) {
        return venueRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Venue not found"));
    }

    public List<VenueResponse> getAllActiveVenues() {
        return venueRepository.findByActiveTrue().stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    public VenueResponse updateVenue(Long id, VenueRequest request) {
        Venue venue = getVenueById(id);
        venue.setName(request.getName());
        venue.setCity(request.getCity());
        venue.setAddress(request.getAddress());
        venue.setTotalSeats(request.getTotalSeats());
        venue.setUpdatedAt(LocalDateTime.now());
        venueRepository.save(venue);
        return convertToResponse(venue);
    }

    public void deleteVenue(Long id) {
        Venue venue = getVenueById(id);
        venue.setActive(false);
        venueRepository.save(venue);
    }

    private VenueResponse convertToResponse(Venue venue) {
        return new VenueResponse(
                venue.getId(),
                venue.getName(),
                venue.getCity(),
                venue.getAddress(),
                venue.getTotalSeats()
        );
    }
}
