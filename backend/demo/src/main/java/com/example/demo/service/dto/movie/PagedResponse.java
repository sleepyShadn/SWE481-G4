package com.example.demo.service.dto.movie;

import java.util.List;

public record PagedResponse<T>(
        List<T> content,
        Integer pageNumber,
        Integer pageSize,
        Long totalElements,
        Integer totalPages
) {}
