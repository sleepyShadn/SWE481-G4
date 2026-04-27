package com.example.movie_web.service;

import com.example.movie_web.dto.GenreDto;
import com.example.movie_web.dto.MovieBrowseDto;
import com.example.movie_web.dto.StarDtoDetail;
import com.example.movie_web.model.Genre;
import com.example.movie_web.model.Movie;
import com.example.movie_web.model.Rating;
import com.example.movie_web.model.Star;
import com.example.movie_web.repository.GenreRepository;
import com.example.movie_web.repository.MovieRepository;
import com.example.movie_web.repository.StarRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for MovieService.
 *
 * Purpose:
 * - Test MovieService logic without connecting to the real database.
 * - Mock repositories and verify that the correct repository methods are called.
 * - Check that entities are mapped correctly into DTOs.
 */
@ExtendWith(MockitoExtension.class)
class MovieServiceTest {

    private static final int PAGE = 0;
    private static final int PAGE_SIZE = 10;

    @Mock
    private MovieRepository movieRepository;

    @Mock
    private GenreRepository genreRepository;

    @Mock
    private StarRepository starRepository;

    private MovieService movieService;

    @BeforeEach
    void setUp() {
        movieService = new MovieService(movieRepository, genreRepository, starRepository);
    }

    @Test
    void getGenres_returnsMappedGenres() {
        Genre action = buildGenre(1, "Action");
        Genre drama = buildGenre(2, "Drama");

        when(genreRepository.findAllByOrderByNameAsc())
                .thenReturn(List.of(action, drama));

        List<GenreDto> result = movieService.getGenres();

        assertAll(
                () -> assertEquals(2, result.size()),
                () -> assertGenreDto(result.get(0), 1, "Action"),
                () -> assertGenreDto(result.get(1), 2, "Drama")
        );

        verify(genreRepository).findAllByOrderByNameAsc();
    }

    @Test
    void searchMovies_titleAsc_usesTitleAscRepositoryMethod() {
        Movie movie = buildMovie(
                "tt001",
                "Batman",
                2020,
                "Director One",
                8.5f,
                List.of(buildGenre(1, "Action")),
                List.of(buildStar("s1", "Star One"))
        );

        when(movieRepository.searchOrderByTitleAsc(
                eq("batman"),
                eq(2020),
                isNull(),
                isNull(),
                any(Pageable.class)
        )).thenReturn(new PageImpl<>(List.of(movie)));

        Page<MovieBrowseDto> result = movieService.searchMovies(
                " batman ",
                2020,
                null,
                null,
                "title",
                "asc",
                PAGE,
                PAGE_SIZE
        );

        assertSingleMovieResult(
                result,
                "tt001",
                "Batman",
                2020,
                "Director One",
                8.5,
                "Action",
                "Star One"
        );

        verify(movieRepository).searchOrderByTitleAsc(
                eq("batman"),
                eq(2020),
                isNull(),
                isNull(),
                any(Pageable.class)
        );
    }

    @Test
    void searchMovies_ratingDesc_usesRatingDescRepositoryMethod() {
        Movie movie = buildMovie(
                "tt002",
                "Inception",
                2010,
                "Christopher Nolan",
                8.8f,
                List.of(buildGenre(2, "Sci-Fi")),
                List.of(buildStar("s2", "Leonardo DiCaprio"))
        );

        when(movieRepository.searchOrderByRatingDesc(
                eq("Inception"),
                isNull(),
                eq("Nolan"),
                eq("Leonardo"),
                any(Pageable.class)
        )).thenReturn(new PageImpl<>(List.of(movie)));

        Page<MovieBrowseDto> result = movieService.searchMovies(
                "Inception",
                null,
                "Nolan",
                "Leonardo",
                "rating",
                "desc",
                PAGE,
                PAGE_SIZE
        );

        assertSingleMovieResult(
                result,
                "tt002",
                "Inception",
                2010,
                "Christopher Nolan",
                8.8,
                "Sci-Fi",
                "Leonardo DiCaprio"
        );

        verify(movieRepository).searchOrderByRatingDesc(
                eq("Inception"),
                isNull(),
                eq("Nolan"),
                eq("Leonardo"),
                any(Pageable.class)
        );
    }

