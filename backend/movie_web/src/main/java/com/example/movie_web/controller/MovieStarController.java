package com.example.movie_web.controller;

import com.example.movie_web.model.MovieDetails;
import com.example.movie_web.model.StarDetails;
import com.example.movie_web.service.MovieStarService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;


/**
 * Movie & Star lookup endpoints for the frontend.
 *
 * Base path: /api
 *
 * Purpose:
 * - Provide read-only endpoints to fetch detailed Movie and Star information
 * 
 * Endpoints:
 * - GET /movies/{movieId}: returns a single movie details (title, year, director, genres, stars, rating).
 * - GET /stars/{starId}: returns a single star details (name, birthYear, movies acted in).
 *
 * Notes:
 * - These endpoints are read-only.
 * - If the service cannot find the entity, the controller returns 404 with a small JSON message.
 */

@RestController
@RequestMapping("/api")
public class MovieStarController {

    private final MovieStarService movieStarService;

    public MovieStarController(MovieStarService movieStarService) {
        this.movieStarService = movieStarService;
    }

    /**
     * Get a single movie by its IMDb-like movie ID.
     *
     * Request:
     *  GET /api/movies/{movieId}
     *
     * Path Variables:
     *  - movieId: IMDb movie id (example: tt0111161)
     *
     * Success Response (200 OK):
     *  Returns a MovieDetails JSON. Example fields may include:
     *   - id
     *   - title
     *   - year
     *   - director
     *   - genres (list)
     *   - stars (list)
     *   - rating
     *
     * Error Response:
     *  - 404 Not Found:
     *    { "message": "Movie not found" }
     *
     */

    @GetMapping("/movies/{movieId}")
    public ResponseEntity<?> getMovieById(@PathVariable String movieId) {
        return movieStarService.getMovieById(movieId)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(404).body(Map.of("message", "Movie not found")));
    }

 /**
     * Get a single star by its IMDb-like star ID.
     *
     * Request:
     *  GET /api/stars/{starId}
     *
     * Path Variables:
     *  - starId: IMDb star id (example: nm0000151)
     *
     * Success Response (200 OK):
     *  Returns a StarDetails JSON. Example fields may include:
     *   - id
     *   - name
     *   - birthYear
     *   - movies (list of movie summaries/details the star acted in)
     *
     * Error Response:
     *  - 404 Not Found:
     *    { "message": "Star not found" }
     *
     */

    @GetMapping("/stars/{starId}")
    public ResponseEntity<?> getStarById(@PathVariable String starId) {
        return movieStarService.getStarById(starId)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(404).body(Map.of("message", "Star not found")));
    }
}