package com.quicktix.ticketing.booking.client;

import com.quicktix.ticketing.booking.dto.seat.*;

public interface SeatClient {

	LockSeatsResponseDto lockSeats(LockSeatsRequestDto request);

	void confirmSeats(ConfirmSeatsRequestDto request);

	void unlockSeats(UnlockSeatsRequestDto request);
}