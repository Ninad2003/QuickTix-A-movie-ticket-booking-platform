package com.quicktix.theatreops.showseat.service;

import com.quicktix.theatreops.showseat.dto.request.ConfirmSeatsRequest;
import com.quicktix.theatreops.showseat.dto.request.LockSeatsRequest;
import com.quicktix.theatreops.showseat.dto.request.UnlockSeatsRequest;
import com.quicktix.theatreops.showseat.dto.response.LockSeatsResponse;

public interface SeatLockService {
    
    LockSeatsResponse lockSeats(LockSeatsRequest request);
    
    void unlockSeats(UnlockSeatsRequest request);
    
    void confirmSeats(ConfirmSeatsRequest request);
    
    void expireLocks(String showId);
}