package com.ticketbooking.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SeatHoldResponse {
    private Long id;
    private Long seatId;
    private String seatNumber;
    private LocalDateTime holdExpiryTime;
}
