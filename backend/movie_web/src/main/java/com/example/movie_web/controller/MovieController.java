package com.example.movie_web.controller;
import java.util.List;
import com.example.movie_web.model.Genre;
import com.example.movie_web.model.Star;
import com.example.movie_web.repository.GenreRepository;
import com.example.movie_web.repository.RatingRepository;
import com.example.movie_web.repository.StarRepository;
import com.example.movie_web.service.MovieService;

import com.example.movie_web.dto.MovieResponse;
import com.example.movie_web.dto.GenreResponse;
import com.example.movie_web.dto.PagedResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


// Movies: searching and sorting
// POST  /api/movies/search    controller method: searchMovies
// GET   /api/movies/genres**    controller method: getGenres
// GET   /api/movies/by-genre/{genreId}  controller method: getMoviesByGenre
// GET   /api/movies/title-characters**     controller method: getTitleCharacters
// GET   /api/movies/by-title-char/{firstChar}  controller method: getMoviesByTitleChar

@RestController
@RequestMapping("/api/movies")
@CrossOrigin(origins = "http://localhost:4200")
public class MovieController {

    private final MovieService movieService;

    public MovieController(MovieService movieService) {
        this.movieService = movieService;
    }

    /**
     * FIX 1: re-write it maybe-for a faster implementation, but more importantly to use @RequestParam instead of @PathVariable for search parameters.
     * to match standard search patterns and your Angular Service call.
     */
    @GetMapping("/search") 
    public ResponseEntity<PagedResponse<MovieResponse>> searchMovies(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) String director,
            @RequestParam(required = false) String star,
            @RequestParam(defaultValue = "title") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDirection,
            @RequestParam(defaultValue = "0") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize
    ) {
        PagedResponse<MovieResponse> result = movieService.searchMovies(
                title, year, director, star, sortBy, sortDirection, page, pageSize
        );
        return ResponseEntity.ok(result);
    }

    @GetMapping("/genres")
    public ResponseEntity<List<GenreResponse>> getGenres() {
        return ResponseEntity.ok(movieService.getGenres());
    }

    @GetMapping("/by-genre/{genreId}")
    public ResponseEntity<PagedResponse<MovieResponse>> getMoviesByGenre(
            @PathVariable Integer genreId,
            @RequestParam(defaultValue = "0") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize
    ) {
        return ResponseEntity.ok(movieService.getMoviesByGenre(genreId, page, pageSize));
    }

    @GetMapping("/title-characters")
    public ResponseEntity<List<String>> getTitleCharacters() {
        return ResponseEntity.ok(movieService.getTitleCharacters());
    }

    @GetMapping("/by-title-char/{firstChar}")
    public ResponseEntity<PagedResponse<MovieResponse>> getMoviesByTitleChar(
            @PathVariable String firstChar,
            @RequestParam(defaultValue = "0") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize
    ) {
        return ResponseEntity.ok(movieService.getMoviesByTitleChar(firstChar, page, pageSize));
    }

    /**
     * FIX 2: Changed @PathVariable from Integer to String.
     * Your database uses VARCHAR(10) IDs (e.g., 'tt0123456').
     */
    @GetMapping("/{id}")
    public ResponseEntity<MovieResponse> getMovieById(@PathVariable String id) {
        MovieResponse movie = movieService.getMovieById(id);
        return ResponseEntity.ok(movie);
    }
}