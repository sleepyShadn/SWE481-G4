package com.example.movie_web.service;

import com.example.movie_web.model.Genre;
import com.example.movie_web.model.Movie;
import com.example.movie_web.model.Rating;
import com.example.movie_web.model.Star;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * MovieService.
 *
 * Purpose:
 * - Provide business logic for browsing/searching movies and related data (genres, stars, details).
 * - Support Phase 3 integration (controllers + frontend + tests) using mock data.
 *
 * Data Source (Current):
 * - MOCK / static objects created in-memory inside each method.
 *
 * Data Source (Later Phase):
 * - Should be replaced with database-backed queries using JPA repositories / JPQL / native SQL.
 *
 * API Mapping (via MovieController):
 * - GET  /api/v1/movies/search                 -> searchMovies(...)
 * - GET  /api/v1/movies/genres                 -> getGenres()
 * - GET  /api/v1/movies/by-genre/{genreId}     -> getMoviesByGenre(...)
 * - GET  /api/v1/movies/by-title-char/{char}   -> getMoviesByTitleChar(...)
 * - GET  /api/v1/movies/movies/{movieId}       -> getMovieById(movieId) (static mock)
 * - GET  /api/v1/movies/stars/{starId}         -> getStarById(starId)   (static mock)
 *
 * Response Style:
 * - List endpoints return Page<Movie> converted by controller to:
 *   { content, pageNumber, pageSize, totalElements, totalPages }
 *
 * Notes:
 * - This is a MOCK implementation used to demonstrate the API behavior and response format.
 * - In later phases you should:
 *   (1) implement real SQL/JPA queries using moviedb schema
 *   (2) support real filtering + sorting + pagination
 *   (3) remove static getMovieById/getStarById and replace with DB queries
 */
@Service
public class MovieService {

    /**
     * Search movies with optional filters and pagination.
     *
     * Controller API:
     *  GET /api/v1/movies/search?title=...&year=...&director=...&star=...&sortBy=...&sortDirection=...&page=...&pageSize=...
     *
     * Behavior (Mock):
     * - Ignores filters for now.
     * - Returns 1 mock movie with:
     *   id=tt0111161, title="Mock: The Shawshank Redemption"
     *
     * Return:
     * - Page<Movie> (controller converts it into JSON with paging fields)
     */
    public Page<Movie> searchMovies(String title, Integer year, String director, String star,
                                    String sortBy, String sortDirection, Integer page, Integer pageSize) {

        Movie m1 = new Movie();
        m1.setId("tt0111161");
        m1.setTitle("Mock: The Shawshank Redemption");
        m1.setYear(1994);
        m1.setDirector("Frank Darabont");

        Genre g1 = new Genre();
        g1.setId(2);
        g1.setName("Drama (Mock)");

        Star s1 = new Star();
        s1.setId("nm0000209");
        s1.setName("Tim Robbins (Mock)");

        m1.setGenres(List.of(g1));
        m1.setStars(List.of(s1));

        Rating r = new Rating();
        r.setMovieId(m1.getId());
        r.setMovie(m1);
        r.setRating(9.3f);
        r.setNumVotes(1000);

        m1.setRating(r);

        List<Movie> results = List.of(m1);

        int pg = Math.max(0, (page == null ? 0 : page));
        int sz = Math.max(1, (pageSize == null ? 10 : pageSize));

        Pageable pageable = PageRequest.of(pg, sz);
        return new PageImpl<>(results, pageable, 1);
    }

    /**
     * Return all genres.
     *
     * Controller API:
     *  GET /api/v1/movies/genres
     *
     * Behavior (Mock):
     * - Returns 2 mock genres.
     *
     * Return:
     * - List<Genre>
     */
    public List<Genre> getGenres() {
        Genre g1 = new Genre();
        g1.setId(1);
        g1.setName("Fantasy (Mock)");

        Genre g2 = new Genre();
        g2.setId(2);
        g2.setName("Drama (Mock)");

        return List.of(g1, g2);
    }

    /**
     * Get movies by genre ID with pagination.
     *
     * Controller API:
     *  GET /api/v1/movies/by-genre/{genreId}?page=...&pageSize=...
     *
     * Behavior (Mock):
     * - Returns 1 mock movie (Fight Club).
     * - Attaches a mock genre object using given genreId.
     */
    public Page<Movie> getMoviesByGenre(Integer genreId, Integer page, Integer pageSize) {

        Movie m1 = new Movie();
        m1.setId("tt0137523");
        m1.setTitle("Mock Genre Result: Fight Club");
        m1.setYear(1999);
        m1.setDirector("David Fincher");

        Genre g = new Genre();
        g.setId(genreId != null ? genreId : 1);
        g.setName("Action (Mock)");

        Star s = new Star();
        s.setId("nm0000093");
        s.setName("Brad Pitt (Mock)");

        m1.setGenres(List.of(g));
        m1.setStars(List.of(s));

        Rating r = new Rating();
        r.setMovieId(m1.getId());
        r.setMovie(m1);
        r.setRating(8.8f);
        r.setNumVotes(500);

        m1.setRating(r);

        List<Movie> results = List.of(m1);
        int pg = Math.max(0, (page == null ? 0 : page));
        int sz = Math.max(1, (pageSize == null ? 10 : pageSize));

        Pageable pageable = PageRequest.of(pg, sz);
        return new PageImpl<>(results, pageable, 1);
    }

