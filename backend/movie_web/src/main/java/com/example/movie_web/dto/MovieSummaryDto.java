package com.example.movie_web.dto;


import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class MovieSummaryDto {
    private String id;
    private String title;
    private Integer year;
    private String director;
    private Double rating;


}