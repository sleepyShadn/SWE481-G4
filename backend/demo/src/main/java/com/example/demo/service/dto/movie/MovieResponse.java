package com.example.demo.service.dto.movie;

import java.util.List;

public record MovieResponse(
        Integer id,
        String title,
        Integer year,
        String director,
        Double rating,
        List<GenreResponse> genres,
        List<StarResponse> stars
) {}
