package com.example.movie_web.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
public class MovieBrowseDto {
    private String id;
    private String title;
    private Integer year;
    private String director;
    private Double rating;
    private List<GenreDto> genres;
    private List<StarDto> stars;
}