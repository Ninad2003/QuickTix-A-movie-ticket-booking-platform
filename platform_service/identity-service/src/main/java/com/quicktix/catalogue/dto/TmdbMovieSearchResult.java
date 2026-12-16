package com.quicktix.catalogue.dto;

public record TmdbMovieSearchResult(
        long tmdbId,
        String title,
        String releaseDate,
        String overview,
        String posterUrl,
        String backdropUrl) {
}
