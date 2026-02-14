package com.example.demo.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.service.MovieService;
import com.example.demo.service.dto.movie.GenreResponse;
import com.example.demo.service.dto.movie.MovieResponse;
import com.example.demo.service.dto.movie.PagedResponse;

// Movies: searching and sorting
// POST  /api/movies/search    controller method: searchMovies
// GET   /api/movies/genres    controller method: getGenres
// GET   /api/movies/by-genre/{genreId}   controller method: getMoviesByGenre
// GET   /api/movies/title-characters     controller method: getTitleCharacters
// GET   /api/movies/by-title-char/{firstChar}  controller method: getMoviesByTitleChar
// GET   /api/movies/{id}   controller method: getMovieById

@RestController
@RequestMapping("/api/movies")
@CrossOrigin(origins = "http://localhost:4200")
public class MovieController {

    private final MovieService movieService;

    public MovieController(MovieService movieService) {
        this.movieService = movieService;
    }

    /**Logic:
     * Search movies with multiple conditions (title, year, director, star)
     * Uses AND logic (so user can select multi)
     * has sorting and pagination (next/pre)
     * 
     * Query parameters:
     * - title: substring match and case-insensitive
     * - year
     * - director: substring match and case-insensitive
     * - star: ( or Actor name) substring match and case-insensitive
     * - sortBy: title or rating (default: title)
     * - sortDirection: asc or desc (default: asc)
     * - page: page number (default: 0)
     * - pageSize: Number of results per page (default: 10)
     */
    @PostMapping("/search")
    public ResponseEntity<PagedResponse<MovieResponse>> searchMovies(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) String director,
            @RequestParam(required = false) String star,
            @RequestParam(required = false) String sortBy,
            @RequestParam(required = false) String sortDirection,
            @RequestParam(defaultValue = "0") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize
    ) {
        PagedResponse<MovieResponse> result = movieService.searchMovies(
                title, year, director, star, sortBy, sortDirection, page, pageSize
        );
        return ResponseEntity.ok(result);
    }

    /**
     * Get all genres for browsing
     */
    @GetMapping("/genres")
    public ResponseEntity<List<GenreResponse>> getGenres() {
        List<GenreResponse> genres = movieService.getGenres();
        return ResponseEntity.ok(genres);
    }

    /**
     * Logic: Get movies by genre ID
     * 
     * Path variable:
     * - genreId: The ID of the genre
     * 
     * Query parameters:
     * - page number (default: 0)
     * - pageSize: number of results per page (default: 10)
     */
    @GetMapping("/by-genre/{genreId}")
    public ResponseEntity<PagedResponse<MovieResponse>> getMoviesByGenre(
            @PathVariable Integer genreId,
            @RequestParam(defaultValue = "0") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize
    ) {
        PagedResponse<MovieResponse> result = movieService.getMoviesByGenre(genreId, page, pageSize);
        return ResponseEntity.ok(result);
    }

    /**
     * Get all available title starting characters (0-9, A-Z)
     * for browsing interface :)
     */
    @GetMapping("/title-characters")
    public ResponseEntity<List<String>> getTitleCharacters() {
        List<String> characters = movieService.getTitleCharacters();
        return ResponseEntity.ok(characters);
    }

    /**
     * logic:
     * Get movies by title starting character 
     * which can be a digit (0-9) or a letter (A-Z, ps:case-insensitive)
     * 
     * Path variable:
     * - firstChar: The first character of titles
     * 
     * Query parameters:
     * - page number (default: 0)
     * - pageSize: number of results per page (default: 10)
     */
    @GetMapping("/by-title-char/{firstChar}")
    public ResponseEntity<PagedResponse<MovieResponse>> getMoviesByTitleChar(
            @PathVariable String firstChar,
            @RequestParam(defaultValue = "0") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize
    ) {
        PagedResponse<MovieResponse> result = movieService.getMoviesByTitleChar(firstChar, page, pageSize);
        return ResponseEntity.ok(result);
    }

    /**
     * Path variable:
     * - id of the movie
     */
    @GetMapping("/{id}")
    public ResponseEntity<MovieResponse> getMovieById(@PathVariable Integer id) {
        MovieResponse movie = movieService.getMovieById(id);
        return ResponseEntity.ok(movie);
    }
}
