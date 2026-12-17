package com.quicktix.theatreops.showseat.service;

import java.util.List;

import com.quicktix.theatreops.showseat.dto.request.CreateLayoutRequest;
import com.quicktix.theatreops.showseat.dto.response.SeatLayoutResponse;

public interface SeatLayoutService {

    SeatLayoutResponse createLayout(CreateLayoutRequest request, Long createdBy);

    SeatLayoutResponse getLayoutById(String layoutId);

    List<SeatLayoutResponse> getLayoutsByScreen(Long screenId);

    SeatLayoutResponse getActiveLayoutByScreen(Long screenId);

    SeatLayoutResponse deactivateLayout(String layoutId);

    void deleteLayout(String layoutId);

    /**
     * Get all layouts created by a specific owner (reusable templates)
     */
    List<SeatLayoutResponse> getLayoutsByOwner(Long ownerId);

    /**
     * Get all active layouts (for admin/fallback)
     */
    List<SeatLayoutResponse> getAllLayouts();
}