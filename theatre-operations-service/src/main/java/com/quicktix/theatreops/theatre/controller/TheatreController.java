package com.quicktix.theatreops.theatre.controller;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import com.quicktix.theatreops.theatre.dto.CreateTheatreRequest;
import com.quicktix.theatreops.theatre.dto.UpdateTheatreStatusRequest;
import com.quicktix.theatreops.theatre.entity.Theatre;
import com.quicktix.theatreops.theatre.service.TheatreService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/theatres")
public class TheatreController {
    private final TheatreService theatreService;
    private final com.quicktix.theatreops.theatre.security.JwtUtil jwtUtil;

    public TheatreController(TheatreService theatreService, com.quicktix.theatreops.theatre.security.JwtUtil jwtUtil) {
        this.theatreService = theatreService;
        this.jwtUtil = jwtUtil;
    }

    // it is used to create a new theatre
    @PostMapping
    public Theatre create(@Valid @RequestBody CreateTheatreRequest request) {
        Theatre theatre = new Theatre();
        theatre.setCityId(request.getCityId());
        theatre.setName(request.getName());
        theatre.setAddress(request.getAddress());
        return theatreService.createTheatre(request.getOwnerId(), theatre);
    }

    // Get theatre by ID (used for inter-service communication)
    @GetMapping("/{theatreId}")
    public Theatre getById(@PathVariable("theatreId") Long theatreId) {
        return theatreService.getTheatreById(theatreId);
    }

    // Admin / Management – ALL theatres
    @GetMapping
    public List<Theatre> getAll() {
        return theatreService.getAllTheatres();
    }

    // Public – ONLY ACTIVE theatres
    @GetMapping("/active")
    public List<Theatre> getAllActive() {
        return theatreService.getAllActiveTheatres();
    }

    // it is used to get theatres by owner id
    @GetMapping("/owner/{ownerId}")
    public List<Theatre> getByOwner(@PathVariable("ownerId") Long ownerId) {
        return theatreService.getTheatresByOwner(ownerId);
    }

    // it is used to get theatres by city id
    @GetMapping("/city/{cityId}")
    public List<Theatre> getByCity(@PathVariable("cityId") Integer cityId) {
        return theatreService.getTheatresByCity(cityId);
    }

    // it is used to update the status of a theatre
    @PutMapping("/status")
    public Theatre updateStatus(@Valid @RequestBody UpdateTheatreStatusRequest request,
            @org.springframework.web.bind.annotation.RequestHeader("Authorization") String token) {
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        io.jsonwebtoken.Claims claims = jwtUtil.extractAllClaims(token);
        Object rawUserId = claims.get("userId");
        Long userId = (rawUserId instanceof Number n) ? n.longValue() : null;
        @SuppressWarnings("unchecked")
        List<String> roles = claims.get("roles", List.class);
        return theatreService.updateStatus(
                request.getTheatreId(),
                Theatre.Status.valueOf(request.getStatus()),
                userId,
                roles);
    }

    // Public / Operational – ONLY ACTIVE
    @GetMapping("/active/city/{cityId}")
    public List<Theatre> getActiveByCity(@PathVariable("cityId") Integer cityId) {
        return theatreService.getActiveTheatresByCity(cityId);
    }

    @GetMapping("/active/owner/{ownerId}")
    public List<Theatre> getActiveByOwner(@PathVariable("ownerId") Long ownerId) {
        return theatreService.getActiveTheatresByOwner(ownerId);
    }

    @DeleteMapping("/{theatreId}")
    public ResponseEntity<Void> delete(@PathVariable("theatreId") Long theatreId,
            @org.springframework.web.bind.annotation.RequestHeader("Authorization") String token) {
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        io.jsonwebtoken.Claims claims = jwtUtil.extractAllClaims(token);
        Object rawUserId = claims.get("userId");
        Long userId = (rawUserId instanceof Number n) ? n.longValue() : null;
        @SuppressWarnings("unchecked")
        List<String> roles = claims.get("roles", List.class);
        theatreService.deleteTheatre(theatreId, userId, roles);
        return ResponseEntity.noContent().build();
    }
}