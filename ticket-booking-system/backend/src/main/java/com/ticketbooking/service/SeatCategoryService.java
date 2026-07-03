package com.ticketbooking.service;

import com.ticketbooking.dto.SeatCategoryRequest;
import com.ticketbooking.dto.SeatCategoryResponse;
import com.ticketbooking.entity.Seat;
import com.ticketbooking.entity.SeatCategory;
import com.ticketbooking.entity.SeatStatus;
import com.ticketbooking.entity.Venue;
import com.ticketbooking.repository.SeatCategoryRepository;
import com.ticketbooking.repository.SeatRepository;
import com.ticketbooking.repository.VenueRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class SeatCategoryService {
    @Autowired
    private SeatCategoryRepository seatCategoryRepository;

    @Autowired
    private VenueRepository venueRepository;

    @Autowired
    private SeatRepository seatRepository;

    public SeatCategoryResponse createSeatCategory(Long venueId, SeatCategoryRequest request) {
        Venue venue = venueRepository.findById(venueId)
                .orElseThrow(() -> new RuntimeException("Venue not found"));

        SeatCategory category = new SeatCategory();
        category.setName(request.getName());
        category.setTotalSeats(request.getTotalSeats());
        category.setVenue(venue);
        category.setCreatedAt(LocalDateTime.now());

        SeatCategory savedCategory = seatCategoryRepository.save(category);

        createSeatsForCategory(savedCategory);

        return convertToResponse(savedCategory);
    }

    private void createSeatsForCategory(SeatCategory category) {
        for (int i = 1; i <= category.getTotalSeats(); i++) {
            Seat seat = new Seat();
            seat.setSeatNumber(category.getName() + "-" + i);
            seat.setStatus(SeatStatus.AVAILABLE);
            seat.setVenue(category.getVenue());
            seat.setSeatCategory(category);
            seat.setCreatedAt(LocalDateTime.now());
            seatRepository.save(seat);
        }
    }

    public List<SeatCategoryResponse> getSeatCategoriesByVenue(Long venueId) {
        return seatCategoryRepository.findByVenueId(venueId).stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    public SeatCategory getSeatCategoryById(Long id) {
        return seatCategoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Seat category not found"));
    }

    private SeatCategoryResponse convertToResponse(SeatCategory category) {
        return new SeatCategoryResponse(
                category.getId(),
                category.getName(),
                category.getTotalSeats()
        );
    }
}
