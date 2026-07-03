package com.ticketbooking.service;

import com.ticketbooking.dto.SeatHoldResponse;
import com.ticketbooking.entity.Seat;
import com.ticketbooking.entity.SeatHold;
import com.ticketbooking.entity.SeatStatus;
import com.ticketbooking.entity.User;
import com.ticketbooking.repository.SeatHoldRepository;
import com.ticketbooking.repository.SeatRepository;
import com.ticketbooking.repository.UserRepository;
import com.ticketbooking.repository.EventRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class SeatHoldService {
    @Autowired
    private SeatHoldRepository seatHoldRepository;

    @Autowired
    private SeatRepository seatRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EventRepository eventRepository;

    @Value("${seat.hold.ttl:10}")
    private int holdTTLMinutes;

    public SeatHoldResponse holdSeat(String userEmail, Long seatId, Long eventId) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Seat seat = seatRepository.findById(seatId)
                .orElseThrow(() -> new RuntimeException("Seat not found"));

        if (!seat.getStatus().equals(SeatStatus.AVAILABLE)) {
            throw new RuntimeException("Seat is not available");
        }

        SeatHold existingHold = seatHoldRepository.findByUserIdAndSeatIdAndEventId(
                user.getId(), seat.getId(), eventId).orElse(null);

        if (existingHold != null && existingHold.getActive()) {
            throw new RuntimeException("Seat is already being held by you");
        }

        SeatHold seatHold = new SeatHold();
        seatHold.setUser(user);
        seatHold.setSeat(seat);
        seatHold.setEvent(eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found")));
        seatHold.setHoldExpiryTime(LocalDateTime.now().plusMinutes(holdTTLMinutes));
        seatHold.setActive(true);
        seatHold.setCreatedAt(LocalDateTime.now());

        SeatHold savedHold = seatHoldRepository.save(seatHold);

        seat.setStatus(SeatStatus.HELD);
        seatRepository.save(seat);

        return convertToResponse(savedHold);
    }

    public void releaseSeat(Long seatHoldId) {
        SeatHold seatHold = seatHoldRepository.findById(seatHoldId)
                .orElseThrow(() -> new RuntimeException("Seat hold not found"));

        if (seatHold.getActive()) {
            seatHold.setActive(false);
            seatHoldRepository.save(seatHold);

            Seat seat = seatHold.getSeat();
            seat.setStatus(SeatStatus.AVAILABLE);
            seatRepository.save(seat);
        }
    }

    public void releaseExpiredHolds() {
        LocalDateTime now = LocalDateTime.now();
        List<SeatHold> expiredHolds = seatHoldRepository.findExpiredHolds(now);

        for (SeatHold hold : expiredHolds) {
            hold.setActive(false);
            seatHoldRepository.save(hold);

            Seat seat = hold.getSeat();
            seat.setStatus(SeatStatus.AVAILABLE);
            seatRepository.save(seat);
        }
    }

    public List<SeatHoldResponse> getUserHolds(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return seatHoldRepository.findByUserId(user.getId())
                .stream()
                .filter(SeatHold::getActive)
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    private SeatHoldResponse convertToResponse(SeatHold seatHold) {
        return new SeatHoldResponse(
                seatHold.getId(),
                seatHold.getSeat().getId(),
                seatHold.getSeat().getSeatNumber(),
                seatHold.getHoldExpiryTime()
        );
    }
}
