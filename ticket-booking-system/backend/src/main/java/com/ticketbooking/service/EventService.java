package com.ticketbooking.service;

import com.ticketbooking.dto.EventPricingRequest;
import com.ticketbooking.dto.EventRequest;
import com.ticketbooking.dto.EventResponse;
import com.ticketbooking.entity.Event;
import com.ticketbooking.entity.EventSeatPrice;
import com.ticketbooking.entity.SeatCategory;
import com.ticketbooking.entity.User;
import com.ticketbooking.repository.EventRepository;
import com.ticketbooking.repository.EventSeatPriceRepository;
import com.ticketbooking.repository.UserRepository;
import com.ticketbooking.repository.VenueRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class EventService {
    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private EventSeatPriceRepository eventSeatPriceRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private VenueRepository venueRepository;

    @Autowired
    private SeatCategoryService seatCategoryService;

    public EventResponse createEvent(String organizerEmail, EventRequest request) {
        User organizer = userRepository.findByEmail(organizerEmail)
                .orElseThrow(() -> new RuntimeException("Organizer not found"));

        Event event = new Event();
        event.setTitle(request.getTitle());
        event.setDescription(request.getDescription());
        event.setEventDateTime(request.getEventDateTime());
        event.setOrganizer(organizer);
        event.setVenue(venueRepository.findById(request.getVenueId())
                .orElseThrow(() -> new RuntimeException("Venue not found")));
        event.setActive(true);
        event.setCreatedAt(LocalDateTime.now());

        Event savedEvent = eventRepository.save(event);
        return convertToResponse(savedEvent);
    }

    public void setEventPricing(Long eventId, List<EventPricingRequest> pricingRequests) {
        Event event = getEventById(eventId);

        for (EventPricingRequest request : pricingRequests) {
            SeatCategory category = seatCategoryService.getSeatCategoryById(request.getSeatCategoryId());

            EventSeatPrice price = new EventSeatPrice();
            price.setEvent(event);
            price.setSeatCategory(category);
            price.setPrice(request.getPrice());
            price.setCreatedAt(LocalDateTime.now());

            eventSeatPriceRepository.save(price);
        }
    }

    public Event getEventById(Long id) {
        return eventRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Event not found"));
    }

    public List<EventResponse> getAllActiveEvents() {
        LocalDateTime now = LocalDateTime.now();
        return eventRepository.findByActiveAndEventDateTimeAfter(true, now)
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    public List<EventResponse> getEventsByOrganizer(String organizerEmail) {
        User organizer = userRepository.findByEmail(organizerEmail)
                .orElseThrow(() -> new RuntimeException("Organizer not found"));

        return eventRepository.findByOrganizerId(organizer.getId())
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    public List<EventResponse> searchEvents(String keyword) {
        return eventRepository.searchByTitle(keyword)
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    public EventResponse getEventResponseById(Long id) {
        return convertToResponse(getEventById(id));
    }

    private EventResponse convertToResponse(Event event) {
        List<EventResponse.SeatPriceInfo> prices = eventSeatPriceRepository.findByEventId(event.getId())
                .stream()
                .map(esp -> new EventResponse.SeatPriceInfo(
                        esp.getSeatCategory().getId(),
                        esp.getSeatCategory().getName(),
                        esp.getPrice()
                ))
                .collect(Collectors.toList());

        EventResponse response = new EventResponse();
        response.setId(event.getId());
        response.setTitle(event.getTitle());
        response.setDescription(event.getDescription());
        response.setEventDateTime(event.getEventDateTime());
        response.setVenueId(event.getVenue().getId());
        response.setVenueName(event.getVenue().getName());
        response.setSeatPrices(prices);
        return response;
    }
}
