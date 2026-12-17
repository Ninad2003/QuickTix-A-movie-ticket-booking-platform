package com.quicktix.platform.catalogue.controller;

import com.quicktix.platform.catalogue.dto.TmdbMovieDetails;
import com.quicktix.platform.catalogue.dto.TmdbMovieSearchResult;
import com.quicktix.platform.catalogue.service.TmdbService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/admin/tmdb")
@PreAuthorize("hasRole('ADMIN')")
public class TmdbController {

    private final TmdbService tmdbService;

    public TmdbController(TmdbService tmdbService) {
        this.tmdbService = tmdbService;
    }

    @GetMapping("/movies/search")
    public List<TmdbMovieSearchResult> searchMovies(@RequestParam String query) {
        return tmdbService.searchMovies(query);
    }

    @GetMapping("/movies/{tmdbId}")
    public TmdbMovieDetails getMovieDetails(@PathVariable long tmdbId) {
        return tmdbService.getMovieDetails(tmdbId);
    }
}