    @Test
    void getMoviesByGenre_ratingAsc_usesRatingAscRepositoryMethod() {
        Movie movie = buildMovie(
                "tt003",
                "Memento",
                2000,
                "Christopher Nolan",
                8.4f,
                List.of(buildGenre(3, "Mystery")),
                List.of(buildStar("s3", "Guy Pearce"))
        );

        when(movieRepository.browseByGenreOrderByRatingAsc(eq(3), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(movie)));

        Page<MovieBrowseDto> result = movieService.getMoviesByGenre(
                3,
                "rating",
                "asc",
                PAGE,
                PAGE_SIZE
        );

        assertSingleMovieResult(
                result,
                "tt003",
                "Memento",
                2000,
                "Christopher Nolan",
                8.4,
                "Mystery",
                "Guy Pearce"
        );

        verify(movieRepository).browseByGenreOrderByRatingAsc(eq(3), any(Pageable.class));
    }

    @Test
    void getMoviesByGenre_titleDesc_usesTitleDescRepositoryMethod() {
        Movie movie = buildMovie(
                "tt004",
                "Zodiac",
                2007,
                "David Fincher",
                7.7f,
                List.of(buildGenre(4, "Crime")),
                List.of(buildStar("s4", "Jake Gyllenhaal"))
        );

        when(movieRepository.browseByGenreOrderByTitleDesc(eq(4), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(movie)));

        Page<MovieBrowseDto> result = movieService.getMoviesByGenre(
                4,
                "title",
                "desc",
                PAGE,
                PAGE_SIZE
        );

        assertSingleMovieResult(
                result,
                "tt004",
                "Zodiac",
                2007,
                "David Fincher",
                7.7,
                "Crime",
                "Jake Gyllenhaal"
        );

        verify(movieRepository).browseByGenreOrderByTitleDesc(eq(4), any(Pageable.class));
    }

    @Test
    void getMoviesByTitleChar_titleAsc_returnsMappedPage() {
        Movie movie = buildMovie(
                "tt005",
                "Avatar",
                2009,
                "James Cameron",
                7.9f,
                List.of(buildGenre(5, "Adventure")),
                List.of(buildStar("s5", "Sam Worthington"))
        );

        when(movieRepository.browseByTitlePrefixOrderByTitleAsc(eq("A"), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(movie)));

        Page<MovieBrowseDto> result = movieService.getMoviesByTitleChar(
                "A",
                "title",
                "asc",
                PAGE,
                PAGE_SIZE
        );

        assertSingleMovieResult(
                result,
                "tt005",
                "Avatar",
                2009,
                "James Cameron",
                7.9,
                "Adventure",
                "Sam Worthington"
        );

        verify(movieRepository).browseByTitlePrefixOrderByTitleAsc(eq("A"), any(Pageable.class));
    }

    @Test
    void getMoviesByTitleChar_ratingDesc_usesRatingDescRepositoryMethod() {
        Movie movie = buildMovie(
                "tt006",
                "Se7en",
                1995,
                "David Fincher",
                8.6f,
                List.of(buildGenre(6, "Thriller")),
                List.of(buildStar("s6", "Brad Pitt"))
        );

        when(movieRepository.browseByTitlePrefixOrderByRatingDesc(eq("S"), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(movie)));

        Page<MovieBrowseDto> result = movieService.getMoviesByTitleChar(
                "S",
                "rating",
                "desc",
                PAGE,
                PAGE_SIZE
        );

        assertSingleMovieResult(
                result,
                "tt006",
                "Se7en",
                1995,
                "David Fincher",
                8.6,
                "Thriller",
                "Brad Pitt"
        );

        verify(movieRepository).browseByTitlePrefixOrderByRatingDesc(eq("S"), any(Pageable.class));
    }

    @Test
    void getMovieById_existingMovie_returnsMovieDto() {
        Movie movie = buildMovie(
                "tt007",
                "The Matrix",
                1999,
                "The Wachowskis",
                8.7f,
                List.of(buildGenre(7, "Sci-Fi")),
                List.of(buildStar("s7", "Keanu Reeves"))
        );

        when(movieRepository.findById("tt007"))
                .thenReturn(Optional.of(movie));

        Optional<MovieBrowseDto> result = movieService.getMovieById("tt007");

        assertTrue(result.isPresent());

        assertMovieDto(
                result.get(),
                "tt007",
                "The Matrix",
                1999,
                "The Wachowskis",
                8.7,
                "Sci-Fi",
                "Keanu Reeves"
        );

        verify(movieRepository).findById("tt007");
    }

    @Test
    void getMovieById_missingMovie_returnsEmptyOptional() {
        when(movieRepository.findById("missing"))
                .thenReturn(Optional.empty());

        Optional<MovieBrowseDto> result = movieService.getMovieById("missing");

        assertTrue(result.isEmpty());

        verify(movieRepository).findById("missing");
    }