    /**
     * Return supported title starting characters (mock).
     *
     * Controller API:
     *  (not used directly in your controller right now unless you add an endpoint)
     *
     * Return:
     * - List<String> of title starting characters.
     */
    public List<String> getTitleCharacters() {
        return List.of("0", "1", "A", "B", "C", "D");
    }

    /**
     * Get movies where title starts with a given character.
     *
     * Controller API:
     *  GET /api/v1/movies/by-title-char/{firstChar}?page=...&pageSize=...
     *
     * Behavior (Mock):
     * - Returns 1 mock movie whose title starts with firstChar.
     */
    public Page<Movie> getMoviesByTitleChar(String firstChar, Integer page, Integer pageSize) {

        Movie m1 = new Movie();
        m1.setId("tt0068646");
        m1.setTitle(firstChar + ": Mock Character Movie");
        m1.setYear(1972);
        m1.setDirector("Mock Director");

        Genre g = new Genre();
        g.setId(2);
        g.setName("Drama (Mock)");

        Star s = new Star();
        s.setId("nm0000199");
        s.setName("Al Pacino (Mock)");

        m1.setGenres(List.of(g));
        m1.setStars(List.of(s));

        Rating r = new Rating();
        r.setMovieId(m1.getId());
        r.setMovie(m1);
        r.setRating(9.2f);
        r.setNumVotes(800);

        m1.setRating(r);

        List<Movie> results = List.of(m1);
        int pg = Math.max(0, (page == null ? 0 : page));
        int sz = Math.max(1, (pageSize == null ? 10 : pageSize));

        Pageable pageable = PageRequest.of(pg, sz);
        return new PageImpl<>(results, pageable, 1);
    }

    /**
     * Return movie details by ID (static mock dataset).
     *
     * Controller API:
     *  GET /api/v1/movies/movies/{movieId}
     *
     * Behavior (Mock):
     * - Returns hardcoded map for known IDs.
     * - Returns Optional.empty() for unknown IDs.
     *
     * Return format:
     * - { id, title, year, director, genres, rating, stars }
     */
    public static Optional<Map<String, Object>> getMovieById(String movieId) {

        Map<String, Object> movie = new HashMap<>();

        if (movieId.equals("tt0111161")) {
            movie.put("id", "tt0111161");
            movie.put("title", "The Shawshank Redemption");
            movie.put("year", 1994);
            movie.put("director", "Frank Darabont");
            movie.put("genres", List.of("Drama"));
            movie.put("rating", 9.3);
            movie.put("stars", List.of(
                    Map.of("id", "nm0000209", "name", "Tim Robbins"),
                    Map.of("id", "nm0000151", "name", "Morgan Freeman")
            ));
            return Optional.of(movie);
        }

        if (movieId.equals("tt0109830")) {
            movie.put("id", "tt0109830");
            movie.put("title", "Forrest Gump");
            movie.put("year", 1994);
            movie.put("director", "Robert Zemeckis");
            movie.put("genres", List.of("Drama", "Romance"));
            movie.put("rating", 8.8);
            movie.put("stars", List.of(
                    Map.of("id", "nm0000151", "name", "Morgan Freeman"),
                    Map.of("id", "nm0000706", "name", "Robin Wright")
            ));
            return Optional.of(movie);
        }

        return Optional.empty();
    }

    /**
     * Return star details by ID (static mock dataset).
     *
     * Controller API:
     *  GET /api/v1/movies/stars/{starId}
     *
     * Behavior (Mock):
     * - Returns hardcoded map for known IDs.
     * - Returns Optional.empty() for unknown IDs.
     *
     * Return format:
     * - { id, name, birthYear, movies: [ {id,title,year}, ... ] }
     */
    public static Optional<Map<String, Object>> getStarById(String starId) {

        Map<String, Object> star = new HashMap<>();

        if (starId.equals("nm0000151")) {
            star.put("id", "nm0000151");
            star.put("name", "Morgan Freeman");
            star.put("birthYear", 1937);
            star.put("movies", List.of(
                    Map.of("id", "tt0111161", "title", "The Shawshank Redemption", "year", 1994),
                    Map.of("id", "tt0109830", "title", "Forrest Gump", "year", 1994)
            ));
            return Optional.of(star);
        }

        if (starId.equals("nm0000209")) {
            star.put("id", "nm0000209");
            star.put("name", "Tim Robbins");
            star.put("birthYear", 1958);
            star.put("movies", List.of(
                    Map.of("id", "tt0111161", "title", "The Shawshank Redemption", "year", 1994)
            ));
            return Optional.of(star);
        }

        if (starId.equals("nm0000706")) {
            star.put("id", "nm0000706");
            star.put("name", "Robin Wright");
            star.put("birthYear", 1966);
            star.put("movies", List.of(
                    Map.of("id", "tt0109830", "title", "Forrest Gump", "year", 1994)
            ));
            return Optional.of(star);
        }

        return Optional.empty();
    }
}