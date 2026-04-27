package com.example.movie_web.controller;

import com.example.movie_web.dto.GenreDto;
import com.example.movie_web.dto.MovieBrowseDto;
import com.example.movie_web.dto.PageResponseDto;
import com.example.movie_web.service.MovieService;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * MovieController.
 *
 * Provides movie browsing, searching, movie details, and star details endpoints.
 *
 * Base API path:
 * /api/v1/movies
 *
 * Endpoints:
 * - GET /api/v1/movies/search
 * - GET /api/v1/movies/genres
 * - GET /api/v1/movies/by-genre/{genreId}
 * - GET /api/v1/movies/by-title-char/{firstChar}
 * - GET /api/v1/movies/movies/{movieId}
 * - GET /api/v1/movies/stars/{starId}
 */
@RestController
@RequestMapping("/api/v1/movies")
public class MovieController {

    private final MovieService movieService;

    /**
     * Constructor injection for MovieService.
     */
    public MovieController(MovieService movieService) {
        this.movieService = movieService;
    }

    /**
     * Search movies using optional filters.
     *
     * Request:
     * GET /api/v1/movies/search?title=...&year=...&director=...&star=...
     *
     * Optional query parameters:
     * - title: movie title keyword.
     * - year: exact release year.
     * - director: director name keyword.
     * - star: actor/star name keyword.
     * - sortBy: title or rating. Default: title.
     * - sortDirection: asc or desc. Default: asc.
     * - page: zero-based page number. Default: 0.
     * - pageSize: number of movies per page. Default: 10.
     *
     * Response:
     * - 200 OK with paged MovieBrowseDto results.
     * - Empty results return 200 OK with empty content, not 404.
     */
    @GetMapping("/search")
    public ResponseEntity<PageResponseDto<MovieBrowseDto>> searchMovies(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) String director,
            @RequestParam(required = false) String star,
            @RequestParam(defaultValue = "title") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDirection,
            @RequestParam(defaultValue = "0") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize
    ) {
        Page<MovieBrowseDto> result = movieService.searchMovies(
                title, year, director, star, sortBy, sortDirection, page, pageSize
        );

        return ResponseEntity.ok(toPageResponse(result));
    }

    /**
     * Get all genres for the browse page.
     *
     * Request:
     * GET /api/v1/movies/genres
     *
     * Response example:
     * [
     *   { "id": 1, "name": "Action" },
     *   { "id": 2, "name": "Drama" }
     * ]
     */
    @GetMapping("/genres")
    public ResponseEntity<List<GenreDto>> getGenres() {
        return ResponseEntity.ok(movieService.getGenres());
    }

    /**
     * Get movies by selected genre.
     *
     * Request:
     * GET /api/v1/movies/by-genre/{genreId}?sortBy=...&sortDirection=...&page=...&pageSize=...
     *
     * Path variable:
     * - genreId: selected genre id.
     *
     * Query parameters:
     * - sortBy: title or rating. Default: title.
     * - sortDirection: asc or desc. Default: asc.
     * - page: zero-based page number. Default: 0.
     * - pageSize: number of movies per page. Default: 10.
     *
     * Response:
     * - 200 OK with paged MovieBrowseDto results.
     */
    @GetMapping("/by-genre/{genreId}")
    public ResponseEntity<PageResponseDto<MovieBrowseDto>> getMoviesByGenre(
            @PathVariable Integer genreId,
            @RequestParam(defaultValue = "title") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDirection,
            @RequestParam(defaultValue = "0") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize
    ) {
        Page<MovieBrowseDto> result = movieService.getMoviesByGenre(
                genreId, sortBy, sortDirection, page, pageSize
        );

        return ResponseEntity.ok(toPageResponse(result));
    }

    /**
     * Get movies whose titles start with a selected character.
     *
     * Request:
     * GET /api/v1/movies/by-title-char/{firstChar}?sortBy=...&sortDirection=...&page=...&pageSize=...
     *
     * Path variable:
     * - firstChar: first character of the movie title, for example A, B, C, or 1.
     *
     * Response:
     * - 200 OK with paged MovieBrowseDto results.
     */
    @GetMapping("/by-title-char/{firstChar}")
    public ResponseEntity<PageResponseDto<MovieBrowseDto>> getMoviesByTitleChar(
            @PathVariable String firstChar,
            @RequestParam(defaultValue = "title") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDirection,
            @RequestParam(defaultValue = "0") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize
    ) {
        Page<MovieBrowseDto> result = movieService.getMoviesByTitleChar(
                firstChar, sortBy, sortDirection, page, pageSize
        );

        return ResponseEntity.ok(toPageResponse(result));
    }

    /**
     * Get a single movie by its movie id.
     *
     * Request:
     * GET /api/v1/movies/movies/{movieId}
     *
     * Path variable:
     * - movieId: IMDb-like movie id, for example tt0111161.
     *
     * Response:
     * - 200 OK with MovieBrowseDto.
     * - 404 Not Found if the movie does not exist.
     */
    @GetMapping("/movies/{movieId}")
    public ResponseEntity<?> getMovieById(@PathVariable String movieId) {
        return movieService.getMovieById(movieId)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() ->
                        ResponseEntity.status(404).body(Map.of("message", "Movie not found"))
                );
    }

    /**
     * Get a single star by star id.
     *
     * Request:
     * GET /api/v1/movies/stars/{starId}
     *
     * Path variable:
     * - starId: IMDb-like star id, for example nm0000151.
     *
     * Response:
     * - 200 OK with StarDtoDetail.
     * - 404 Not Found if the star does not exist.
     */
    @GetMapping("/stars/{starId}")
    public ResponseEntity<?> getStarById(@PathVariable String starId) {
        return movieService.getStarById(starId)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() ->
                        ResponseEntity.status(404).body(Map.of("message", "Star not found"))
                );
    }

    /**
     * Convert Spring Page<T> into the custom frontend-friendly PageResponseDto<T>.
     *
     * Output format:
     * {
     *   "content": [...],
     *   "pageNumber": 0,
     *   "pageSize": 10,
     *   "totalElements": 100,
     *   "totalPages": 10
     * }
     */
    private <T> PageResponseDto<T> toPageResponse(Page<T> page) {
        return new PageResponseDto<>(
                page.getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages()
        );
    }
}