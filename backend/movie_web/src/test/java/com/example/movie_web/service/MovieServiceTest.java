package com.example.movie_web.service;

import com.example.movie_web.model.Genre;
import com.example.movie_web.model.Movie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class MovieServiceTest {

    private MovieService movieService;

    @BeforeEach
    void setUp() {
        movieService = new MovieService();
    }

    @Test
    void searchMovies_returnsMockPage() {
        Page<Movie> result = movieService.searchMovies(
                null, null, null, null,
                "title", "asc", 0, 10
        );

        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertEquals(1, result.getTotalElements());

        Movie movie = result.getContent().get(0);
        assertEquals("tt0111161", movie.getId());
        assertEquals("Mock: The Shawshank Redemption", movie.getTitle());
        assertEquals(1994, movie.getYear());
        assertEquals("Frank Darabont", movie.getDirector());
        assertNotNull(movie.getGenres());
        assertNotNull(movie.getStars());
        assertNotNull(movie.getRating());
    }

    @Test
    void getGenres_returnsMockGenres() {
        List<Genre> genres = movieService.getGenres();

        assertNotNull(genres);
        assertEquals(2, genres.size());
        assertEquals("Fantasy (Mock)", genres.get(0).getName());
        assertEquals("Drama (Mock)", genres.get(1).getName());
    }

    @Test
    void getMoviesByGenre_returnsMockPage() {
        Page<Movie> result = movieService.getMoviesByGenre(1, 0, 10);

        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertEquals(1, result.getTotalElements());

        Movie movie = result.getContent().get(0);
        assertEquals("tt0137523", movie.getId());
        assertEquals("Mock Genre Result: Fight Club", movie.getTitle());
    }

    @Test
    void getTitleCharacters_returnsValues() {
        List<String> chars = movieService.getTitleCharacters();

        assertNotNull(chars);
        assertFalse(chars.isEmpty());
        assertTrue(chars.contains("A"));
    }

    @Test
    void getMoviesByTitleChar_returnsMockPage() {
        Page<Movie> result = movieService.getMoviesByTitleChar("A", 0, 10);

        assertNotNull(result);
        assertFalse(result.isEmpty());

        Movie movie = result.getContent().get(0);
        assertEquals("tt0068646", movie.getId());
        assertTrue(movie.getTitle().startsWith("A"));
    }

    @Test
    void getMovieById_existing_returnsData() {
        Optional<Map<String, Object>> result = MovieService.getMovieById("tt0111161");

        assertTrue(result.isPresent());
        assertEquals("tt0111161", result.get().get("id"));
        assertEquals("The Shawshank Redemption", result.get().get("title"));
    }

    @Test
    void getMovieById_missing_returnsEmpty() {
        Optional<Map<String, Object>> result = MovieService.getMovieById("missing");

        assertTrue(result.isEmpty());
    }

    @Test
    void getStarById_existing_returnsData() {
        Optional<Map<String, Object>> result = MovieService.getStarById("nm0000151");

        assertTrue(result.isPresent());
        assertEquals("nm0000151", result.get().get("id"));
        assertEquals("Morgan Freeman", result.get().get("name"));
    }

    @Test
    void getStarById_missing_returnsEmpty() {
        Optional<Map<String, Object>> result = MovieService.getStarById("missing");

        assertTrue(result.isEmpty());
    }
}