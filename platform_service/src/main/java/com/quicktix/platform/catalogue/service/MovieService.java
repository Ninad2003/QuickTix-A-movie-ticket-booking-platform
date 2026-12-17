package com.quicktix.platform.catalogue.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import com.quicktix.platform.catalogue.dto.CreateMovieRequest;
import com.quicktix.platform.catalogue.dto.MovieFilter;
import com.quicktix.platform.catalogue.dto.MovieResponseDTO;
import com.quicktix.platform.catalogue.dto.UpdateMovieRequest;
import com.quicktix.platform.catalogue.enums.MovieStatus;

public interface MovieService {

	Page<MovieResponseDTO> getAllMovies(Pageable pageable, MovieFilter filter);

	MovieResponseDTO getMovieById(Long id);

	MovieResponseDTO createMovie(CreateMovieRequest request, MultipartFile poster, MultipartFile background);

	MovieResponseDTO updateMovie(Long id, UpdateMovieRequest request, MultipartFile poster, MultipartFile background);

	void deleteMovie(Long id);

	Page<MovieResponseDTO> searchMovies(String query, Pageable pageable);

	Page<MovieResponseDTO> getDeletedMovies(Pageable pageable);
	
	void updateMovieStatus(Long movieId, MovieStatus status);

	
	// ---- FUTURE INTEGRATION (Show Service) ----
	Page<MovieResponseDTO> getNowShowingMovies(Integer cityId);

	Page<MovieResponseDTO> getUpcomingMovies(Pageable pageable);


	
	void incrementViewCount(Long movieId);
}
