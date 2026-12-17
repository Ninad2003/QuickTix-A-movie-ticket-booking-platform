package com.quicktix.platform.catalogue.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.quicktix.platform.catalogue.entity.Genre;
import com.quicktix.platform.catalogue.entity.Movie;

public interface GenreRepository extends JpaRepository<Genre, Integer> {

	Optional<Genre> findByNameIgnoreCase(String name);

    @Query("""
        SELECT m FROM Movie m
        JOIN m.genres g
        WHERE g.id = :genreId
          AND m.isDeleted = false
    """)
    List<Movie> findMoviesByGenre(@Param("genreId") Integer genreId);
}
