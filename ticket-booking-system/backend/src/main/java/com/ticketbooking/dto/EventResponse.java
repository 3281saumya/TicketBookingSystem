package com.ticketbooking.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EventResponse {
    private Long id;
    private String title;
    private String description;
    private LocalDateTime eventDateTime;
    private Long venueId;
    private String venueName;
    private List<SeatPriceInfo> seatPrices;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SeatPriceInfo {
        private Long categoryId;
        private String categoryName;
        private java.math.BigDecimal price;
    }
}
