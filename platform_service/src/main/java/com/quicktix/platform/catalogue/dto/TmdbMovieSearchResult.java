package com.quicktix.platform.catalogue.dto;

public record TmdbMovieSearchResult(
        long tmdbId,
        String title,
        String releaseDate,
        String overview,
        String posterUrl,
        String backdropUrl) {
}
