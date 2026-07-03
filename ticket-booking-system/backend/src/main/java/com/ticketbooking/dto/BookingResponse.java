package com.ticketbooking.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookingResponse {
    private Long id;
    private String bookingReference;
    private BigDecimal totalPrice;
    private String eventTitle;
    private LocalDateTime bookingDate;
    private List<String> seatNumbers;
    private String qrCodeBase64;
}
