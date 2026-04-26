package com.example.movie_web.controller;

import com.example.movie_web.dto.GenreDto;
import com.example.movie_web.dto.MovieBrowseDto;
import com.example.movie_web.dto.StarDto;
import com.example.movie_web.service.MovieService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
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
    void searchMovies_returnsOk() {
        MovieBrowseDto movie = new MovieBrowseDto(
                "1",
                "Test Movie",
                2020,
                "Test Director",
                8.0,
                List.of(new GenreDto(1, "Action")),
                List.of(new StarDto("s1", "Star 1"))
        );

        Page<MovieBrowseDto> page = new PageImpl<>(List.of(movie));

        when(movieService.searchMovies(
                any(), any(), any(), any(), any(), any(), any(), any()
        )).thenReturn(page);

        ResponseEntity<?> response = controller.searchMovies(
                null, null, null, null, "title", "asc", 0, 10
        );

        assertEquals(200, response.getStatusCode().value());
    }

    @Test
    void getGenres_returnsOk() {
        when(movieService.getGenres())
                .thenReturn(List.of(new GenreDto(1, "Action")));

        ResponseEntity<?> response = controller.getGenres();

        assertEquals(200, response.getStatusCode().value());
    }

    @Test
    void getMovieById_returnsOk() {
        when(movieService.getMovieById("tt0111161"))
                .thenReturn(Optional.of(new Object()));

        ResponseEntity<?> response = controller.getMovieById("tt0111161");

        assertEquals(200, response.getStatusCode().value());
    }

    @Test
    void getMovieById_returnsNotFound() {
        when(movieService.getMovieById("tt9999999"))
                .thenReturn(Optional.empty());

        ResponseEntity<?> response = controller.getMovieById("tt9999999");

        assertEquals(404, response.getStatusCode().value());
    }

    @Test
    void getStarById_returnsOk() {
        when(movieService.getStarById("nm0000151"))
                .thenReturn(Optional.of(new Object()));

        ResponseEntity<?> response = controller.getStarById("nm0000151");

        assertEquals(200, response.getStatusCode().value());
    }

    @Test
    void getStarById_returnsNotFound() {
        when(movieService.getStarById("nm9999999"))
                .thenReturn(Optional.empty());

        ResponseEntity<?> response = controller.getStarById("nm9999999");

        assertEquals(404, response.getStatusCode().value());
    }
}