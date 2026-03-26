package com.example.movie_web.controller;

import java.util.List;

import com.example.movie_web.model.Genre;
import com.example.movie_web.model.Movie;
import com.example.movie_web.service.MovieService;
import com.example.movie_web.dto.GenreDto;
import com.example.movie_web.dto.MovieBrowseDto;
import com.example.movie_web.dto.PageResponseDto;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;

/** Movies: searching and sorting API endpoints:
 * GET  /api/v1/movies/search    ?title=...&year=...&director=...&star=...&sortBy=...&sortDirection=...&page=...&pageSize=...
 * GET  /api/v1/movies/genres
 * GET  /api/v1/movies/by-genre/{genreId}   ?page=...&pageSize=...
 * GET  /api/v1/movies/by-title-char/{firstChar}   ?page=......&pageSize=...
 * GET  /api/v1/movies/{movieId}
 * GET  /api/v1/stars/{starId}
 * HTTP status codes used: 200 OK for successful retrieval, 404 NOT FOUND.
 */

@RestController
@RequestMapping("/api/v1/movies")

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

        if (result.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        // HTTP status: returning 200 OK
        return ResponseEntity.ok(toPagedResponse(result));
    }

    /**payload for /search,/by-genre/{genreId},/by-title-char/{firstChar} endpoints example:
     * * { "content": [ {
     * "id": "tt1375666",
     * "title": "Inception",
     * "year": 2010,
     * "director": "Christopher Nolan",
     * "rating": 8.8,
     * "genres": [{ "id": 1, "name": "Sci-Fi" }],
     * "stars": [{ "id": "nm0000138", "name": "Leonardo DiCaprio" }]},
     * "... (up to pageSize results)"],
     * "pageNumber": 0,
     * "pageSize": 10,
     * "totalElements": 450,
     * "totalPages": 45} *******************************************/   

    /**
     * parameters for /api/movies/genres are not needed.
     * since they return all genres.
     */
    @GetMapping("/genres")
    public ResponseEntity<List<GenreDto>> getGenres() {
        return ResponseEntity.ok(movieService.getGenres());
    }


    /**
     * payload for/genre endpoint example:
     * [ { "id": 1, "name": "Sci-Fi" },
     * { "id": 2, "name": "Action" }]
     **************************************/

    /**CHANGE THIS TO NAME LATTER
     * genreId passed as path variable (e.g., /api/movies/by-genre/5) to specify which genre's movies to retrieve.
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
     * payload for/title-characters endpoint example:
     * [ "A", "B", "C", ... "Z" ]
     *************************************************/

    /**
    * firstChar passed as path variable (e.g., /api/movies/by-title-char/A) to specify which character's movies to retrieve.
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

    private <T> PageResponseDto<T> toPageResponse(Page<T> page) {
        return new PageResponseDto<>(
                page.getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages()
        );
    }

     //adapter method to convert Page<Movie> to a Map<String,Object> with pagination metadata (replaces the need fro dto *for now*)
    private Map<String,Object> toPagedResponse(Page<Movie> page) {
        Map<String,Object> resp = new HashMap<>();
        resp.put("content", page.getContent());
        resp.put("pageNumber", page.getNumber());
        resp.put("pageSize", page.getSize());
        resp.put("totalElements", page.getTotalElements());
        resp.put("totalPages", page.getTotalPages());
        return resp;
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
        return MovieService.getMovieById(movieId)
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
        return MovieService.getStarById(starId)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(404).body(Map.of("message", "Star not found")));
    }

}