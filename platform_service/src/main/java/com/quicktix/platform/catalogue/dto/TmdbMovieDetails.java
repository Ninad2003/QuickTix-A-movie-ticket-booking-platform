package com.quicktix.platform.catalogue.dto;

import java.math.BigDecimal;
import java.util.List;

public record TmdbMovieDetails(
        long tmdbId,
        String title,
        String overview,
        Integer runtime,
        String releaseDate,
        BigDecimal rating,
        String originalLanguage,
        String posterUrl,
        String backdropUrl,
        List<String> genres,
        List<String> cast,
        List<String> crew) {
}
