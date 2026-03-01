package com.example.movie_web.integration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.isEmptyString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class MovieApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void searchMovies_returns200() throws Exception {
        mockMvc.perform(get("/api/v1/movies/search")
                        .param("page", "0")
                        .param("pageSize", "10"))
                .andExpect(status().isOk())
                .andExpect(content().string(not(isEmptyString())));
    }

    @Test
    void getGenres_returns200() throws Exception {
        mockMvc.perform(get("/api/v1/movies/genres"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void getMoviesByGenre_returns200() throws Exception {
        mockMvc.perform(get("/api/v1/movies/by-genre/1")
                        .param("page", "0")
                        .param("pageSize", "10"))
                .andExpect(status().isOk())
                .andExpect(content().string(not(isEmptyString())));
    }

    @Test
    void getMoviesByTitleChar_returns200() throws Exception {
        mockMvc.perform(get("/api/v1/movies/by-title-char/A")
                        .param("page", "0")
                        .param("pageSize", "10"))
                .andExpect(status().isOk())
                .andExpect(content().string(not(isEmptyString())));
    }

    @Test
    void getMovieById_existing_returns200() throws Exception {
        mockMvc.perform(get("/api/v1/movies/movies/tt0111161"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("tt0111161"))
                .andExpect(jsonPath("$.title").value("The Shawshank Redemption"));
    }

    @Test
    void getMovieById_missing_returns404() throws Exception {
        mockMvc.perform(get("/api/v1/movies/movies/does-not-exist"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Movie not found"));
    }

    @Test
    void getStarById_existing_returns200() throws Exception {
        mockMvc.perform(get("/api/v1/movies/stars/nm0000151"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("nm0000151"))
                .andExpect(jsonPath("$.name").value("Morgan Freeman"));
    }

    @Test
    void getStarById_missing_returns404() throws Exception {
        mockMvc.perform(get("/api/v1/movies/stars/unknown"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Star not found"));
    }
}