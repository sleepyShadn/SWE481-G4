package com.example.movie_web.controller;

import java.util.List;
import com.example.movie_web.service.MovieService;
import com.example.movie_web.model.Movie;
import com.example.movie_web.model.Genre;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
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

//HTTP status codes used: 200 OK for successful retrieval, 404 NOT FOUND if a specific movie is not found by ID.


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
        // HTTP status: returning 200 OK
        return ResponseEntity.ok(toPagedResponse(result));
    }

    /**payload for /search,/by-genre/{genreId},/by-title-char/{firstChar} endpoints example:
     * 
     * { "content": [ {
     *   "id": "tt1375666",
     *   "title": "Inception",
     *   "year": 2010,
     *   "director": "Christopher Nolan",
     *   "rating": 8.8,
     *   "genres": [{ "id": 1, "name": "Sci-Fi" }],
     *   "stars": [{ "id": "nm0000138", "name": "Leonardo DiCaprio" }]},
     *   "... (up to pageSize results)"],
     *   "pageNumber": 0,
     *   "pageSize": 10,
     *   "totalElements": 450,
     *   "totalPages": 45} *******************************************/   

    /**
     * parameters for /api/movies/genres are not needed.
     * since they return all genres.
     */
    @GetMapping("/genres")
    public ResponseEntity<List<Genre>> getGenres() {
        // HTTP status: returning 200 OK
        return ResponseEntity.ok(movieService.getGenres());
    }

    /**
     * payload for/genre endpoint example:
     * [ { "id": 1, "name": "Sci-Fi" },
     *   { "id": 2, "name": "Action" }]
     **************************************/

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
        // HTTP status: returning 200 OK
        return ResponseEntity.ok(toPagedResponse(result));
    }

    /**
     * No parameters needed for /api/movies/title-characters.
     * since it returns a list of unique first characters of movie titles.
     */
    @GetMapping("/title-characters")
    public ResponseEntity<List<String>> getTitleCharacters() {
        // HTTP status: returning 200 OK
        return ResponseEntity.ok(movieService.getTitleCharacters());
    }
    /**
     * payload for/title-characters endpoint example:
     * [ "A", "B", "C", ... "Z" ]
     *************************************************/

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
        // HTTP status: returning 200 OK
        return ResponseEntity.ok(toPagedResponse(result));
    }

    /**
     * id passed as path variable (e.g., /api/movies/tt1375666) to specify which movie's details to retrieve.
     */
    @GetMapping("/{id}")
    public ResponseEntity<Movie> getMovieById(@PathVariable String id) {
        Movie movie = movieService.getMovieById(id);
        
        if (movie == null) {
            // HTTP status: return 404 NOT FOUND if movie doesn't exist
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        
        // HTTP status: returning 200 OK
        return ResponseEntity.ok(movie);}
     /**
     * payload for/{id} endpoint example:
     * { "id": "tt1375666",
     *   "title": "Inception",
     *   "year": 2010,
     *   "director": "Christopher Nolan",
     *   "rating": 8.8,
     *   "genres": [{ "id": 1, "name": "Sci-Fi" }],
     *   "stars": [{ "id": "nm0000138", "name": "Leonardo DiCaprio" }]}
     *****************************************************************/       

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
}