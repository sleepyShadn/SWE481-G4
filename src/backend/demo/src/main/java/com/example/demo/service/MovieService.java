package com.example.demo.service;

import com.example.demo.dto.MovieDto;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MovieService {

    public List<MovieDto> getAllMovies() {
        return List.of(
                new MovieDto(1L, "Inception", 2010, "Christopher Nolan", 8.8),
                new MovieDto(2L, "Interstellar", 2014, "Christopher Nolan", 8.6),
                new MovieDto(3L, "The Dark Knight", 2008, "Christopher Nolan", 9.0)
        );
    }
}