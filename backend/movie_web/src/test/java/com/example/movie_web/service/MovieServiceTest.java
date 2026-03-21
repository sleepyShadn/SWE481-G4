 /*package com.example.movie_web.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;

import com.example.movie_web.model.Genre;
import com.example.movie_web.model.Movie;
import com.example.movie_web.dto.GenreDto;
import com.example.movie_web.dto.MovieBrowseDto;
import com.example.movie_web.dto.StarDto;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import com.example.movie_web.repository.GenreRepository;
import com.example.movie_web.repository.MovieRepository;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class MovieServiceTest {

    @Mock
    private MovieRepository movieRepository;

    @Mock
    private GenreRepository genreRepository;

    private MovieService movieService;

    @BeforeEach
    void setUp() {
        movieService = new MovieService(movieRepository, genreRepository);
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
void getGenres_returnsMappedGenres() {
    Genre g1 = new Genre();
    g1.setId(1);
    g1.setName("Action");

    Genre g2 = new Genre();
    g2.setId(2);
    g2.setName("Drama");

    when(genreRepository.findAllByOrderByNameAsc()).thenReturn(List.of(g1, g2));

    List<GenreDto> genres = movieService.getGenres();

    assertNotNull(genres);
    assertEquals(2, genres.size());
    assertEquals(1, genres.get(0).getId());
    assertEquals("Action", genres.get(0).getName());
    assertEquals(2, genres.get(1).getId());
    assertEquals("Drama", genres.get(1).getName());

    verify(genreRepository).findAllByOrderByNameAsc();
}

@Test
void getGenres_returnsMappedGenres() {
    Genre g1 = new Genre();
    g1.setId(1);
    g1.setName("Action");

    Genre g2 = new Genre();
    g2.setId(2);
    g2.setName("Drama");

    when(genreRepository.findAllByOrderByNameAsc()).thenReturn(List.of(g1, g2));

    List<GenreDto> genres = movieService.getGenres();

    assertNotNull(genres);
    assertEquals(2, genres.size());
    assertEquals(1, genres.get(0).getId());
    assertEquals("Action", genres.get(0).getName());
    assertEquals(2, genres.get(1).getId());
    assertEquals("Drama", genres.get(1).getName());

    verify(genreRepository).findAllByOrderByNameAsc();
}

@Test
void getMoviesByGenre_ratingAsc_usesRatingAscRepositoryMethod() {
    Movie movie = buildMovie(
            "tt0209144",
            "Memento",
            2000,
            "Christopher Nolan",
            8.4f,
            List.of(buildGenre(2, "Mystery")),
            List.of(buildStar("nm0000288", "Guy Pearce"))
    );

    when(movieRepository.browseByGenreOrderByRatingAsc(eq(2), any(Pageable.class)))
            .thenReturn(new PageImpl<>(List.of(movie)));

    Page<MovieBrowseDto> result = movieService.getMoviesByGenre(
            2, "rating", "asc", 0, 10
    );

    assertNotNull(result);
    assertFalse(result.isEmpty());
    assertEquals("Memento", result.getContent().get(0).getTitle());

    verify(movieRepository).browseByGenreOrderByRatingAsc(eq(2), any(Pageable.class));
}


   @Test
void getMoviesByTitleChar_titleAsc_returnsMappedPage() {
    Movie movie = buildMovie(
            "tt0068646",
            "A Beautiful Mind",
            2001,
            "Ron Howard",
            8.2f,
            List.of(buildGenre(3, "Drama")),
            List.of(buildStar("nm0000151", "Russell Crowe"))
    );

    when(movieRepository.browseByTitlePrefixOrderByTitleAsc(eq("A"), any(Pageable.class)))
            .thenReturn(new PageImpl<>(List.of(movie)));

    Page<MovieBrowseDto> result = movieService.getMoviesByTitleChar(
            "A", "title", "asc", 0, 10
    );

    assertNotNull(result);
    assertFalse(result.isEmpty());

    MovieBrowseDto dto = result.getContent().get(0);
    assertEquals("tt0068646", dto.getId());
    assertTrue(dto.getTitle().startsWith("A"));
    assertEquals(8.2, dto.getRating());

    verify(movieRepository).browseByTitlePrefixOrderByTitleAsc(eq("A"), any(Pageable.class));
}


@Test
void getMoviesByTitleChar_ratingDesc_usesRatingDescRepositoryMethod() {
    Movie movie = buildMovie(
            "tt0111161",
            "Scent of a Woman",
            1992,
            "Martin Brest",
            8.0f,
            List.of(buildGenre(4, "Drama")),
            List.of(buildStar("nm0000199", "Al Pacino"))
    );

    when(movieRepository.browseByTitlePrefixOrderByRatingDesc(eq("S"), any(Pageable.class)))
            .thenReturn(new PageImpl<>(List.of(movie)));

    Page<MovieBrowseDto> result = movieService.getMoviesByTitleChar(
            "S", "rating", "desc", 0, 10
    );

    assertNotNull(result);
    assertFalse(result.isEmpty());
    assertTrue(result.getContent().get(0).getTitle().startsWith("S"));

    verify(movieRepository).browseByTitlePrefixOrderByRatingDesc(eq("S"), any(Pageable.class));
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


Helpers:
private Movie buildMovie(
        String id,
        String title,
        Integer year,
        String director,
        Float ratingValue,
        List<Genre> genres,
        List<com.example.movie_web.model.Star> stars
) {
    Movie movie = new Movie();
    movie.setId(id);
    movie.setTitle(title);
    movie.setYear(year);
    movie.setDirector(director);
    movie.setGenres(genres);
    movie.setStars(stars);

    com.example.movie_web.model.Rating rating = new com.example.movie_web.model.Rating();
    rating.setMovieId(id);
    rating.setRating(ratingValue);
    rating.setNumVotes(1000);

    movie.setRating(rating);
    return movie;
}

private Genre buildGenre(Integer id, String name) {
    Genre genre = new Genre();
    genre.setId(id);
    genre.setName(name);
    return genre;
}

private com.example.movie_web.model.Star buildStar(String id, String name) {
    com.example.movie_web.model.Star star = new com.example.movie_web.model.Star();
    star.setId(id);
    star.setName(name);
    return star;
}

}
  */