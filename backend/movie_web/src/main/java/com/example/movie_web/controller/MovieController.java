package com.example.movie_web.controller;

import java.util.List;
import com.example.movie_web.service.MovieService;
import com.example.movie_web.model.Movie;
import com.example.movie_web.model.Genre;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;


// Movies: searching and sorting API endpoints:
// GET  /api/movies/search    ?title=...&year=...&director=...&star=...&sortBy=...&sortDirection=...&page=...&pageSize=...
// GET  /api/movies/genres
// GET  /api/movies/by-genre/{genreId}   ?page=...&pageSize=...
// GET  /api/movies/title-characters
// GET  /api/movies/by-title-char/{firstChar}   ?page=......&pageSize=...
// GET  /api/movies/{id}


@RestController
@RequestMapping("/api/movies")
@CrossOrigin(origins = "http://localhost:4200")
public class MovieController {

    private final MovieService movieService;

    public MovieController(MovieService movieService) {
        this.movieService = movieService;
    }

    /**
     * Search parameters (title, year, director, star, sortBy, sortDirection, page, pageSize)
     * passed as query parameters (e.g., /api/movies/search?title=Inception&year=2010) rather than path variables.
     * which allows optional parameters without needing multiple endpoint definitions.
     */
        @GetMapping("/search")
        public ResponseEntity<Map<String,Object>> searchMovies(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) String director,
            @RequestParam(required = false) String star,
            @RequestParam(defaultValue = "title") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDirection,
            @RequestParam(defaultValue = "0") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize
    ) {
        Page<Movie> result = movieService.searchMovies(
            title, year, director, star, sortBy, sortDirection, page, pageSize
        );
        return ResponseEntity.ok(toPagedResponse(result));
    }

    /**
     * parameters for /api/movies/genres are not needed.
     *  since they return all genres.
     */
    @GetMapping("/genres")
    public ResponseEntity<List<Genre>> getGenres() {
        return ResponseEntity.ok(movieService.getGenres());
    }

    /**
     * genreId passed as path variable (e.g., /api/movies/by-genre/5) to specify which genre's movies to retrieve.
     */
    @GetMapping("/by-genre/{genreId}")
    public ResponseEntity<Map<String,Object>> getMoviesByGenre(
            @PathVariable Integer genreId,
            @RequestParam(defaultValue = "0") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize
    ) {
        Page<Movie> result = movieService.getMoviesByGenre(genreId, page, pageSize);
        return ResponseEntity.ok(toPagedResponse(result));
    }

    /**
     * No parameters needed for /api/movies/title-characters.
     * since it returns a list of unique first characters of movie titles.
     */
    @GetMapping("/title-characters")
    public ResponseEntity<List<String>> getTitleCharacters() {
        return ResponseEntity.ok(movieService.getTitleCharacters());
    }

    /**
    * firstChar passed as path variable (e.g., /api/movies/by-title-char/A) to specify which character's movies to retrieve.
    */
    @GetMapping("/by-title-char/{firstChar}")
    public ResponseEntity<Map<String,Object>> getMoviesByTitleChar(
            @PathVariable String firstChar,
            @RequestParam(defaultValue = "0") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize
    ) {
        Page<Movie> result = movieService.getMoviesByTitleChar(firstChar, page, pageSize);
        return ResponseEntity.ok(toPagedResponse(result));
    }

    /**
     * id passed as path variable (e.g., /api/movies/tt1375666) to specify which movie's details to retrieve.
     */
    @GetMapping("/{id}")
    public ResponseEntity<Movie> getMovieById(@PathVariable String id) {
        Movie movie = movieService.getMovieById(id);
        return ResponseEntity.ok(movie);
    }
    private Map<String,Object> toPagedResponse(Page<Movie> page) {
        Map<String,Object> resp = new HashMap<>();
        resp.put("content", page.getContent());
        resp.put("pageNumber", page.getNumber());
        resp.put("pageSize", page.getSize());
        resp.put("totalElements", page.getTotalElements());
        resp.put("totalPages", page.getTotalPages());
        return resp;
    }
}