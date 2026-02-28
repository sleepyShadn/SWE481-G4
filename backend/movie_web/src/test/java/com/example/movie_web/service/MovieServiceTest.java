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
    void searchMovies_returnsMockPagedMovies() {
        Page<Movie> result = movieService.searchMovies(
                "shawshank", null, null, null,
                "title", "asc", 0, 10
        );

        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertEquals(1, result.getTotalElements());
        assertEquals(0, result.getNumber());
        assertEquals(10, result.getSize());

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
        assertEquals("Action (Mock)", genres.get(0).getName());
        assertEquals("Drama (Mock)", genres.get(1).getName());
    }

    @Test
    void getMoviesByGenre_returnsMockPagedMovies() {
        Page<Movie> result = movieService.getMoviesByGenre(1, 0, 10);

        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertEquals(1, result.getTotalElements());

        Movie movie = result.getContent().get(0);
        assertEquals("tt0137523", movie.getId());
        assertEquals("Mock Genre Result: Fight Club", movie.getTitle());
    }

    @Test
    void getMoviesByTitleChar_returnsMockPagedMovies() {
        Page<Movie> result = movieService.getMoviesByTitleChar("A", 0, 10);

        assertNotNull(result);
        assertFalse(result.isEmpty());

        Movie movie = result.getContent().get(0);
        assertEquals("tt0068646", movie.getId());
        assertTrue(movie.getTitle().startsWith("A"));
    }

    @Test
    void getMovieById_existingMovie_returnsData() {
        Optional<Map<String, Object>> result = MovieService.getMovieById("tt0111161");

        assertTrue(result.isPresent());

        Map<String, Object> movie = result.get();
        assertEquals("tt0111161", movie.get("id"));
        assertEquals("The Shawshank Redemption", movie.get("title"));
        assertEquals(1994, movie.get("year"));
    }

    @Test
    void getMovieById_missingMovie_returnsEmpty() {
        Optional<Map<String, Object>> result = MovieService.getMovieById("tt9999999");
        assertTrue(result.isEmpty());
    }

    @Test
    void getStarById_existingStar_returnsData() {
        Optional<Map<String, Object>> result = MovieService.getStarById("nm0000151");

        assertTrue(result.isPresent());

        Map<String, Object> star = result.get();
        assertEquals("nm0000151", star.get("id"));
        assertEquals("Morgan Freeman", star.get("name"));
        assertEquals(1937, star.get("birthYear"));
    }

    @Test
    void getStarById_missingStar_returnsEmpty() {
        Optional<Map<String, Object>> result = MovieService.getStarById("nm9999999");
        assertTrue(result.isEmpty());
    }
}