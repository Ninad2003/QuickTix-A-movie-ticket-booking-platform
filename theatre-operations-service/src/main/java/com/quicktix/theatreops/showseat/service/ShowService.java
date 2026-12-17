package com.quicktix.theatreops.showseat.service;

import java.time.LocalDateTime;
import java.util.List;

import com.quicktix.theatreops.showseat.dto.request.CreateShowRequest;
import com.quicktix.theatreops.showseat.dto.response.ShowResponse;
import com.quicktix.theatreops.showseat.enums.ShowStatus;

public interface ShowService {
    
    ShowResponse createShow(CreateShowRequest request, Long createdBy);
    
    ShowResponse getShowById(String showId);
    
    List<ShowResponse> getShowsByMovie(Long movieId);
    
    List<ShowResponse> getShowsByTheatre(Long theatreId);
    
    List<ShowResponse> getShowsByDateRange(LocalDateTime startDate, LocalDateTime endDate, ShowStatus status);
    
    ShowResponse updateShowStatus(String showId, ShowStatus status);
    
    void deleteShow(String showId);
    
    void updateAvailableSeats(String showId, int bookedCount);

}
