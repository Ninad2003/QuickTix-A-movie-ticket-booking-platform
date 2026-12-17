package com.quicktix.platform.catalogue.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.quicktix.platform.catalogue.dto.TmdbMovieDetails;
import com.quicktix.platform.catalogue.dto.TmdbMovieSearchResult;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
public class TmdbService {

    private static final String IMAGE_BASE_URL = "https://image.tmdb.org/t/p/";
    private static final Set<String> RELEVANT_CREW_JOBS = Set.of("Director", "Writer", "Screenplay", "Producer");

    private final RestClient client = createRestClient();

    private static RestClient createRestClient() {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Duration.ofSeconds(5));
        requestFactory.setReadTimeout(Duration.ofSeconds(10));
        return RestClient.builder()
                .baseUrl("https://api.themoviedb.org/3")
                .requestFactory(requestFactory)
                .build();
    }

    @Value("${tmdb.api-key:}")
    private String apiKey;

    public List<TmdbMovieSearchResult> searchMovies(String query) {
        if (query == null || query.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Search query is required");
        }

        JsonNode response = get("/search/movie", query, null);
        List<TmdbMovieSearchResult> results = new ArrayList<>();
        if (response == null) {
            return results;
        }
        JsonNode movies = response.path("results");
        if (movies.isArray()) {
            for (JsonNode movie : movies) {
                results.add(new TmdbMovieSearchResult(
                        movie.path("id").asLong(),
                        text(movie, "title"),
                        text(movie, "release_date"),
                        text(movie, "overview"),
                        imageUrl(movie, "poster_path", "w500"),
                        imageUrl(movie, "backdrop_path", "w1280")));
            }
        }
        return results;
    }

    public TmdbMovieDetails getMovieDetails(long tmdbId) {
        if (tmdbId < 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A valid TMDB movie ID is required");
        }

        JsonNode movie = get("/movie/" + tmdbId, null, "credits");
        if (movie == null || movie.isMissingNode() || movie.isNull()) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Empty response from TMDB");
        }
        return new TmdbMovieDetails(
                movie.path("id").asLong(),
                text(movie, "title"),
                text(movie, "overview"),
                movie.path("runtime").isNumber() ? movie.path("runtime").asInt() : null,
                text(movie, "release_date"),
                BigDecimal.valueOf(movie.path("vote_average").asDouble() / 2.0)
                        .setScale(1, RoundingMode.HALF_UP),
                text(movie, "original_language"),
                imageUrl(movie, "poster_path", "w500"),
                imageUrl(movie, "backdrop_path", "w1280"),
                names(movie.path("genres"), "name", Integer.MAX_VALUE),
                names(movie.path("credits").path("cast"), "name", 10),
                relevantCrew(movie.path("credits").path("crew")));
    }

    private JsonNode get(String path, String query, String appendToResponse) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "TMDB_API_KEY is not configured for the catalogue service");
        }

        try {
            return client.get()
                    .uri(builder -> {
                        builder.path(path)
                                .queryParam("api_key", apiKey)
                                .queryParam("language", "en-US");
                        if (query != null) {
                            builder.queryParam("query", query)
                                    .queryParam("include_adult", false)
                                    .queryParam("region", "IN");
                        }
                        if (appendToResponse != null) {
                            builder.queryParam("append_to_response", appendToResponse);
                        }
                        return builder.build();
                    })
                    .retrieve()
                    .body(JsonNode.class);
        } catch (RestClientResponseException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                    "TMDB request failed with HTTP " + exception.getStatusCode().value());
        } catch (RestClientException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Could not reach TMDB");
        }
    }

    private static String text(JsonNode node, String field) {
        JsonNode valueNode = node.path(field);
        if (valueNode.isMissingNode() || valueNode.isNull()) {
            return null;
        }
        String value = valueNode.asText();
        return value.isBlank() ? null : value;
    }

    private static String imageUrl(JsonNode node, String field, String size) {
        String imagePath = text(node, field);
        return imagePath == null ? null : IMAGE_BASE_URL + size + imagePath;
    }

    private static List<String> names(JsonNode nodes, String field, int limit) {
        List<String> names = new ArrayList<>();
        if (!nodes.isArray()) {
            return names;
        }
        for (JsonNode node : nodes) {
            String name = text(node, field);
            if (name != null && !names.contains(name)) {
                names.add(name);
                if (names.size() >= limit) {
                    break;
                }
            }
        }
        return names;
    }

    private static List<String> relevantCrew(JsonNode crew) {
        List<String> names = new ArrayList<>();
        if (!crew.isArray()) {
            return names;
        }
        for (JsonNode person : crew) {
            String job = text(person, "job");
            String name = text(person, "name");
            if (job != null && name != null && RELEVANT_CREW_JOBS.contains(job)) {
                String entry = name + " (" + job.toLowerCase(Locale.ROOT) + ")";
                if (!names.contains(entry)) {
                    names.add(entry);
                }
            }
        }
        return names;
    }
}
