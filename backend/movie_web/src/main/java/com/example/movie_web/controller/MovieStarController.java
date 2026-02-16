package com.example.movie_web.controller;

import com.example.movie_web.model.MovieDetails;
import com.example.movie_web.model.StarDetails;
import com.example.movie_web.service.MovieStarService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class MovieStarController {

    private final MovieStarService movieStarService;

    public MovieStarController(MovieStarService movieStarService) {
        this.movieStarService = movieStarService;
    }

    /**
     * logic: Return a single movie details by movieId including title, year, director, genres, stars, and rating.
     * params: movieId (path variable) - IMDb movie id (e.g., tt0111161)
     * return: 200 + Movie JSON if found, 404 if not found
     */
    @GetMapping("/movies/{movieId}")
    public ResponseEntity<?> getMovieById(@PathVariable String movieId) {
        return movieStarService.getMovieById(movieId)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(404).body(Map.of("message", "Movie not found")));
    }

    /**
     * logic: Return a single star details by starId including name, birthYear, and list of movies acted in.
     * params: starId (path variable) - IMDb star id (e.g., nm0000151)
     * return: 200 + Star JSON if found, 404 if not found
     */
    @GetMapping("/stars/{starId}")
    public ResponseEntity<?> getStarById(@PathVariable String starId) {
        return movieStarService.getStarById(starId)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(404).body(Map.of("message", "Star not found")));
    }
}