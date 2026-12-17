package com.quicktix.theatreops.showseat.service;

import com.quicktix.theatreops.showseat.dto.response.SeatAvailabilityResponse;

public interface SeatAvailabilityService {

    SeatAvailabilityResponse getSeatAvailability(String showId);

    boolean isSeatAvailable(String showId, String seatNo);

    /**
     * Returns a Base64 encoded bitmask of seat statuses.
     */
    String getCompressedAvailability(String showId);
}