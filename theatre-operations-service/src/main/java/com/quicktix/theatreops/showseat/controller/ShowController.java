package com.quicktix.theatreops.showseat.controller;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.quicktix.theatreops.showseat.dto.request.CreateShowRequest;
import com.quicktix.theatreops.showseat.dto.response.ShowResponse;
import com.quicktix.theatreops.showseat.enums.ShowStatus;
import com.quicktix.theatreops.showseat.service.ShowService;
import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/api/shows")
@RequiredArgsConstructor
public class ShowController {

    private final ShowService showService;

    /*
     * ============================================================
     * CREATE SHOW (THEATRE_OWNER or ADMIN only)
     * ============================================================
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'THEATRE_OWNER')")
    public ResponseEntity<ShowResponse> createShow(
            @Valid @RequestBody CreateShowRequest request,
            @RequestHeader("X-User-Id") Long createdBy) {
        log.info("Creating show for user: {}", createdBy);
        ShowResponse response = showService.createShow(request, createdBy);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /*
     * ============================================================
     * GET SHOWS (Public)
     * ============================================================
     */
    @GetMapping("/{showId}")
    public ResponseEntity<ShowResponse> getShowById(@PathVariable String showId) {
        ShowResponse response = showService.getShowById(showId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/movie/{movieId}")
    public ResponseEntity<List<ShowResponse>> getShowsByMovie(@PathVariable Long movieId) {
        List<ShowResponse> shows = showService.getShowsByMovie(movieId);
        return ResponseEntity.ok(shows);
    }

    @GetMapping("/theatre/{theatreId}")
    public ResponseEntity<List<ShowResponse>> getShowsByTheatre(@PathVariable Long theatreId) {
        List<ShowResponse> shows = showService.getShowsByTheatre(theatreId);
        return ResponseEntity.ok(shows);
    }

    @GetMapping("/date-range")
    public ResponseEntity<List<ShowResponse>> getShowsByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            @RequestParam ShowStatus status) {
        List<ShowResponse> shows = showService.getShowsByDateRange(startDate, endDate, status);
        return ResponseEntity.ok(shows);
    }

    /*
     * ============================================================
     * UPDATE SHOW STATUS (THEATRE_OWNER or ADMIN only)
     * ============================================================
     */
    @PatchMapping("/{showId}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'THEATRE_OWNER')")
    public ResponseEntity<ShowResponse> updateShowStatus(
            @PathVariable String showId,
            @RequestParam ShowStatus status) {
        ShowResponse response = showService.updateShowStatus(showId, status);
        return ResponseEntity.ok(response);
    }

    /*
     * ============================================================
     * DELETE SHOW (THEATRE_OWNER or ADMIN only)
     * ============================================================
     */
    @DeleteMapping("/{showId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'THEATRE_OWNER')")
    public ResponseEntity<Void> deleteShow(@PathVariable String showId) {
        showService.deleteShow(showId);
        return ResponseEntity.noContent().build();
    }
}
