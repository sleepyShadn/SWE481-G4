package com.example.demo.service.dto.movie;

public record MovieSearchRequest(
        String title,
        Integer year,
        String director,
        String star,
        String sortBy,
        String sortDirection,
        Integer page,
        Integer pageSize
) {}
