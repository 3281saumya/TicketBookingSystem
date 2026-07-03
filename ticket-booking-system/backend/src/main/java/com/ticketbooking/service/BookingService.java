package com.ticketbooking.service;

import com.ticketbooking.dto.BookingRequest;
import com.ticketbooking.dto.BookingResponse;
import com.ticketbooking.entity.*;
import com.ticketbooking.repository.*;
import com.ticketbooking.util.EmailService;
import com.ticketbooking.util.QRCodeGenerator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class BookingService {
    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private BookingSeatRepository bookingSeatRepository;

    @Autowired
    private SeatRepository seatRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private EventSeatPriceRepository eventSeatPriceRepository;

    @Autowired
    private SeatHoldRepository seatHoldRepository;

    @Autowired
    private QRCodeGenerator qrCodeGenerator;

    @Autowired
    private EmailService emailService;

    @Autowired
    private WaitlistService waitlistService;

    public BookingResponse createBooking(String userEmail, BookingRequest request) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Event event = eventRepository.findById(request.getEventId())
                .orElseThrow(() -> new RuntimeException("Event not found"));

        List<Seat> seats = request.getSeatIds().stream()
                .map(seatId -> seatRepository.findById(seatId)
                        .orElseThrow(() -> new RuntimeException("Seat not found")))
                .collect(Collectors.toList());

        validateSeatsCanBeBooked(seats, user.getId(), event.getId());

        BigDecimal totalPrice = calculateTotalPrice(seats, event);

        Booking booking = new Booking();
        booking.setBookingReference(generateBookingReference());
        booking.setUser(user);
        booking.setEvent(event);
        booking.setTotalPrice(totalPrice);
        booking.setCancelled(false);
        booking.setCreatedAt(LocalDateTime.now());

        Booking savedBooking = bookingRepository.save(booking);

        for (Seat seat : seats) {
            BookingSeat bookingSeat = new BookingSeat();
            bookingSeat.setBooking(savedBooking);
            bookingSeat.setSeat(seat);
            bookingSeatRepository.save(bookingSeat);

            seat.setStatus(SeatStatus.BOOKED);
            seatRepository.save(seat);

            releaseSeatHold(user.getId(), seat.getId(), event.getId());
        }

        byte[] qrCode = generateQRCode(booking);
        savedBooking.setQrCode(qrCode);
        bookingRepository.save(savedBooking);

        String qrCodeBase64 = Base64.getEncoder().encodeToString(qrCode);

        sendBookingConfirmationEmail(user, savedBooking, seats, qrCodeBase64);

        waitlistService.offerSeatsFromWaitlist(event.getId(), seats.get(0).getSeatCategory().getId());

        return convertToResponse(savedBooking, qrCodeBase64);
    }

    private void validateSeatsCanBeBooked(List<Seat> seats, Long userId, Long eventId) {
        for (Seat seat : seats) {
            if (!seat.getStatus().equals(SeatStatus.HELD) && !seat.getStatus().equals(SeatStatus.AVAILABLE)) {
                throw new RuntimeException("Seat " + seat.getSeatNumber() + " is not available");
            }

            SeatHold hold = seatHoldRepository.findByUserIdAndSeatIdAndEventId(userId, seat.getId(), eventId).orElse(null);
            if (hold == null || !hold.getActive() || hold.getHoldExpiryTime().isBefore(LocalDateTime.now())) {
                throw new RuntimeException("Seat " + seat.getSeatNumber() + " hold has expired. Please hold again.");
            }
        }
    }

    private BigDecimal calculateTotalPrice(List<Seat> seats, Event event) {
        BigDecimal totalPrice = BigDecimal.ZERO;

        for (Seat seat : seats) {
            EventSeatPrice price = eventSeatPriceRepository
                    .findByEventIdAndSeatCategoryId(event.getId(), seat.getSeatCategory().getId())
                    .orElseThrow(() -> new RuntimeException("Price not set for seat category"));
            totalPrice = totalPrice.add(price.getPrice());
        }

        return totalPrice;
    }

    private String generateBookingReference() {
        return "BK-" + System.currentTimeMillis() + "-" + UUID.randomUUID().toString().substring(0, 8);
    }

    private byte[] generateQRCode(Booking booking) {
        try {
            String qrData = "Booking Reference: " + booking.getBookingReference() + 
                          "\nEvent: " + booking.getEvent().getTitle() + 
                          "\nPrice: " + booking.getTotalPrice();
            return qrCodeGenerator.generateQRCode(qrData);
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate QR code", e);
        }
    }

    private void releaseSeatHold(Long userId, Long seatId, Long eventId) {
        seatHoldRepository.findByUserIdAndSeatIdAndEventId(userId, seatId, eventId).ifPresent(hold -> {
            hold.setActive(false);
            seatHoldRepository.save(hold);
        });
    }

    private void sendBookingConfirmationEmail(User user, Booking booking, List<Seat> seats, String qrCodeBase64) {
        String seatNumbers = seats.stream().map(Seat::getSeatNumber).collect(Collectors.joining(", "));
        emailService.sendBookingConfirmation(user.getEmail(), booking.getBookingReference(),
                booking.getEvent().getTitle(), seatNumbers, qrCodeBase64);
    }

    public BookingResponse getBookingById(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found"));

        String qrCodeBase64 = booking.getQrCode() != null ? 
                Base64.getEncoder().encodeToString(booking.getQrCode()) : "";

        return convertToResponse(booking, qrCodeBase64);
    }

    public List<BookingResponse> getUserBookings(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return bookingRepository.findByUserIdAndCancelledFalse(user.getId())
                .stream()
                .map(booking -> {
                    String qrCodeBase64 = booking.getQrCode() != null ? 
                            Base64.getEncoder().encodeToString(booking.getQrCode()) : "";
                    return convertToResponse(booking, qrCodeBase64);
                })
                .collect(Collectors.toList());
    }

    public void cancelBooking(String userEmail, Long bookingId) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found"));

        if (!booking.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized to cancel this booking");
        }

        if (booking.getCancelled()) {
            throw new RuntimeException("Booking is already cancelled");
        }

        booking.setCancelled(true);
        booking.setCancelledAt(LocalDateTime.now());
        bookingRepository.save(booking);

        List<BookingSeat> bookingSeats = bookingSeatRepository.findByBookingId(bookingId);
        for (BookingSeat bs : bookingSeats) {
            Seat seat = bs.getSeat();
            seat.setStatus(SeatStatus.CANCELLED);
            seatRepository.save(seat);

            waitlistService.offerSeatsFromWaitlist(booking.getEvent().getId(), seat.getSeatCategory().getId());
        }

        emailService.sendCancellationConfirmation(user.getEmail(), booking.getBookingReference());
    }

    public BigDecimal getEventRevenue(Long eventId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found"));

        return bookingRepository.findByEventId(eventId).stream()
                .filter(b -> !b.getCancelled())
                .map(Booking::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BookingResponse convertToResponse(Booking booking, String qrCodeBase64) {
        List<String> seatNumbers = bookingSeatRepository.findByBookingId(booking.getId())
                .stream()
                .map(bs -> bs.getSeat().getSeatNumber())
                .collect(Collectors.toList());

        BookingResponse response = new BookingResponse();
        response.setId(booking.getId());
        response.setBookingReference(booking.getBookingReference());
        response.setTotalPrice(booking.getTotalPrice());
        response.setEventTitle(booking.getEvent().getTitle());
        response.setBookingDate(booking.getCreatedAt());
        response.setSeatNumbers(seatNumbers);
        response.setQrCodeBase64(qrCodeBase64);
        return response;
    }
}
