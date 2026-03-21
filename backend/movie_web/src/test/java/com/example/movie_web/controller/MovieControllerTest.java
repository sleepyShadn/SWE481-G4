/*  package com.example.movie_web.controller;

import com.example.movie_web.model.Genre;
import com.example.movie_web.model.Movie;
import com.example.movie_web.service.MovieService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class MovieControllerTest {

    private MovieService movieService;
    private MovieController controller;

    @BeforeEach
    void setUp() {
        movieService = mock(MovieService.class);
        controller = new MovieController(movieService);
    }

    @Test
    void searchMovies_withResults_returnsOk() {
        Movie movie = new Movie();
        movie.setId("tt0111161");
        movie.setTitle("Mock Movie");

        Page<Movie> page = new PageImpl<>(List.of(movie), PageRequest.of(0, 10), 1);

        when(movieService.searchMovies("shawshank", null, null, null, "title", "asc", 0, 10))
                .thenReturn(page);

        ResponseEntity<Map<String, Object>> response = controller.searchMovies(
                "shawshank", null, null, null, "title", "asc", 0, 10
        );

        assertEquals(200, response.getStatusCode().value());
        assertNotNull(response.getBody());
        assertEquals(1L, response.getBody().get("totalElements"));
        assertEquals(1, response.getBody().get("totalPages"));
    }

    @Test
    void searchMovies_emptyResults_returnsNotFound() {
        Page<Movie> emptyPage = Page.empty(PageRequest.of(0, 10));

        when(movieService.searchMovies(null, null, null, null, "title", "asc", 0, 10))
                .thenReturn(emptyPage);

        ResponseEntity<Map<String, Object>> response = controller.searchMovies(
                null, null, null, null, "title", "asc", 0, 10
        );

        assertEquals(404, response.getStatusCode().value());
    }

    @Test
    void getGenres_withResults_returnsOk() {
        Genre g1 = new Genre();
        g1.setId(1);
        g1.setName("Action");

        Genre g2 = new Genre();
        g2.setId(2);
        g2.setName("Drama");

        when(movieService.getGenres()).thenReturn(List.of(g1, g2));

        ResponseEntity<List<Genre>> response = controller.getGenres();

        assertEquals(200, response.getStatusCode().value());
        assertNotNull(response.getBody());
        assertEquals(2, response.getBody().size());
    }

    @Test
    void getGenres_emptyResults_returnsNotFound() {
        when(movieService.getGenres()).thenReturn(List.of());

        ResponseEntity<List<Genre>> response = controller.getGenres();

        assertEquals(404, response.getStatusCode().value());
    }

    @Test
    void getMoviesByGenre_withResults_returnsOk() {
        Movie movie = new Movie();
        movie.setId("tt0137523");
        movie.setTitle("Fight Club");

        Page<Movie> page = new PageImpl<>(List.of(movie), PageRequest.of(0, 10), 1);

        when(movieService.getMoviesByGenre(1, 0, 10)).thenReturn(page);

        ResponseEntity<Map<String, Object>> response = controller.getMoviesByGenre(1, 0, 10);

        assertEquals(200, response.getStatusCode().value());
        assertNotNull(response.getBody());
        assertEquals(1L, response.getBody().get("totalElements"));
    }

    @Test
    void getMoviesByTitleChar_withResults_returnsOk() {
        Movie movie = new Movie();
        movie.setId("tt0068646");
        movie.setTitle("A Movie");

        Page<Movie> page = new PageImpl<>(List.of(movie), PageRequest.of(0, 10), 1);

        when(movieService.getMoviesByTitleChar("A", 0, 10)).thenReturn(page);

        ResponseEntity<Map<String, Object>> response = controller.getMoviesByTitleChar("A", 0, 10);

        assertEquals(200, response.getStatusCode().value());
        assertNotNull(response.getBody());
        assertEquals(1L, response.getBody().get("totalElements"));
    }

    @Test
    void getMovieById_existingMovie_returnsOk() {
        ResponseEntity<?> response = controller.getMovieById("tt0111161");

        assertEquals(200, response.getStatusCode().value());

        Map<String, Object> body = castMap(response.getBody());
        assertEquals("tt0111161", body.get("id"));
        assertEquals("The Shawshank Redemption", body.get("title"));
    }

    @Test
    void getMovieById_missingMovie_returnsNotFound() {
        ResponseEntity<?> response = controller.getMovieById("tt9999999");

        assertEquals(404, response.getStatusCode().value());

        Map<String, Object> body = castMap(response.getBody());
        assertEquals("Movie not found", body.get("message"));
    }

    @Test
    void getStarById_existingStar_returnsOk() {
        ResponseEntity<?> response = controller.getStarById("nm0000151");

        assertEquals(200, response.getStatusCode().value());

        Map<String, Object> body = castMap(response.getBody());
        assertEquals("nm0000151", body.get("id"));
        assertEquals("Morgan Freeman", body.get("name"));
    }

    @Test
    void getStarById_missingStar_returnsNotFound() {
        ResponseEntity<?> response = controller.getStarById("nm9999999");

        assertEquals(404, response.getStatusCode().value());

        Map<String, Object> body = castMap(response.getBody());
        assertEquals("Star not found", body.get("message"));
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> castMap(Object obj) {
        return (Map<String, Object>) obj;
    }
}
   
*/