    @Test
    void getMovieById_blankId_returnsEmptyOptionalAndDoesNotCallRepository() {
        Optional<MovieBrowseDto> result = movieService.getMovieById("   ");

        assertTrue(result.isEmpty());

        verify(movieRepository, never()).findById(anyString());
    }

    @Test
    void getStarById_existingStar_returnsStarDetailsDto() {
        Movie movieOne = buildMovie(
                "tt008",
                "Movie One",
                2020,
                "Director One",
                8.0f,
                List.of(buildGenre(8, "Drama")),
                List.of()
        );

        Movie movieTwo = buildMovie(
                "tt009",
                "Movie Two",
                2021,
                "Director Two",
                7.5f,
                List.of(buildGenre(9, "Action")),
                List.of()
        );

        Star star = buildStar("s8", "Test Star");
        star.setBirthYear(1990);
        star.setMovies(List.of(movieOne, movieTwo));

        when(starRepository.findById("s8"))
                .thenReturn(Optional.of(star));

        Optional<StarDtoDetail> result = movieService.getStarById("s8");

        assertTrue(result.isPresent());

        StarDtoDetail dto = result.get();

        assertAll(
                () -> assertEquals("s8", dto.getId()),
                () -> assertEquals("Test Star", dto.getName()),
                () -> assertEquals(1990, dto.getBirthYear()),
                () -> assertEquals(2, dto.getMovies().size()),
                () -> assertEquals("Movie One", dto.getMovies().get(0).getTitle()),
                () -> assertEquals("Movie Two", dto.getMovies().get(1).getTitle())
        );

        verify(starRepository).findById("s8");
    }

    @Test
    void getStarById_missingStar_returnsEmptyOptional() {
        when(starRepository.findById("missing"))
                .thenReturn(Optional.empty());

        Optional<StarDtoDetail> result = movieService.getStarById("missing");

        assertTrue(result.isEmpty());

        verify(starRepository).findById("missing");
    }

    @Test
    void getStarById_blankId_returnsEmptyOptionalAndDoesNotCallRepository() {
        Optional<StarDtoDetail> result = movieService.getStarById("   ");

        assertTrue(result.isEmpty());

        verify(starRepository, never()).findById(anyString());
    }

    private void assertSingleMovieResult(
            Page<MovieBrowseDto> result,
            String expectedId,
            String expectedTitle,
            Integer expectedYear,
            String expectedDirector,
            Double expectedRating,
            String expectedGenreName,
            String expectedStarName
    ) {
        assertEquals(1, result.getTotalElements());

        MovieBrowseDto dto = result.getContent().get(0);

        assertMovieDto(
                dto,
                expectedId,
                expectedTitle,
                expectedYear,
                expectedDirector,
                expectedRating,
                expectedGenreName,
                expectedStarName
        );
    }

private void assertMovieDto(
        MovieBrowseDto dto,
        String expectedId,
        String expectedTitle,
        Integer expectedYear,
        String expectedDirector,
        Double expectedRating,
        String expectedGenreName,
        String expectedStarName
) {
    assertAll(
            () -> assertEquals(expectedId, dto.getId()),
            () -> assertEquals(expectedTitle, dto.getTitle()),
            () -> assertEquals(expectedYear, dto.getYear()),
            () -> assertEquals(expectedDirector, dto.getDirector()),


            () -> assertEquals(expectedRating, dto.getRating(), 0.01),

            () -> assertEquals(expectedGenreName, dto.getGenres().get(0).getName()),
            () -> assertEquals(expectedStarName, dto.getStars().get(0).getName())
    );
}
    private void assertGenreDto(GenreDto dto, Integer expectedId, String expectedName) {
        assertAll(
                () -> assertEquals(expectedId, dto.getId()),
                () -> assertEquals(expectedName, dto.getName())
        );
    }

    private Movie buildMovie(
            String id,
            String title,
            Integer year,
            String director,
            Float ratingValue,
            List<Genre> genres,
            List<Star> stars
    ) {
        Movie movie = new Movie();
        movie.setId(id);
        movie.setTitle(title);
        movie.setYear(year);
        movie.setDirector(director);
        movie.setGenres(genres);
        movie.setStars(stars);

        if (ratingValue != null) {
            Rating rating = new Rating();
            rating.setMovieId(id);
            rating.setRating(ratingValue);
            rating.setNumVotes(1000);
            movie.setRating(rating);
        }

        return movie;
    }

    private Genre buildGenre(Integer id, String name) {
        Genre genre = new Genre();
        genre.setId(id);
        genre.setName(name);
        return genre;
    }

    private Star buildStar(String id, String name) {
        Star star = new Star();
        star.setId(id);
        star.setName(name);
        return star;
    }
}