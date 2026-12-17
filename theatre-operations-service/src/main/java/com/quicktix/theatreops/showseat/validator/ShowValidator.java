package com.quicktix.theatreops.showseat.validator;

import java.time.LocalDateTime;

import org.springframework.stereotype.Component;

import com.quicktix.theatreops.showseat.dto.request.CreateShowRequest;
import com.quicktix.theatreops.showseat.exception.BookingNotAllowedException;
import com.quicktix.theatreops.showseat.exception.ShowOverlapException;
import com.quicktix.theatreops.showseat.model.document.Show;
import com.quicktix.theatreops.showseat.repository.ShowRepository;
import com.quicktix.theatreops.showseat.util.DateTimeUtil;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class ShowValidator {

    private final ShowRepository showRepository;

    public void validateShowTiming(CreateShowRequest request) {
        if (request.getStartTime() == null || request.getEndTime() == null) {
            throw new IllegalArgumentException("Start time and end time are required");
        }
        if (!request.getStartTime().isBefore(request.getEndTime())) {
            throw new IllegalArgumentException("Start time must be before end time");
        }

        if (!DateTimeUtil.isInFuture(request.getStartTime())) {
            throw new IllegalArgumentException("Start time must be in the future");
        }
    }

    public void validateNoOverlap(CreateShowRequest request) {
        boolean hasOverlap = showRepository.existsByScreenIdAndStartTimeLessThanEqualAndEndTimeGreaterThanEqual(
                request.getScreenId(),
                request.getEndTime(),
                request.getStartTime()
        );

        if (hasOverlap) {
            throw new ShowOverlapException(
                "Another show is already scheduled for this screen during the specified time");
        }
    }

    public void validateBookingAllowed(Show show) {
        if (!show.getBookingEnabled()) {
            throw new BookingNotAllowedException("Booking is not enabled for this show");
        }

        if (LocalDateTime.now().isAfter(show.getBookingCutoffTime())) {
            throw new BookingNotAllowedException("Booking cutoff time has passed for this show");
        }

        if (LocalDateTime.now().isAfter(show.getStartTime())) {
            throw new BookingNotAllowedException("Cannot book seats for a show that has already started");
        }
    }
}
