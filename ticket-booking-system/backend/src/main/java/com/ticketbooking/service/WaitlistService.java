package com.ticketbooking.service;

import com.ticketbooking.dto.WaitlistRequest;
import com.ticketbooking.entity.*;
import com.ticketbooking.repository.*;
import com.ticketbooking.util.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class WaitlistService {
    @Autowired
    private WaitlistRepository waitlistRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private SeatCategoryRepository seatCategoryRepository;

    @Autowired
    private SeatRepository seatRepository;

    @Autowired
    private EmailService emailService;

    public void joinWaitlist(String userEmail, WaitlistRequest request) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Event event = eventRepository.findById(request.getEventId())
                .orElseThrow(() -> new RuntimeException("Event not found"));

        SeatCategory seatCategory = seatCategoryRepository.findById(request.getSeatCategoryId())
                .orElseThrow(() -> new RuntimeException("Seat category not found"));

        if (waitlistRepository.findByUserIdAndEventIdAndSeatCategoryId(user.getId(), event.getId(), seatCategory.getId()).isPresent()) {
            throw new RuntimeException("User is already on the waitlist for this category");
        }

        List<Waitlist> existingQueue = waitlistRepository.findQueueForEventCategory(event.getId(), seatCategory.getId());

        Waitlist waitlist = new Waitlist();
        waitlist.setUser(user);
        waitlist.setEvent(event);
        waitlist.setSeatCategory(seatCategory);
        waitlist.setQueuePosition(existingQueue.size() + 1);
        waitlist.setActive(true);
        waitlist.setOffered(false);
        waitlist.setCreatedAt(LocalDateTime.now());

        waitlistRepository.save(waitlist);
    }

    public void offerSeatsFromWaitlist(Long eventId, Long categoryId) {
        List<Waitlist> queue = waitlistRepository.findQueueForEventCategory(eventId, categoryId);

        for (Waitlist waitlistEntry : queue) {
            if (!waitlistEntry.getOffered()) {
                List<Seat> availableSeats = seatRepository.findAvailableSeatsByVenueAndCategory(
                        waitlistEntry.getEvent().getVenue().getId(),
                        categoryId,
                        SeatStatus.AVAILABLE
                );

                if (!availableSeats.isEmpty()) {
                    waitlistEntry.setOffered(true);
                    waitlistEntry.setOfferExpiryTime(LocalDateTime.now().plusMinutes(5));
                    waitlistRepository.save(waitlistEntry);

                    String bookingLink = "http://localhost:3000/booking-offer/" + waitlistEntry.getId();
                    emailService.sendWaitlistOffer(
                            waitlistEntry.getUser().getEmail(),
                            waitlistEntry.getEvent().getTitle(),
                            waitlistEntry.getSeatCategory().getName(),
                            bookingLink,
                            waitlistEntry.getOfferExpiryTime().toString()
                    );
                }
            }
        }
    }

    public void expireUnusedOffers() {
        List<Waitlist> offeredWaitlists = waitlistRepository.findByOfferExpiryTimeIsNotNullAndActiveTrue();

        for (Waitlist waitlist : offeredWaitlists) {
            if (waitlist.getOfferExpiryTime().isBefore(LocalDateTime.now())) {
                waitlist.setActive(false);
                waitlist.setOffered(false);
                waitlistRepository.save(waitlist);

                reorderQueue(waitlist.getEvent().getId(), waitlist.getSeatCategory().getId());
            }
        }
    }

    private void reorderQueue(Long eventId, Long categoryId) {
        List<Waitlist> queue = waitlistRepository.findQueueForEventCategory(eventId, categoryId);

        int position = 1;
        for (Waitlist waitlist : queue) {
            if (waitlist.getActive()) {
                waitlist.setQueuePosition(position);
                waitlistRepository.save(waitlist);
                position++;
            }
        }
    }

    public void removeFromWaitlist(String userEmail, Long eventId, Long categoryId) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Waitlist waitlist = waitlistRepository.findByUserIdAndEventIdAndSeatCategoryId(user.getId(), eventId, categoryId)
                .orElseThrow(() -> new RuntimeException("User is not on the waitlist"));

        waitlist.setActive(false);
        waitlistRepository.save(waitlist);

        reorderQueue(eventId, categoryId);
    }
}
