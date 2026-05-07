package com.example.movie_web.controller;

import com.example.movie_web.dto.GenreDto;
import com.example.movie_web.dto.MovieBrowseDto;
import com.example.movie_web.dto.MovieSummaryDto;
import com.example.movie_web.dto.PageResponseDto;
import com.example.movie_web.dto.StarDto;
import com.example.movie_web.dto.StarDtoDetail;
import com.example.movie_web.service.MovieService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Map;
import java.util.Optional;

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
    void searchMovies_withResults_returnsOkPageResponse() {
        MovieBrowseDto movie = new MovieBrowseDto(
                "tt0111161",
                "The Shawshank Redemption",
                1994,
                "Frank Darabont",
                9.3,
                List.of(new GenreDto(1, "Drama")),
                List.of(new StarDto("nm0000209", "Tim Robbins"))
        );

        Page<MovieBrowseDto> page = new PageImpl<>(
                List.of(movie),
                PageRequest.of(0, 10),
                1
        );

        when(movieService.searchMovies(
                "shawshank",
                null,
                null,
                null,
                "title",
                "asc",
                0,
                10
        )).thenReturn(page);

        ResponseEntity<PageResponseDto<MovieBrowseDto>> response =
                controller.searchMovies(
                        "shawshank",
                        null,
                        null,
                        null,
                        "title",
                        "asc",
                        0,
                        10
                );

        assertEquals(200, response.getStatusCode().value());
        assertNotNull(response.getBody());

        assertEquals(1, response.getBody().getContent().size());
        assertEquals("tt0111161", response.getBody().getContent().get(0).getId());
        assertEquals("The Shawshank Redemption", response.getBody().getContent().get(0).getTitle());

        assertEquals(0, response.getBody().getPageNumber());
        assertEquals(10, response.getBody().getPageSize());
        assertEquals(1L, response.getBody().getTotalElements());
        assertEquals(1, response.getBody().getTotalPages());

        verify(movieService).searchMovies(
                "shawshank",
                null,
                null,
                null,
                "title",
                "asc",
                0,
                10
        );
    }

    @Test
    void searchMovies_emptyResults_returnsOkWithEmptyContent() {
        Page<MovieBrowseDto> emptyPage = Page.empty(PageRequest.of(0, 10));

        when(movieService.searchMovies(
                null,
                null,
                null,
                null,
                "title",
                "asc",
                0,
                10
        )).thenReturn(emptyPage);

        ResponseEntity<PageResponseDto<MovieBrowseDto>> response =
                controller.searchMovies(
                        null,
                        null,
                        null,
                        null,
                        "title",
                        "asc",
                        0,
                        10
                );

        assertEquals(200, response.getStatusCode().value());
        assertNotNull(response.getBody());

        assertTrue(response.getBody().getContent().isEmpty());
        assertEquals(0, response.getBody().getPageNumber());
        assertEquals(10, response.getBody().getPageSize());
        assertEquals(0L, response.getBody().getTotalElements());
        assertEquals(0, response.getBody().getTotalPages());

        verify(movieService).searchMovies(
                null,
                null,
                null,
                null,
                "title",
                "asc",
                0,
                10
        );
    }

    @Test
    void getGenres_returnsOkWithGenres() {
        List<GenreDto> genres = List.of(
                new GenreDto(1, "Action"),
                new GenreDto(2, "Drama")
        );

        when(movieService.getGenres()).thenReturn(genres);

        ResponseEntity<List<GenreDto>> response = controller.getGenres();

        assertEquals(200, response.getStatusCode().value());
        assertNotNull(response.getBody());
        assertEquals(2, response.getBody().size());
        assertEquals("Action", response.getBody().get(0).getName());
        assertEquals("Drama", response.getBody().get(1).getName());

        verify(movieService).getGenres();
    }

    @Test
    void getGenres_emptyList_returnsOkWithEmptyList() {
        when(movieService.getGenres()).thenReturn(List.of());

        ResponseEntity<List<GenreDto>> response = controller.getGenres();

        assertEquals(200, response.getStatusCode().value());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().isEmpty());

        verify(movieService).getGenres();
    }

    @Test
    void getMoviesByGenre_withResults_returnsOkPageResponse() {
        MovieBrowseDto movie = new MovieBrowseDto(
                "tt0137523",
                "Fight Club",
                1999,
                "David Fincher",
                8.8,
                List.of(new GenreDto(1, "Drama")),
                List.of(new StarDto("nm0000093", "Brad Pitt"))
        );

        Page<MovieBrowseDto> page = new PageImpl<>(
                List.of(movie),
                PageRequest.of(0, 10),
                1
        );

        when(movieService.getMoviesByGenre(
                1,
                "rating",
                "desc",
                0,
                10
        )).thenReturn(page);

        ResponseEntity<PageResponseDto<MovieBrowseDto>> response =
                controller.getMoviesByGenre(
                        1,
                        "rating",
                        "desc",
                        0,
                        10
                );

        assertEquals(200, response.getStatusCode().value());
        assertNotNull(response.getBody());

        assertEquals(1, response.getBody().getContent().size());
        assertEquals("tt0137523", response.getBody().getContent().get(0).getId());
        assertEquals("Fight Club", response.getBody().getContent().get(0).getTitle());
        assertEquals(1L, response.getBody().getTotalElements());

        verify(movieService).getMoviesByGenre(
                1,
                "rating",
                "desc",
                0,
                10
        );
    }

    @Test
    void getMoviesByGenre_emptyResults_returnsOkWithEmptyContent() {
        Page<MovieBrowseDto> emptyPage = Page.empty(PageRequest.of(0, 10));

        when(movieService.getMoviesByGenre(
                1,
                "title",
                "asc",
                0,
                10
        )).thenReturn(emptyPage);

        ResponseEntity<PageResponseDto<MovieBrowseDto>> response =
                controller.getMoviesByGenre(
                        1,
                        "title",
                        "asc",
                        0,
                        10
                );

        assertEquals(200, response.getStatusCode().value());
        assertNotNull(response.getBody());

        assertTrue(response.getBody().getContent().isEmpty());
        assertEquals(0L, response.getBody().getTotalElements());

        verify(movieService).getMoviesByGenre(
                1,
                "title",
                "asc",
                0,
                10
        );
    }

    @Test
    void getMoviesByTitleChar_withResults_returnsOkPageResponse() {
        MovieBrowseDto movie = new MovieBrowseDto(
                "tt0068646",
                "A Movie",
                1972,
                "Test Director",
                8.5,
                List.of(new GenreDto(2, "Crime")),
                List.of(new StarDto("nm0000008", "Test Star"))
        );

        Page<MovieBrowseDto> page = new PageImpl<>(
                List.of(movie),
                PageRequest.of(0, 10),
                1
        );

        when(movieService.getMoviesByTitleChar(
                "A",
                "title",
                "asc",
                0,
                10
        )).thenReturn(page);

        ResponseEntity<PageResponseDto<MovieBrowseDto>> response =
                controller.getMoviesByTitleChar(
                        "A",
                        "title",
                        "asc",
                        0,
                        10
                );

        assertEquals(200, response.getStatusCode().value());
        assertNotNull(response.getBody());

        assertEquals(1, response.getBody().getContent().size());
        assertEquals("A Movie", response.getBody().getContent().get(0).getTitle());
        assertEquals(1L, response.getBody().getTotalElements());

        verify(movieService).getMoviesByTitleChar(
                "A",
                "title",
                "asc",
                0,
                10
        );
    }

    @Test
    void getMoviesByTitleChar_emptyResults_returnsOkWithEmptyContent() {
        Page<MovieBrowseDto> emptyPage = Page.empty(PageRequest.of(0, 10));

        when(movieService.getMoviesByTitleChar(
                "Z",
                "title",
                "asc",
                0,
                10
        )).thenReturn(emptyPage);

        ResponseEntity<PageResponseDto<MovieBrowseDto>> response =
                controller.getMoviesByTitleChar(
                        "Z",
                        "title",
                        "asc",
                        0,
                        10
                );

        assertEquals(200, response.getStatusCode().value());
        assertNotNull(response.getBody());

        assertTrue(response.getBody().getContent().isEmpty());
        assertEquals(0L, response.getBody().getTotalElements());

        verify(movieService).getMoviesByTitleChar(
                "Z",
                "title",
                "asc",
                0,
                10
        );
    }

    @Test
    void getMovieById_existingMovie_returnsOk() {
        MovieBrowseDto movie = new MovieBrowseDto(
                "tt0111161",
                "The Shawshank Redemption",
                1994,
                "Frank Darabont",
                9.3,
                List.of(new GenreDto(1, "Drama")),
                List.of(new StarDto("nm0000209", "Tim Robbins"))
        );

        when(movieService.getMovieById("tt0111161"))
                .thenReturn(Optional.of(movie));

        ResponseEntity<?> response = controller.getMovieById("tt0111161");

        assertEquals(200, response.getStatusCode().value());
        assertNotNull(response.getBody());

        MovieBrowseDto body = (MovieBrowseDto) response.getBody();

        assertEquals("tt0111161", body.getId());
        assertEquals("The Shawshank Redemption", body.getTitle());
        assertEquals(1994, body.getYear());
        assertEquals("Frank Darabont", body.getDirector());

        verify(movieService).getMovieById("tt0111161");
    }

    @Test
    void getMovieById_missingMovie_returnsNotFound() {
        when(movieService.getMovieById("tt9999999"))
                .thenReturn(Optional.empty());

        ResponseEntity<?> response = controller.getMovieById("tt9999999");

        assertEquals(404, response.getStatusCode().value());
        assertNotNull(response.getBody());

        Map<String, Object> body = castMap(response.getBody());

        assertEquals("Movie not found", body.get("message"));

        verify(movieService).getMovieById("tt9999999");
    }

    @Test
    void getStarById_existingStar_returnsOk() {
        StarDtoDetail star = new StarDtoDetail(
                "nm0000151",
                "Morgan Freeman",
                1937,
                List.of(
                        new MovieSummaryDto(
                                "tt0111161",
                                "The Shawshank Redemption",
                                1994,
                                "Frank Darabont",
                                9.3
                        )
                )
        );

        when(movieService.getStarById("nm0000151"))
                .thenReturn(Optional.of(star));

        ResponseEntity<?> response = controller.getStarById("nm0000151");

        assertEquals(200, response.getStatusCode().value());
        assertNotNull(response.getBody());

        StarDtoDetail body = (StarDtoDetail) response.getBody();

        assertEquals("nm0000151", body.getId());
        assertEquals("Morgan Freeman", body.getName());
        assertEquals(1937, body.getBirthYear());
        assertEquals(1, body.getMovies().size());

        verify(movieService).getStarById("nm0000151");
    }

    @Test
    void getStarById_missingStar_returnsNotFound() {
        when(movieService.getStarById("nm9999999"))
                .thenReturn(Optional.empty());

        ResponseEntity<?> response = controller.getStarById("nm9999999");

        assertEquals(404, response.getStatusCode().value());
        assertNotNull(response.getBody());

        Map<String, Object> body = castMap(response.getBody());

        assertEquals("Star not found", body.get("message"));

        verify(movieService).getStarById("nm9999999");
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> castMap(Object obj) {
        return (Map<String, Object>) obj;
    }
}