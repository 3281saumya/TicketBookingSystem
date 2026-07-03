package com.ticketbooking.config;

import com.ticketbooking.service.SeatHoldService;
import com.ticketbooking.service.WaitlistService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ScheduledTasks {
    @Autowired
    private SeatHoldService seatHoldService;

    @Autowired
    private WaitlistService waitlistService;

    @Scheduled(fixedRate = 60000)
    public void releaseExpiredHolds() {
        seatHoldService.releaseExpiredHolds();
    }

    @Scheduled(fixedRate = 60000)
    public void expireUnusedOffers() {
        waitlistService.expireUnusedOffers();
    }
}
