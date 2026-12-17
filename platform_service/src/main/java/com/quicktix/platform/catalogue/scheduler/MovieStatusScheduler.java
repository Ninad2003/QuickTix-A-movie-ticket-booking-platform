package com.quicktix.platform.catalogue.scheduler;

import java.time.LocalDate;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.quicktix.platform.catalogue.repository.MovieRepository;

@Component
@Transactional("catalogueTransactionManager")
public class MovieStatusScheduler {

    private final MovieRepository movieRepository;

    public MovieStatusScheduler(MovieRepository movieRepository) {
        this.movieRepository = movieRepository;
    }

    // Runs every 1 minute to transition UPCOMING movies whose release date has arrived.
    // Movies manually marked ENDED are intentionally preserved.
    @Scheduled(fixedDelay = 60000)
    public void updateMovieStatuses() {
        movieRepository.updateUpcomingToRunning(LocalDate.now());
    }
}
