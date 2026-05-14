package com.example.movie_web.integration;

import com.example.movie_web.repository.GenreRepository;
import com.example.movie_web.repository.MovieRepository;
import com.example.movie_web.repository.StarRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.isEmptyString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import com.example.movie_web.TestEnvInitializer;
import org.springframework.test.context.ContextConfiguration;
/**
 * Integration tests for the movie API.
 *
 * Purpose:
 * - Test the real controller, service, repository, and database flow.
 * - Verify that the movie browsing, searching, movie details, star details,
 *   and genre endpoints work through real API requests.
 *
 */
@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@ContextConfiguration(initializers = TestEnvInitializer.class)
class MovieApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MovieRepository movieRepository;

    @Autowired
    private GenreRepository genreRepository;

    @Autowired
    private StarRepository starRepository;

    /**
     * Verifies that the application can connect to the real database.
     *
     * This is a basic health-style integration test. If this fails, then the
     * problem is not the API endpoint itself. The problem is likely the database
     * connection, datasource configuration, or missing dataset.
     */
    @Test
    void databaseConnection_isWorking() {
        long movieCount = movieRepository.count();
        long genreCount = genreRepository.count();
        long starCount = starRepository.count();

        org.assertj.core.api.Assertions.assertThat(movieCount).isGreaterThan(0);
        org.assertj.core.api.Assertions.assertThat(genreCount).isGreaterThan(0);
        org.assertj.core.api.Assertions.assertThat(starCount).isGreaterThan(0);
    }

    /**
     * Verifies that the search endpoint works using the real API and database.
     *
     * This tests the normal search behavior when the user searches by title.
     */
    @Test
    void searchMovies_byTitle_returns200AndPageResponse() throws Exception {
        mockMvc.perform(get("/api/v1/movies/search")
                        .param("title", "roa")
                        .param("page", "0")
                        .param("pageSize", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.pageNumber").value(0))
                .andExpect(jsonPath("$.pageSize").value(10))
                .andExpect(jsonPath("$.totalElements").exists())
                .andExpect(jsonPath("$.totalPages").exists());
    }

    /**
     * Verifies that search works even when no title/year is provided.
     *
     * This is useful because the frontend may call the endpoint with only
     * pagination parameters.
     */
    @SuppressWarnings("deprecation")
    @Test
    void searchMovies_withoutFilters_returns200AndPageResponse() throws Exception {
        mockMvc.perform(get("/api/v1/movies/search")
                        .param("page", "0")
                        .param("pageSize", "10"))
                .andExpect(status().isOk())
                .andExpect(content().string(not(isEmptyString())))
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.pageNumber").value(0))
                .andExpect(jsonPath("$.pageSize").value(10));
    }

    /**
     * Verifies that search supports year filtering.
     */
    @Test
    void searchMovies_byYear_returns200AndPageResponse() throws Exception {
        mockMvc.perform(get("/api/v1/movies/search")
                        .param("year", "2000")
                        .param("page", "0")
                        .param("pageSize", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.pageNumber").value(0))
                .andExpect(jsonPath("$.pageSize").value(10));
    }

    /**
     * Verifies that search supports both title and year together.
     */
    @Test
    void searchMovies_byTitleAndYear_returns200AndPageResponse() throws Exception {
        mockMvc.perform(get("/api/v1/movies/search")
                        .param("title", "roa")
                        .param("year", "2000")
                        .param("page", "0")
                        .param("pageSize", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.pageNumber").value(0))
                .andExpect(jsonPath("$.pageSize").value(10));
    }

    /**
     * Verifies that the genres endpoint returns the real genre list.
     */
    @Test
    void getGenres_returns200AndArray() throws Exception {
        mockMvc.perform(get("/api/v1/movies/genres"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    /**
     * Verifies that the genres endpoint returns at least one genre from the database.
     */
    @Test
    void getGenres_returnsAtLeastOneGenre() throws Exception {
        mockMvc.perform(get("/api/v1/movies/genres"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", not(empty())));
    }

    /**
     * Verifies that browsing by genre still works.
     *
     * This protects the old browsing functionality from being broken while
     * adding or adjusting search.
     */
    @Test
    void getMoviesByGenre_returns200AndPageResponse() throws Exception {
        mockMvc.perform(get("/api/v1/movies/by-genre/1")
                        .param("page", "0")
                        .param("pageSize", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.pageNumber").value(0))
                .andExpect(jsonPath("$.pageSize").value(10));
    }

    /**
     * Verifies that browsing by genre supports rating descending sorting.
     */
    @Test
    void getMoviesByGenre_sortedByRatingDesc_returns200() throws Exception {
        mockMvc.perform(get("/api/v1/movies/by-genre/1")
                        .param("page", "0")
                        .param("pageSize", "10")
                        .param("sortBy", "rating")
                        .param("sortDirection", "desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray());
    }

    /**
     * Verifies that browsing by genre supports title ascending sorting.
     */
    @Test
    void getMoviesByGenre_sortedByTitleAsc_returns200() throws Exception {
        mockMvc.perform(get("/api/v1/movies/by-genre/1")
                        .param("page", "0")
                        .param("pageSize", "10")
                        .param("sortBy", "title")
                        .param("sortDirection", "asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray());
    }

    /**
     * Verifies that browsing by title character still works.
     */
    @Test
    void getMoviesByTitleChar_returns200AndPageResponse() throws Exception {
        mockMvc.perform(get("/api/v1/movies/by-title-char/A")
                        .param("page", "0")
                        .param("pageSize", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.pageNumber").value(0))
                .andExpect(jsonPath("$.pageSize").value(10));
    }

    /**
     * Verifies that browsing by title character supports title descending sorting.
     */
    @Test
    void getMoviesByTitleChar_sortedByTitleDesc_returns200() throws Exception {
        mockMvc.perform(get("/api/v1/movies/by-title-char/A")
                        .param("page", "0")
                        .param("pageSize", "10")
                        .param("sortBy", "title")
                        .param("sortDirection", "desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray());
    }

    /**
     * Verifies that an existing movie can be retrieved by id.
     *
     * This test depends on the Fabflix/movie dataset containing this movie.
     */
  @Test
void getMovieById_existing_returns200AndMovieDetails() throws Exception {
    mockMvc.perform(get("/api/v1/movies/movies/tt0443649"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value("tt0443649"))
            .andExpect(jsonPath("$.title").exists())
            .andExpect(jsonPath("$.director").exists())
            .andExpect(jsonPath("$.genres").isArray())
            .andExpect(jsonPath("$.stars").isArray());
}

    /**
     * Verifies that a missing movie returns 404.
     */
    @Test
    void getMovieById_missing_returns404() throws Exception {
        mockMvc.perform(get("/api/v1/movies/movies/does-not-exist"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Movie not found"));
    }

    /**
     * Verifies that an existing star can be retrieved by id.
     *
     * This test depends on the Fabflix/movie dataset containing this star.
     */
    @Test
    void getStarById_existing_returns200AndStarDetails() throws Exception {
        mockMvc.perform(get("/api/v1/movies/stars/nm0000151"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("nm0000151"))
                .andExpect(jsonPath("$.name").exists())
                .andExpect(jsonPath("$.movies").isArray());
    }

    /**
     * Verifies that a missing star returns 404.
     */
    @Test
    void getStarById_missing_returns404() throws Exception {
        mockMvc.perform(get("/api/v1/movies/stars/unknown-star"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Star not found"));
    }
}